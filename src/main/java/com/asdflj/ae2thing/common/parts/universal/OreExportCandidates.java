package com.asdflj.ae2thing.common.parts.universal;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

import appeng.api.networking.security.BaseActionSource;
import appeng.api.networking.storage.IBaseMonitor;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.IMEMonitorHandlerReceiver;
import appeng.api.storage.data.IAEItemStack;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

/** Server-thread candidate index. Extraction still consults the live monitor. */
final class OreExportCandidates {

    private static final int RECONCILE_TICKS = 200;
    private static final int MAX_PENDING_KEYS = 4096;
    private static final Map<IMEMonitor<IAEItemStack>, NetworkIndex> NETWORKS = new WeakHashMap<>();

    private final NetworkIndex index;
    private final String expression;
    private final Predicate<IAEItemStack> filter;
    private final ObjectLinkedOpenHashSet<IAEItemStack> keys = new ObjectLinkedOpenHashSet<>();
    private List<IAEItemStack> snapshot;
    private boolean initialized;

    private OreExportCandidates(NetworkIndex index, String expression, Predicate<IAEItemStack> filter) {
        this.index = index;
        this.expression = expression;
        this.filter = filter;
    }

    static OreExportCandidates bind(IMEMonitor<IAEItemStack> monitor, String expression,
        Predicate<IAEItemStack> filter) {
        final NetworkIndex index = NETWORKS.computeIfAbsent(monitor, NetworkIndex::new);
        index.removeCollectedFilters();
        final FilterRef existing = index.filters.get(expression);
        final OreExportCandidates cached = existing == null ? null : existing.get();
        if (cached != null) return cached;
        final OreExportCandidates created = new OreExportCandidates(index, expression, filter);
        index.filters.put(expression, new FilterRef(created, index.collectedFilters));
        if (!index.listening) {
            index.listening = true;
            monitor.addListener(index, index);
        }
        return created;
    }

    boolean isFor(IMEMonitor<IAEItemStack> monitor, String expression) {
        return this.index.monitor.get() == monitor && this.expression.equals(expression);
    }

    List<IAEItemStack> candidates(IMEMonitor<IAEItemStack> monitor, long tick) {
        this.index.refresh(monitor, tick);
        if (!this.initialized) {
            for (IAEItemStack stack : monitor.getStorageList()) {
                if (stack != null && stack.getStackSize() > 0) this.addIfMatching(stack);
            }
            this.initialized = true;
        }
        if (this.snapshot == null) this.snapshot = List.copyOf(this.keys);
        return this.snapshot;
    }

    private void addIfMatching(IAEItemStack stack) {
        if (!this.keys.contains(stack) && this.filter.test(stack) && this.keys.add(stack.copy())) {
            this.snapshot = null;
        }
    }

    private static final class FilterRef extends WeakReference<OreExportCandidates> {

        private final String expression;

        private FilterRef(OreExportCandidates candidate, ReferenceQueue<OreExportCandidates> queue) {
            super(candidate, queue);
            this.expression = candidate.expression;
        }
    }

    private static final class NetworkIndex implements IMEMonitorHandlerReceiver<IAEItemStack> {

        private final WeakReference<IMEMonitor<IAEItemStack>> monitor;
        private final Map<String, FilterRef> filters = new Object2ObjectOpenHashMap<>();
        private final ReferenceQueue<OreExportCandidates> collectedFilters = new ReferenceQueue<>();
        private final ObjectOpenHashSet<IAEItemStack> pending = new ObjectOpenHashSet<>();
        private long lastReconcile;
        private boolean reconcile = true;
        private boolean listening;

        private NetworkIndex(IMEMonitor<IAEItemStack> monitor) {
            this.monitor = new WeakReference<>(monitor);
        }

        private void removeCollectedFilters() {
            for (FilterRef ref; (ref = (FilterRef) this.collectedFilters.poll()) != null;) {
                this.filters.remove(ref.expression, ref);
            }
        }

        @Override
        public boolean isValid(Object token) {
            this.removeCollectedFilters();
            if (token == this && this.monitor.get() != null && !this.filters.isEmpty()) return true;
            this.listening = false;
            this.onListUpdate();
            return false;
        }

        @Override
        public void postChange(IBaseMonitor<IAEItemStack> monitor, Iterable<IAEItemStack> change,
            BaseActionSource source) {
            if (this.reconcile) return;
            for (IAEItemStack stack : change) {
                if (stack == null || stack.getStackSize() == 0 || this.pending.contains(stack)) continue;
                if (this.pending.size() >= MAX_PENDING_KEYS) {
                    this.onListUpdate();
                    return;
                }
                // Some AE monitor notifications report removals without a signed quantity. Treat both signs as keys.
                this.pending.add(stack.copy());
            }
        }

        @Override
        public void onListUpdate() {
            this.reconcile = true;
            this.pending.clear();
        }

        private void refresh(IMEMonitor<IAEItemStack> monitor, long tick) {
            final boolean full = this.reconcile || tick < this.lastReconcile
                || tick - this.lastReconcile >= RECONCILE_TICKS;
            if (!full && this.pending.isEmpty()) return;

            final List<OreExportCandidates> active = new ObjectArrayList<>();
            this.filters.values()
                .removeIf(ref -> {
                    final OreExportCandidates candidate = ref.get();
                    if (candidate == null) return true;
                    active.add(candidate);
                    return false;
                });
            if (full) {
                this.reconcile = false;
                this.lastReconcile = tick;
                for (OreExportCandidates candidate : active) {
                    candidate.keys.clear();
                    candidate.snapshot = null;
                    candidate.initialized = true;
                }
                for (IAEItemStack stack : monitor.getStorageList()) {
                    if (stack == null || stack.getStackSize() <= 0) continue;
                    for (OreExportCandidates candidate : active) candidate.addIfMatching(stack);
                }
            } else {
                for (IAEItemStack key : this.pending) {
                    for (OreExportCandidates candidate : active) {
                        if (candidate.initialized) candidate.addIfMatching(key);
                    }
                }
            }
            this.pending.clear();
        }
    }
}
