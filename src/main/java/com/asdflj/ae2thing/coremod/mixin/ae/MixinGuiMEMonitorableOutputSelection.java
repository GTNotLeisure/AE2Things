package com.asdflj.ae2thing.coremod.mixin.ae;

import java.util.List;

import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.client.gui.container.IRecipeOutputSelectionContainer;
import com.asdflj.ae2thing.client.gui.widget.IRecipeOutputPickerHost;
import com.asdflj.ae2thing.client.gui.widget.RecipeOutputOverlay;
import com.asdflj.ae2thing.client.localization.ButtonTooltips;

import appeng.client.gui.AEBaseGui;
import appeng.client.gui.implementations.GuiMEMonitorable;
import appeng.client.gui.implementations.GuiPatternTerm;
import appeng.container.implementations.ContainerPatternTerm;
import appeng.container.implementations.ContainerPatternTermEx;

@SuppressWarnings("UnusedMixin")
@Mixin(GuiMEMonitorable.class)
public abstract class MixinGuiMEMonitorableOutputSelection extends AEBaseGui implements IRecipeOutputPickerHost {

    @Shadow(remap = false)
    protected int rows;

    @Unique
    private RecipeOutputOverlay ae2t$recipeOutputOverlay;

    protected MixinGuiMEMonitorableOutputSelection(net.minecraft.inventory.Container container) {
        super(container);
    }

    @Inject(method = "initGui", at = @At("RETURN"))
    private void ae2t$initRecipeOutputOverlay(CallbackInfo ci) {
        // noinspection ConstantValue
        if (!((Object) this instanceof GuiPatternTerm gui)) return;
        if (!(gui.inventorySlots instanceof IRecipeOutputSelectionContainer container)) return;
        this.ae2t$recipeOutputOverlay = new RecipeOutputOverlay(
            gui,
            container,
            this.guiLeft,
            this.guiTop,
            this.guiLeft + this.xSize,
            this.guiTop + this.ySize);
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void ae2t$positionRecipeOutputOverlay(int mouseX, int mouseY, float btn, CallbackInfo ci) {
        this.ae2t$updateRecipeOutputOverlay();
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void ae2t$drawRecipeOutputPicker(int mouseX, int mouseY, float btn, CallbackInfo ci) {
        if (this.ae2t$recipeOutputOverlay != null) {
            this.ae2t$recipeOutputOverlay.drawPicker(mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void ae2t$mouseClicked(int xCoord, int yCoord, int btn, CallbackInfo ci) {
        if (this.ae2t$recipeOutputOverlay != null && this.ae2t$recipeOutputOverlay.mouseClicked(xCoord, yCoord, btn))
            ci.cancel();
    }

    @Inject(method = "mouseWheelEvent", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$mouseWheel(int x, int y, int wheel, CallbackInfoReturnable<Boolean> cir) {
        if (this.ae2t$recipeOutputOverlay != null && this.ae2t$recipeOutputOverlay.mouseWheel(x, y, wheel)) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @Override
    public boolean ae2t$isOutputPickerAt(int mouseX, int mouseY) {
        return this.ae2t$recipeOutputOverlay != null && this.ae2t$recipeOutputOverlay.isPickerAt(mouseX, mouseY);
    }

    @Inject(method = "handleItemTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$suppressPickerItemTooltip(ItemStack stack, int mouseX, int mouseY, List<String> currentToolTip,
        CallbackInfoReturnable<List<String>> cir) {
        if (this.ae2t$isOutputPickerAt(mouseX, mouseY)) {
            currentToolTip.clear();
            cir.setReturnValue(currentToolTip);
        }
    }

    @Inject(method = "handleItemTooltip", at = @At("RETURN"), remap = false)
    private void ae2t$outputSelectionTooltip(ItemStack stack, int mouseX, int mouseY, List<String> currentToolTip,
        CallbackInfoReturnable<List<String>> cir) {
        if (this.ae2t$recipeOutputOverlay != null
            && this.ae2t$recipeOutputOverlay.isOutputSelectionAt(mouseX, mouseY)) {
            final List<String> tooltip = cir.getReturnValue();
            if (tooltip != null) tooltip.add(ButtonTooltips.output_selector_open.getLocal());
        }
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void ae2t$keyTyped(char character, int key, CallbackInfo ci) {
        if (key == Keyboard.KEY_ESCAPE && this.ae2t$recipeOutputOverlay != null
            && this.ae2t$recipeOutputOverlay.closePicker()) ci.cancel();
    }

    @Unique
    private void ae2t$updateRecipeOutputOverlay() {
        if (this.ae2t$recipeOutputOverlay == null) return;
        // noinspection DataFlowIssue
        final GuiPatternTerm gui = (GuiPatternTerm) (Object) this;
        if (!(gui.inventorySlots instanceof ContainerPatternTerm container)) return;
        int x = 110;
        int y = 39;
        boolean primaryOutputVisible = true;
        if (container instanceof ContainerPatternTermEx extended) {
            x = extended.invertedSync.get() ? 58 : 112;
            y = 32;
            primaryOutputVisible = extended.activePageSync.get() == 0;
        }
        this.ae2t$recipeOutputOverlay.setPrimaryOutputPosition(this.guiLeft + x, this.guiTop + this.rows * 18 + y);
        this.ae2t$recipeOutputOverlay.setPrimaryOutputVisible(primaryOutputVisible);
        this.ae2t$recipeOutputOverlay.updateVisibility();
    }
}
