package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.IInventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import appeng.util.inv.AdaptorIInventory;

@SuppressWarnings("UnusedMixin")
@Mixin(AdaptorIInventory.class)
public interface AccessorAdaptorIInventory {

    @Accessor(value = "i", remap = false)
    IInventory ae2t$getInventory();
}
