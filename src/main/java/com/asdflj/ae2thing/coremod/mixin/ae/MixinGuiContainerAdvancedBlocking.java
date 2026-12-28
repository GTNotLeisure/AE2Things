package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.client.gui.IBlockingFilterGui;

@SuppressWarnings("UnusedMixin")
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainerAdvancedBlocking {

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void ae2t$clickBlockingFilterSlot(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (this instanceof IBlockingFilterGui filterGui
            && filterGui.ae2t$handleBlockingFilterClick(mouseX, mouseY, mouseButton)) {
            ci.cancel();
        }
    }
}
