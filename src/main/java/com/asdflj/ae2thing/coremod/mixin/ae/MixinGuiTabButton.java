package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.api.CustomPrimaryGuiRenderer;

import appeng.client.gui.widgets.GuiTabButton;

@SuppressWarnings("UnusedMixin")
@Mixin(GuiTabButton.class)
public class MixinGuiTabButton {

    @Shadow(remap = false)
    private ItemStack myItem;

    @Unique
    private ItemStack ae2t$hiddenItem;

    @Inject(method = "drawButton", at = @At("HEAD"))
    private void ae2t$hideItem(Minecraft minecraft, int x, int y, CallbackInfo ci) {
        final GuiButton button = (GuiButton) (Object) this;
        if (!button.visible) return;

        if (!CustomPrimaryGuiRenderer.hasRenderer(myItem)) return;

        this.ae2t$hiddenItem = this.myItem;
        this.myItem = null;
    }

    @Inject(method = "drawButton", at = @At("RETURN"))
    private void ae2t$drawHead(Minecraft minecraft, int x, int y, CallbackInfo ci) {
        final GuiButton button = (GuiButton) (Object) this;
        final ItemStack stack = this.ae2t$hiddenItem;

        if (stack != null) {
            this.myItem = stack;
            this.ae2t$hiddenItem = null;
        }

        if (!button.visible) return;

        CustomPrimaryGuiRenderer
            .draw(minecraft, stack != null ? stack : this.myItem, button.xPosition + 3, button.yPosition + 3);
    }
}
