package com.asdflj.ae2thing.coremod.mixin.thE;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import thaumicenergistics.common.container.ContainerDistillationPatternEncoder;
import thaumicenergistics.common.tiles.TileDistillationPatternEncoder;

@SuppressWarnings("UnusedMixin")
@Mixin(value = ContainerDistillationPatternEncoder.class, remap = false)
public interface AccessorContainerDistillationPatternEncoder {

    @Accessor("encoder")
    TileDistillationPatternEncoder ae2t$getTile();
}
