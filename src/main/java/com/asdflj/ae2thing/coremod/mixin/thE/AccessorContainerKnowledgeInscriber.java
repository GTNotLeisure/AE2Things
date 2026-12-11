package com.asdflj.ae2thing.coremod.mixin.thE;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import thaumicenergistics.common.container.ContainerKnowledgeInscriber;
import thaumicenergistics.common.tiles.TileKnowledgeInscriber;

@SuppressWarnings("UnusedMixin")
@Mixin(value = ContainerKnowledgeInscriber.class, remap = false)
public interface AccessorContainerKnowledgeInscriber {

    @Accessor("inscriber")
    TileKnowledgeInscriber ae2t$getTile();
}
