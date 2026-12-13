package com.asdflj.ae2thing.coremod.mixin.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.nei.WirelessQuickOrder;

import codechicken.nei.PanelWidget;
import codechicken.nei.Widget;
import codechicken.nei.guihook.IContainerTooltipHandler;

@SuppressWarnings("UnusedMixin")
@Mixin(value = PanelWidget.class, remap = false)
public abstract class MixinPanelWidget extends Widget implements IContainerTooltipHandler {

    @Shadow
    public abstract ItemStack getStackMouseOver(int mousex, int mousey);

    @Shadow
    public ItemStack draggedStack;

    @Unique
    private boolean ae2t$requestedWirelessLookup;

    @Inject(method = "handleClick", at = @At(value = "HEAD"), cancellable = true)
    public void handleClick(int mousex, int mousey, int button, CallbackInfoReturnable<Boolean> cir) {
        this.ae2t$requestedWirelessLookup = false;
        if (button != 2) return;
        try {
            final WirelessQuickOrder.ClickResult result = WirelessQuickOrder
                .handleMiddleClick(this.getStackMouseOver(mousex, mousey), () -> this.draggedStack = null);
            if (result == WirelessQuickOrder.ClickResult.handled) {
                cir.setReturnValue(true);
            } else if (result == WirelessQuickOrder.ClickResult.fallback) {
                this.ae2t$requestedWirelessLookup = true;
            }
        } catch (Exception ignored) {}
    }

    @Inject(method = "handleClick", at = @At("RETURN"))
    private void ae2t$trackWirelessLookupDrag(int mousex, int mousey, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 2 || !this.ae2t$requestedWirelessLookup) return;

        this.ae2t$requestedWirelessLookup = false;

        final ItemStack dragged = this.draggedStack;
        WirelessQuickOrder.trackFallbackDrag(Minecraft.getMinecraft().currentScreen, dragged, () -> {
            if (this.draggedStack == dragged) {
                this.draggedStack = null;
            }
        });
    }
}
