package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.inventory.Container;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionContainer;
import com.asdflj.ae2thing.client.gui.FluidSubstitutionDisplay;
import com.asdflj.ae2thing.client.gui.widget.FluidSubstitutionButton;

import appeng.api.storage.data.IAEStack;
import appeng.client.gui.AEBaseGui;
import appeng.client.gui.implementations.GuiPatternTerm;
import appeng.client.gui.slots.VirtualMESlot;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.container.implementations.ContainerPatternTerm;

@SuppressWarnings("UnusedMixin")
@Mixin(GuiPatternTerm.class)
public abstract class MixinGuiPatternTerm extends AEBaseGui {

    @Shadow(remap = false)
    @Final
    private ContainerPatternTerm container;

    @Shadow(remap = false)
    protected GuiImgButton substitutionsEnabledBtn;

    @Unique
    private FluidSubstitutionButton ae2t$fluidSubstitutionButton;

    public MixinGuiPatternTerm(Container container) {
        super(container);
    }

    @Inject(method = "initGui", at = @At("RETURN"))
    private void ae2t$initFluidSubstitutionButton(CallbackInfo ci) {
        this.ae2t$fluidSubstitutionButton = new FluidSubstitutionButton(0, 0);
        this.buttonList.add(this.ae2t$fluidSubstitutionButton);
        this.ae2t$positionFluidSubstitutionButton();
        this.ae2t$updateFluidSubstitutionButton();
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"))
    private void ae2t$toggleFluidSubstitution(GuiButton btn, CallbackInfo ci) {
        if (btn == this.ae2t$fluidSubstitutionButton && this.container instanceof IFluidSubstitutionContainer toggle) {
            toggle.toggleFluidSubstitution();
        }
    }

    @Inject(method = "updateButtonVisibility", at = @At("TAIL"), remap = false)
    private void ae2t$displayFluidSubstitutionButton(CallbackInfo ci) {
        this.ae2t$updateFluidSubstitutionButton();
    }

    @Inject(method = "drawFG", at = @At("TAIL"), remap = false)
    private void ae2t$drawFluidSubstitutionButton(int offsetX, int offsetY, int mouseX, int mouseY, CallbackInfo ci) {
        this.ae2t$positionFluidSubstitutionButton();
    }

    @Unique
    private void ae2t$positionFluidSubstitutionButton() {
        if (this.ae2t$fluidSubstitutionButton == null || this.substitutionsEnabledBtn == null) return;
        this.ae2t$fluidSubstitutionButton.xPosition = this.substitutionsEnabledBtn.xPosition - 10;
        this.ae2t$fluidSubstitutionButton.yPosition = this.substitutionsEnabledBtn.yPosition + 10;
    }

    @Unique
    private void ae2t$updateFluidSubstitutionButton() {
        if (this.ae2t$fluidSubstitutionButton == null) return;
        final boolean crafting = this.container != null && this.container.isCraftingMode();
        this.ae2t$fluidSubstitutionButton.visible = crafting;
        this.ae2t$fluidSubstitutionButton.enabled = crafting;
        this.ae2t$fluidSubstitutionButton.setState(
            this.container instanceof IFluidSubstitutionContainer toggle && toggle.isFluidSubstitutionEnabled());
    }

    @Redirect(
        method = "handleItemTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/client/gui/slots/VirtualMESlot;getAEStack()Lappeng/api/storage/data/IAEStack;"),
        remap = false)
    private IAEStack<?> ae2t$displayFluidTooltipStack(VirtualMESlot slot) {
        return FluidSubstitutionDisplay.getView(slot);
    }
}
