package com.asdflj.ae2thing.coremod.mixin.thaumcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import thaumcraft.common.container.ContainerArcaneWorkbench;
import thaumcraft.common.tiles.TileArcaneWorkbench;

@SuppressWarnings("UnusedMixin")
@Mixin(value = ContainerArcaneWorkbench.class, remap = false)
public interface AccessorArcaneWorkbench {

    @Accessor("tileEntity")
    TileArcaneWorkbench ae2t$getTile();
}
