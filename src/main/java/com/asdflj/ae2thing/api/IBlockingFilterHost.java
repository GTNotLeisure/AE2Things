package com.asdflj.ae2thing.api;

import net.minecraft.item.ItemStack;

import appeng.tile.inventory.AppEngInternalInventory;

public interface IBlockingFilterHost {

    AppEngInternalInventory ae2t$getBlockingFilter();

    boolean ae2t$isInBlockingFilter(ItemStack stack);
}
