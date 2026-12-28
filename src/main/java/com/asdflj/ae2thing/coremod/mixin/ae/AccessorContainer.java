package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@SuppressWarnings("UnusedMixin")
@Mixin(Container.class)
public interface AccessorContainer {

    @Invoker("addSlotToContainer")
    Slot ae2t$addSlotToContainer(Slot slot);
}
