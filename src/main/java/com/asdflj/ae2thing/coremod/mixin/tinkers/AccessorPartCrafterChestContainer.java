package com.asdflj.ae2thing.coremod.mixin.tinkers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import tconstruct.tools.inventory.PartCrafterChestContainer;
import tconstruct.tools.logic.PartBuilderLogic;

@SuppressWarnings("UnusedMixin")
@Mixin(value = PartCrafterChestContainer.class, remap = false)
public interface AccessorPartCrafterChestContainer {

    @Accessor("logic")
    PartBuilderLogic ae2t$getLogic();
}
