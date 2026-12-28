package com.asdflj.ae2thing.client.gui.container.slot;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import appeng.container.slot.IOptionalSlotHost;
import appeng.container.slot.SlotFake;

public final class SlotBlockingFilter extends SlotFake {

    public static final int GROUP = 4;
    private final IOptionalSlotHost host;

    public SlotBlockingFilter(IInventory inventory, IOptionalSlotHost host, int index) {
        super(inventory, index, -78 + 18 * (index % 3), 81 + 18 * (index / 3));
        this.host = host;
    }

    @Override
    public boolean isEnabled() {
        return this.host.isSlotEnabled(GROUP);
    }

    @Override
    public void putStack(ItemStack stack) {
        if (!isEnabled()) return;
        if (stack != null) {
            stack = stack.copy();
            stack.stackSize = 1;
        }
        super.putStack(stack);
    }
}
