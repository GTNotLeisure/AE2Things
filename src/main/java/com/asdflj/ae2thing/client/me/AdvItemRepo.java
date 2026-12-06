package com.asdflj.ae2thing.client.me;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import javax.annotation.Nonnull;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.client.gui.widget.IGuiMonitor;
import com.asdflj.ae2thing.common.AE2ThingConfig;
import com.asdflj.ae2thing.util.Ae2ReflectClient;

import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.client.gui.widgets.IScrollSource;
import appeng.client.gui.widgets.ISortSource;
import appeng.client.me.ItemRepo;
import appeng.me.cache.ItemFlowGridCache.FlowRate;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public class AdvItemRepo extends ItemRepo implements Runnable {

    private static final int SIZE = 1;
    private static final BlockingQueue<Runnable> IN = new LinkedBlockingQueue<>();
    private static final ThreadPoolExecutor pool = new ThreadPoolExecutor(
        SIZE,
        SIZE,
        60,
        TimeUnit.SECONDS,
        IN,
        r -> new Thread(r, "AE2 Thing repo sort thread"));

    private final ArrayList<IAEStack<?>> view = Ae2ReflectClient.getView(this);
    private final IScrollSource scrollSource;

    private AdvItemRepo repo;
    private IGuiMonitor gui;
    private final Object updateLock = new Object();
    private Set<IAEStack<?>> pendingUpdates = new ObjectOpenHashSet<>();
    private Set<IAEStack<?>> drainedUpdates = new ObjectOpenHashSet<>();
    private List<Consumer<AdvItemRepo>> pendingSettings = new ArrayList<>();
    private List<Consumer<AdvItemRepo>> drainedSettings = new ArrayList<>();
    private IAEStack<?>[] publishedView = new IAEStack<?>[0]; // client thread only
    private final AtomicReference<IAEStack<?>[]> pendingView = new AtomicReference<>();
    private final AtomicBoolean updateQueued = new AtomicBoolean();
    private final AtomicBoolean updateRequested = new AtomicBoolean();

    public AdvItemRepo(IScrollSource src, ISortSource sortSrc) {
        super(src, sortSrc);
        this.scrollSource = src;
    }

    public AdvItemRepo(ISortSource sortSrc) {
        this(null, sortSrc);
    }

    public void setCache(IGuiMonitor gui) {
        if (AE2ThingConfig.updateViewThread) {
            this.repo = new AdvItemRepo(gui);
            this.repo.setPowered(true);
            this.gui = gui;
        }
    }

    public boolean hasCache() {
        return repo != null;
    }

    @Override
    public int size() {
        return this.hasCache() ? this.publishedView.length : super.size();
    }

    @Override
    public IAEStack<?> getReferenceStack(int idx) {
        if (!this.hasCache()) return super.getReferenceStack(idx);
        final int index = idx + this.scrollSource.getCurrentScroll() * this.getRowSize();
        return index >= 0 && index < this.publishedView.length ? this.publishedView[index] : null;
    }

    @Override
    public IAEItemStack getReferenceItem(int idx) {
        if (!this.hasCache()) return super.getReferenceItem(idx);
        return this.getReferenceStack(idx) instanceof IAEItemStack item ? item : null;
    }

    @Override
    public void setSearchString(@Nonnull String searchString) {
        if (this.hasCache() && !searchString.equals(this.getSearchString())) {
            this.queueSetting(worker -> ((IDisplayRepoExtend) worker).ae2t$setAdvRepoSearch(searchString));
        }
        super.setSearchString(searchString);
    }

    @Override
    public void setViewCell(ItemStack[] list) {
        if (this.hasCache()) {
            final ItemStack[] cells = list == null ? null : list.clone();
            if (cells != null) {
                for (int i = 0; i < cells.length; i++) {
                    if (cells[i] != null) cells[i] = cells[i].copy();
                }
            }
            this.queueSetting(worker -> worker.setViewCell(cells));
        }
        super.setViewCell(list);
    }

    /**
     * Flow rates drive the FLOWING view mode, which the background repo is the one to actually evaluate, so they must
     * reach it as well as the outer instance.
     */
    @Override
    public void updateFlowRates(final Map<IAEStack<?>, FlowRate> rates) {
        if (this.hasCache()) {
            this.queueSetting(worker -> worker.updateFlowRates(rates));
        }
        super.updateFlowRates(rates);
    }

    @Override
    @Deprecated
    public void postUpdate(IAEItemStack is) {
        this.postUpdate((IAEStack<?>) is);
    }

    @Override
    public void postUpdate(IAEStack<?> is) {
        if (this.hasCache()) {
            final IAEStack<?> update = is.copy();
            synchronized (this.updateLock) {
                this.pendingUpdates.remove(update);
                this.pendingUpdates.add(update);
            }
        }
        super.postUpdate(is);
    }

    @Override
    public void updateView() {
        if (this.hasCache()) {
            this.updateRequested.set(true);
            this.scheduleViewUpdate();
        } else {
            super.updateView();
        }
    }

    private void queueSetting(Consumer<AdvItemRepo> setting) {
        synchronized (this.updateLock) {
            this.pendingSettings.add(setting);
        }
    }

    private void scheduleViewUpdate() {
        if (!this.updateQueued.compareAndSet(false, true)) return;
        pool.execute(() -> {
            try {
                if (this.updateRequested.getAndSet(false)) this.run();
            } finally {
                this.updateQueued.set(false);
                if (this.updateRequested.get()) this.scheduleViewUpdate();
            }
        });
    }

    @Override
    public void run() {
        synchronized (this.updateLock) {
            final Set<IAEStack<?>> batch = this.pendingUpdates;
            this.pendingUpdates = this.drainedUpdates;
            this.drainedUpdates = batch;
            final List<Consumer<AdvItemRepo>> settings = this.pendingSettings;
            this.pendingSettings = this.drainedSettings;
            this.drainedSettings = settings;
        }
        try {
            for (Consumer<AdvItemRepo> setting : this.drainedSettings) setting.accept(this.repo);
            for (IAEStack<?> update : this.drainedUpdates) this.repo.postUpdate(update);
        } finally {
            this.drainedSettings.clear();
            this.drainedUpdates.clear();
        }
        this.repo.updateView();
        final IAEStack<?>[] snapshot = new IAEStack<?>[this.repo.view.size()];
        for (int i = 0; i < snapshot.length; i++) {
            final IAEStack<?> stack = this.repo.view.get(i);
            if (stack != null) snapshot[i] = stack.copy();
        }
        // Never change the visible array during rendering or input. Between client drains only the latest result
        // matters.
        if (this.pendingView.getAndSet(snapshot) == null) {
            Minecraft.getMinecraft()
                .func_152344_a(() -> {
                    this.publishedView = this.pendingView.getAndSet(null);
                    this.gui.setScrollBar();
                });
        }
    }

    @Override
    public void setPaused(boolean paused) {
        if (hasCache()) {
            this.queueSetting(worker -> ((IDisplayRepoExtend) worker).ae2t$setAdvRepoPause(paused));
            if (!paused) this.updateView();
        } else {
            super.setPaused(paused);
        }
    }
}
