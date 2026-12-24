package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.tile.crafting.TileMolecularAssembler;
import appeng.tile.inventory.AppEngInternalInventory;

@SuppressWarnings("UnusedMixin")
@Mixin(TileMolecularAssembler.class)
public abstract class MixinTileMolecularAssembler {

    @Shadow(remap = false)
    private ICraftingPatternDetails myPlan;

    @Shadow(remap = false)
    private boolean forcePlan;

    @Redirect(
        method = "tickingRequest",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/tile/inventory/AppEngInternalInventory;setInventorySlotContents(ILnet/minecraft/item/ItemStack;)V"),
        remap = false)
    private void ae2t$suppressSubstitutedContainerReturn(AppEngInternalInventory inventory, int slot,
        ItemStack newItemStack) {
        if (this.forcePlan && this.myPlan instanceof IFluidSubstitutionPatternDetails details
            && details.getOriginalFluidContainer(slot) != null) {
            inventory.setInventorySlotContents(slot, null);
        } else {
            inventory.setInventorySlotContents(slot, newItemStack);
        }
    }
}
