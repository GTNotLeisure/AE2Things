package com.asdflj.ae2thing.inventory.gui;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.util.AE2TLog;

import appeng.container.PrimaryGui;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

public final class GuiRestoreState {

    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();
    private static final Map<UUID, AbortEntry> ABORTS = new ConcurrentHashMap<>();

    public static void setAbort(EntityPlayerMP player, Consumer<EntityPlayerMP> abort) {
        if (player != null && abort != null) ABORTS.put(player.getUniqueID(), new AbortEntry(player, abort));
    }

    public static PrimaryGui wrap(EntityPlayerMP player, PrimaryGui primary) {
        if (player == null || primary == null || primary instanceof WrappedPrimaryGui) return primary;

        final WrappedPrimaryGui wrapped = new WrappedPrimaryGui(primary);
        final AbortEntry abort = ABORTS.remove(player.getUniqueID());
        PENDING.put(player.getUniqueID(), new Pending(player, abort != null ? abort.handler : null));
        return wrapped;
    }

    public static void markConfirming(EntityPlayerMP player) {
        final Pending pending = get(player);
        if (pending != null) pending.confirming = true;
    }

    public static boolean isConfirming(EntityPlayerMP player) {
        final Pending pending = get(player);
        return pending != null && pending.confirming;
    }

    public static void clear(EntityPlayer player) {
        if (player != null) {
            PENDING.remove(player.getUniqueID());
            ABORTS.remove(player.getUniqueID());
        }
    }

    public static void abort(EntityPlayerMP player) {
        if (player == null) return;

        final Pending pending = PENDING.remove(player.getUniqueID());
        final AbortEntry abort = ABORTS.remove(player.getUniqueID());
        final Consumer<EntityPlayerMP> handler = pending != null ? pending.abort : abort != null ? abort.handler : null;
        try {
            if (handler != null) handler.accept(player);
        } catch (Exception e) {
            AE2TLog.error(e);
        } finally {
            ABORTS.remove(player.getUniqueID());
        }
    }

    public static void abortAll() {
        final Set<UUID> ids = new HashSet<>(PENDING.keySet());
        ids.addAll(ABORTS.keySet());

        for (UUID id : ids) {
            final Pending pending = PENDING.get(id);
            final AbortEntry abort = ABORTS.get(id);
            final EntityPlayerMP player = pending != null ? pending.player : abort != null ? abort.player : null;
            if (player != null) abort(player);
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player instanceof EntityPlayerMP player) abort(player);
    }

    private static Pending get(EntityPlayerMP player) {
        return player == null ? null : PENDING.get(player.getUniqueID());
    }

    private static final class Pending {

        private final EntityPlayerMP player;
        private final Consumer<EntityPlayerMP> abort;
        private volatile boolean confirming;

        private Pending(EntityPlayerMP player, Consumer<EntityPlayerMP> abort) {
            this.player = player;
            this.abort = abort;
        }
    }

    private record AbortEntry(EntityPlayerMP player, Consumer<EntityPlayerMP> handler) {}

    private static final class WrappedPrimaryGui extends PrimaryGui {

        private final PrimaryGui delegate;

        private WrappedPrimaryGui(PrimaryGui delegate) {
            super(null, delegate.getIcon(), null, ForgeDirection.UNKNOWN);
            this.delegate = delegate;
        }

        @Override
        public void open(EntityPlayer player) {
            try {
                this.delegate.open(player);
            } finally {
                clear(player);
            }
        }

        @Override
        public ItemStack getIcon() {
            return this.delegate.getIcon();
        }
    }
}
