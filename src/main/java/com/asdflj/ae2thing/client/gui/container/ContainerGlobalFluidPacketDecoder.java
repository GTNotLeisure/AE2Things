package com.asdflj.ae2thing.client.gui.container;

import net.minecraft.entity.player.InventoryPlayer;

import com.asdflj.ae2thing.common.tile.TileGlobalFluidPacketDecoder;

import appeng.container.AEBaseContainer;
import appeng.container.sync.SyncRegistrar;
import appeng.container.sync.handlers.BooleanSyncHandler;
import appeng.container.sync.handlers.IntSyncHandler;
import appeng.util.Platform;

public class ContainerGlobalFluidPacketDecoder extends AEBaseContainer {

    private final TileGlobalFluidPacketDecoder tile;
    private final BooleanSyncHandler enabledSync;
    private final IntSyncHandler statusSync;
    public boolean enabled;
    public int status;

    public ContainerGlobalFluidPacketDecoder(InventoryPlayer ip, TileGlobalFluidPacketDecoder host) {
        super(ip, host);
        this.tile = host;
        this.enabled = host.isEnabled();
        this.status = host.getStatus()
            .ordinal();
        final SyncRegistrar sync = this.syncRegistrar();
        this.enabledSync = sync.booleanS2C("enabled")
            .onClientChange((oldValue, newValue) -> this.enabled = newValue);
        this.statusSync = sync.intS2C("status")
            .onClientChange((oldValue, newValue) -> this.status = newValue);
        this.bindPlayerInventory(ip, 0, 84);
    }

    public boolean isDecoderEnabled() {
        return this.enabled;
    }

    public int getDecoderStatus() {
        return this.status;
    }

    public void setEnabled(boolean enabled) {
        if (!Platform.isServer()) return;
        this.tile.setEnabled(enabled);
        this.enabled = enabled;
        this.enabledSync.set(enabled);
    }

    @Override
    public void detectAndSendChanges() {
        if (Platform.isServer()) {
            this.enabledSync.set(this.tile.isEnabled());
            this.statusSync.set(
                this.tile.getStatus()
                    .ordinal());
        }
        super.detectAndSendChanges();
    }
}
