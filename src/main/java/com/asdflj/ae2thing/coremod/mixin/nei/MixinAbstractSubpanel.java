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

import codechicken.nei.AbstractSubpanel;
import codechicken.nei.ItemPanels;

@SuppressWarnings("UnusedMixin")
@Mixin(value = AbstractSubpanel.class, remap = false)
public abstract class MixinAbstractSubpanel {

    @Shadow
    public abstract ItemStack getStackMouseOver(int mousex, int mousey);

    @Unique
    private boolean ae2t$requestedWirelessLookup;

    @Inject(method = "handleClick", at = @At("HEAD"), cancellable = true)
    private void ae2t$handleClick(int mousex, int mousey, int button, CallbackInfoReturnable<Boolean> cir) {
        this.ae2t$requestedWirelessLookup = false;

        if (button != 2) {
            return;
        }

        try {
            final WirelessQuickOrder.ClickResult result = WirelessQuickOrder.handleMiddleClick(
                this.getStackMouseOver(mousex, mousey),
                () -> ItemPanels.itemPanel.draggedStack = null);

            if (result == WirelessQuickOrder.ClickResult.handled) {
                cir.setReturnValue(true);
            } else if (result == WirelessQuickOrder.ClickResult.fallback) {
                this.ae2t$requestedWirelessLookup = true;
            }
        } catch (Exception ignored) {}
    }

    @Inject(method = "handleClick", at = @At("RETURN"), remap = false)
    private void ae2t$trackFallbackDrag(int mousex, int mousey, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 2 || !this.ae2t$requestedWirelessLookup) {
            return;
        }

        this.ae2t$requestedWirelessLookup = false;

        final ItemStack dragged = ItemPanels.itemPanel.draggedStack;
        WirelessQuickOrder.trackFallbackDrag(Minecraft.getMinecraft().currentScreen, dragged, () -> {
            if (ItemPanels.itemPanel.draggedStack == dragged) {
                ItemPanels.itemPanel.draggedStack = null;
            }
        });
    }
}
