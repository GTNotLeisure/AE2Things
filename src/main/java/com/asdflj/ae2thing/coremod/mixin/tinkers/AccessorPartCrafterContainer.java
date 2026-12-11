package com.asdflj.ae2thing.coremod.mixin.tinkers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import tconstruct.tools.inventory.PartCrafterContainer;
import tconstruct.tools.logic.PartBuilderLogic;

@SuppressWarnings("UnusedMixin")
@Mixin(value = PartCrafterContainer.class, remap = false)
public interface AccessorPartCrafterContainer {

    @Accessor("logic")
    PartBuilderLogic ae2t$getLogic();
}
