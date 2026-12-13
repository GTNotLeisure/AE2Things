package com.asdflj.ae2thing.pin;

import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.util.Util;

import appeng.api.storage.data.IAEStack;

public final class PinIdentity {

    private PinIdentity() {}

    public static boolean wasInserted(IAEStack<?> before, ItemStack remainder) {
        if (before == null || before.getStackSize() <= 0) return false;
        if (remainder == null) return true;
        IAEStack<?> after = Util.fromInventoryItem(remainder);
        return after != null && wasInsertedAmount(before, after);
    }

    static boolean wasInsertedAmount(IAEStack<?> before, IAEStack<?> after) {
        if (before == null || before.getStackSize() <= 0) return false;
        if (after == null) return true;
        return before.isSameType(after) && after.getStackSize() >= 0 && after.getStackSize() < before.getStackSize();
    }
}
