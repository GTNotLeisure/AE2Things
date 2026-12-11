package com.asdflj.ae2thing.coremod.mixin.ae;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import appeng.container.ContainerSubGui;
import appeng.container.PrimaryGui;

@SuppressWarnings("UnusedMixin")
@Mixin(value = ContainerSubGui.class, remap = false)
public abstract class MixinContainerSubGui {

    @Inject(method = "setPrimaryGui", at = @At("HEAD"), cancellable = true)
    private void ae2t$skipInvalidPrimaryGui(PrimaryGui primaryGui, CallbackInfo ci) {
        // A close-only primary GUI has no icon, but is still required to complete the craft request.
        if (primaryGui == null) ci.cancel();
    }
}
