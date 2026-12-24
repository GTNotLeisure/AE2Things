package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;

import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.tile.crafting.TileMolecularAssembler;
import appeng.tile.inventory.AppEngInternalInventory;

@SuppressWarnings("UnusedMixin")
@Mixin(TileMolecularAssembler.class)
public abstract class MixinTileMolecularAssembler {

    @Shadow(remap = false)
    private ICraftingPatternDetails myPlan;

    @Unique
    private ICraftingPatternDetails ae2t$fluidSubstitutionPlan;

    @Inject(method = "tickingRequest", at = @At("HEAD"), remap = false)
    private void ae2t$captureFluidSubstitutionPlan(IGridNode node, int ticksSinceLastCall,
        CallbackInfoReturnable<TickRateModulation> cir) {
        this.ae2t$fluidSubstitutionPlan = this.myPlan;
    }

    @Redirect(
        method = "tickingRequest",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/tile/inventory/AppEngInternalInventory;setInventorySlotContents(ILnet/minecraft/item/ItemStack;)V"))
    private void ae2t$suppressSubstitutedContainerReturn(AppEngInternalInventory inventory, int slot,
        ItemStack newItemStack) {
        if (this.ae2t$fluidSubstitutionPlan instanceof IFluidSubstitutionPatternDetails details
            && details.ae2t$getOriginalFluidContainer(slot) != null) {
            inventory.setInventorySlotContents(slot, null);
        } else {
            inventory.setInventorySlotContents(slot, newItemStack);
        }
    }
}
