package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.Slot;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.client.gui.IBlockingFilterGui;

import appeng.api.config.AdvancedBlockingMode;
import appeng.api.config.Upgrades;
import appeng.client.gui.implementations.GuiInterface;
import appeng.client.gui.implementations.GuiUpgradeable;
import appeng.container.implementations.ContainerInterface;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.container.slot.SlotFake;

@SuppressWarnings("UnusedMixin")
@Mixin(GuiInterface.class)
public abstract class MixinGuiInterface extends GuiUpgradeable implements IBlockingFilterGui {

    public MixinGuiInterface(ContainerUpgradeable container) {
        super(container);
    }

    @Override
    public boolean ae2t$hasBlockingFilter() {
        return this.bc.getInstalledUpgrades(Upgrades.ADVANCED_BLOCKING) > 0
            && ((ContainerInterface) this.cvb).getAdvancedBlockingMode() == AdvancedBlockingMode.BLOCK_ON_ALL;
    }

    @Override
    public boolean ae2t$handleBlockingFilterClick(int mouseX, int mouseY, int mouseButton) {
        if (!this.ae2t$hasBlockingFilter()) return false;
        final Slot slot = this.getSlot(mouseX, mouseY);
        if (slot instanceof SlotFake && slot.xDisplayPosition < 0
            && this.handleClickOrDragSlot(slot, this.getStackFromHand(), mouseButton)) {
            this.draggedSlots.add(slot);
            return true;
        }
        return false;
    }

    @Override
    public boolean ae2t$hideBlockingFilterSlot(int x, int y, int w, int h) {
        if (!this.ae2t$hasBlockingFilter()) return false;
        return x + w > this.getGuiLeft() - 86 && x < this.getGuiLeft() - 18
            && y + h > this.getGuiTop() + 73
            && y < this.getGuiTop() + 141;
    }

    @Inject(
        method = "drawBG",
        at = @At(
            value = "FIELD",
            target = "Lappeng/core/AEConfig;highlightPatternTypeMismatchInGUI:Z",
            opcode = Opcodes.GETFIELD),
        remap = false)
    private void ae2t$drawBlockingFilter(int offsetX, int offsetY, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.ae2t$hasBlockingFilter()) {
            this.drawTexturedModalRect(offsetX - 86, offsetY + 73, 178, 121, 68, 68);
        }
    }
}
