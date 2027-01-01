package com.asdflj.ae2thing.common.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.glodblock.github.common.item.ItemFluidPacket;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.networking.security.MachineSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.me.GridAccessException;
import appeng.tile.TileEvent;
import appeng.tile.events.TileEventType;
import appeng.tile.grid.AENetworkTile;
import appeng.util.Platform;
import appeng.util.item.AEItemStack;

public class TileGlobalFluidPacketDecoder extends AENetworkTile implements IGridTickable {

    private static final int BATCH_LIMIT = 64;

    public enum Status {
        DISABLED,
        NO_NETWORK,
        NO_POWER,
        NO_PACKET,
        ACTIVE,
        STORAGE_FULL,
        INVALID_PACKET
    }

    private final BaseActionSource ownActionSource = new MachineSource(this);
    private boolean enabled = false;
    private Status status = Status.DISABLED;

    public TileGlobalFluidPacketDecoder() {
        getProxy().setIdlePowerUsage(1D);
        getProxy().setFlags(appeng.api.networking.GridFlags.REQUIRE_CHANNEL);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Status getStatus() {
        return this.status;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        this.status = enabled ? Status.ACTIVE : Status.DISABLED;
        try {
            if (getProxy().getNode() != null) {
                getProxy().getTick()
                    .alertDevice(getProxy().getNode());
            }
        } catch (GridAccessException ignored) {}
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(5, 20, false, true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!this.enabled) {
            setStatus(Status.DISABLED);
            return TickRateModulation.SLEEP;
        }
        if (!getProxy().isActive() || node == null || node.getGrid() == null) {
            setStatus(Status.NO_NETWORK);
            return TickRateModulation.IDLE;
        }
        final IGrid grid = node.getGrid();
        final IEnergyGrid energy = grid.getCache(IEnergyGrid.class);
        final IStorageGrid storage = grid.getCache(IStorageGrid.class);
        if (energy == null || storage == null) {
            setStatus(Status.NO_NETWORK);
            return TickRateModulation.IDLE;
        }
        final IMEMonitor<IAEItemStack> itemMonitor = storage.getItemInventory();
        final IMEMonitor<IAEFluidStack> fluidMonitor = storage.getFluidInventory();
        if (itemMonitor == null || fluidMonitor == null) {
            setStatus(Status.NO_NETWORK);
            return TickRateModulation.IDLE;
        }
        if (energy.extractAEPower(1, Actionable.SIMULATE, PowerMultiplier.CONFIG) <= 0.0001) {
            setStatus(Status.NO_POWER);
            return TickRateModulation.IDLE;
        }

        final List<IAEItemStack> packetStacks = new ArrayList<>();
        for (IAEItemStack stack : itemMonitor.getStorageList()) {
            if (stack == null || stack.getStackSize() <= 0) continue;
            final ItemStack itemStack = stack.getItemStack();
            if (itemStack != null && itemStack.getItem() instanceof ItemFluidPacket) {
                packetStacks.add(stack.copy());
            }
        }
        if (packetStacks.isEmpty()) {
            setStatus(Status.NO_PACKET);
            return TickRateModulation.IDLE;
        }

        boolean progressed = false;
        boolean blocked = false;
        boolean invalid = false;
        int processed = 0;
        for (IAEItemStack packet : packetStacks) {
            if (processed >= BATCH_LIMIT) break;
            final ItemStack packetItem = packet.getItemStack();
            if (packetItem == null || !(packetItem.getItem() instanceof ItemFluidPacket)) continue;
            final IAEFluidStack fluid = ItemFluidPacket.getFluidAEStack(packetItem);
            if (fluid == null || fluid.getFluidStack() == null || fluid.getStackSize() <= 0) {
                invalid = true;
                continue;
            }
            final IAEFluidStack simulated = fluidInject(fluidMonitor, fluid.copy(), Actionable.SIMULATE);
            if (simulated != null && simulated.getStackSize() >= fluid.getStackSize()) {
                blocked = true;
                continue;
            }

            long remainingPackets = packet.getStackSize();
            while (remainingPackets > 0 && processed < BATCH_LIMIT) {
                final IAEItemStack request = packet.copy();
                request.setStackSize(1);
                final IAEItemStack extracted = Platform
                    .poweredExtraction(energy, itemMonitor, request, ownActionSource, Actionable.MODULATE);
                if (extracted == null) {
                    if (energy.extractAEPower(1, Actionable.SIMULATE, PowerMultiplier.CONFIG) <= 0.0001) {
                        setStatus(Status.NO_POWER);
                        return TickRateModulation.IDLE;
                    }
                    break;
                }

                final IAEFluidStack leftover = Platform
                    .poweredInsert(energy, fluidMonitor, fluid.copy(), ownActionSource, Actionable.MODULATE);
                final long leftoverAmount = leftover == null ? 0 : leftover.getStackSize();
                if (leftoverAmount >= fluid.getStackSize()) {
                    returnItem(itemMonitor, extracted);
                    blocked = true;
                    break;
                }
                remainingPackets--;
                processed++;
                progressed = true;
                if (leftoverAmount > 0) {
                    final ItemStack remainderItem = ItemFluidPacket.newStack(leftover);
                    if (remainderItem != null) {
                        final IAEItemStack remainder = AEItemStack.create(remainderItem);
                        remainder.setStackSize(1);
                        returnItem(itemMonitor, remainder);
                    }
                    blocked = true;
                    break;
                }
            }
        }

        if (progressed) {
            setStatus(Status.ACTIVE);
            return TickRateModulation.FASTER;
        }
        if (blocked) {
            setStatus(Status.STORAGE_FULL);
            return TickRateModulation.IDLE;
        }
        if (invalid) {
            setStatus(Status.INVALID_PACKET);
            return TickRateModulation.IDLE;
        }
        setStatus(Status.NO_PACKET);
        return TickRateModulation.IDLE;
    }

    private IAEFluidStack fluidInject(IMEMonitor<IAEFluidStack> fluidMonitor, IAEFluidStack stack, Actionable mode) {
        try {
            return fluidMonitor.injectItems(stack, mode, ownActionSource);
        } catch (RuntimeException ignored) {
            return stack;
        }
    }

    private void returnItem(IMEMonitor<IAEItemStack> itemMonitor, IAEItemStack stack) {
        try {
            final IAEItemStack leftover = itemMonitor.injectItems(stack, Actionable.MODULATE, ownActionSource);
            if (leftover != null && leftover.getStackSize() > 0) {
                dropStack(leftover.getItemStack());
            }
        } catch (RuntimeException e) {
            dropStack(stack.getItemStack());
        }
    }

    private void dropStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null || getWorldObj() == null) return;
        getWorldObj()
            .spawnEntityInWorld(new EntityItem(getWorldObj(), xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, stack));
    }

    private void setStatus(Status status) {
        if (this.status != status) this.status = status;
    }

    @TileEvent(TileEventType.WORLD_NBT_READ)
    public void readFromNBTEvent(NBTTagCompound data) {
        this.enabled = !data.hasKey("enabled") || data.getBoolean("enabled");
        this.status = this.enabled ? Status.NO_PACKET : Status.DISABLED;
    }

    @TileEvent(TileEventType.WORLD_NBT_WRITE)
    public NBTTagCompound writeToNBTEvent(NBTTagCompound data) {
        data.setBoolean("enabled", this.enabled);
        return data;
    }
}
