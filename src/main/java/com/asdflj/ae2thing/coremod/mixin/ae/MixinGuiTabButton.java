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

import com.asdflj.ae2thing.client.gui.PrimaryGuiHeadRenderer;

import appeng.client.gui.widgets.GuiTabButton;

@SuppressWarnings("UnusedMixin")
@Mixin(value = GuiTabButton.class, remap = false)
public class MixinGuiTabButton {

    @Shadow
    private ItemStack myItem;

    @Unique
    private ItemStack ae2t$hiddenHead;

    @Inject(method = "drawButton", at = @At("HEAD"))
    private void ae2t$hideItem(Minecraft minecraft, int x, int y, CallbackInfo ci) {
        final GuiButton button = (GuiButton) (Object) this;
        if (!button.visible) return;

        if (!PrimaryGuiHeadRenderer.isCustomHead(myItem)) return;

        this.ae2t$hiddenHead = this.myItem;
        this.myItem = null;
    }

    @Inject(method = "drawButton", at = @At("RETURN"))
    private void ae2t$drawHead(Minecraft minecraft, int x, int y, CallbackInfo ci) {
        final GuiButton button = (GuiButton) (Object) this;
        final ItemStack stack = this.ae2t$hiddenHead;

        if (stack != null) {
            this.myItem = stack;
            this.ae2t$hiddenHead = null;
        }

        if (!button.visible) return;

        PrimaryGuiHeadRenderer
            .draw(minecraft, stack != null ? stack : this.myItem, button.xPosition + 3, button.yPosition + 3);
    }
}
