package com.asdflj.ae2thing.coremod.mixin.thE;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import thaumicenergistics.common.container.ContainerEssentiaVibrationChamber;
import thaumicenergistics.common.tiles.TileEssentiaVibrationChamber;

@SuppressWarnings("UnusedMixin")
@Mixin(value = ContainerEssentiaVibrationChamber.class, remap = false)
public interface AccessorContainerEssentiaVibrationChamber {

    @Accessor("chamber")
    TileEssentiaVibrationChamber ae2t$getTile();
}
