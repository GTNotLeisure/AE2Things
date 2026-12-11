package com.asdflj.ae2thing.coremod.mixin.forestry;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import forestry.core.gui.ContainerTile;

@SuppressWarnings("UnusedMixin")
@Mixin(value = ContainerTile.class, remap = false)
public interface AccessorContainerTile {

    @Accessor("tile")
    TileEntity ae2t$getTile();
}
