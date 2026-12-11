package com.asdflj.ae2thing.coremod.mixin.tinkers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import tconstruct.tools.inventory.FurnaceContainer;
import tconstruct.tools.logic.FurnaceLogic;

@SuppressWarnings("UnusedMixin")
@Mixin(value = FurnaceContainer.class, remap = false)
public interface AccessorFurnaceContainer {

    @Accessor("furnace")
    FurnaceLogic ae2t$getLogic();
}
