package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.asdflj.ae2thing.client.gui.FluidSubstitutionDisplay;

import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEStack;
import appeng.client.gui.slots.VirtualMEPatternSlot;
import appeng.client.gui.slots.VirtualMESlot;

@SuppressWarnings("UnusedMixin")
@Mixin(VirtualMESlot.class)
public abstract class MixinVirtualMESlot {

    @Redirect(
        method = { "drawStackAndOverlay", "drawNEIOverlay" },
        at = @At(
            value = "INVOKE",
            target = "Lappeng/client/gui/slots/VirtualMESlot;getAEStack()Lappeng/api/storage/data/IAEStack;"),
        remap = false)
    private IAEStack<?> ae2t$fluidSubstitutionView(VirtualMESlot slot) {
        return FluidSubstitutionDisplay.getView(slot);
    }

    @Redirect(
        method = "drawStackAndOverlay",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/storage/data/IAEStack;drawOverlayInGui(Lnet/minecraft/client/Minecraft;IIZZZZ)V"),
        remap = false)
    private void ae2t$showFluidAmountInPatternSlot(IAEStack<?> stack, Minecraft mc, int x, int y, boolean showAmount,
        boolean showAmountAlways, boolean showCraftableText, boolean showCraftableIcon) {
        // noinspection ConstantValue
        final boolean show = showAmount
            || ((Object) this instanceof VirtualMEPatternSlot && stack instanceof IAEFluidStack);
        stack.drawOverlayInGui(mc, x, y, show, showAmountAlways, showCraftableText, showCraftableIcon);
    }
}
