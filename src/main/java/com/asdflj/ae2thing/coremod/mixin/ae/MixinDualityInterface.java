package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.helpers.DualityInterface;
import appeng.tile.crafting.TileMolecularAssembler;

@SuppressWarnings("UnusedMixin")
@Mixin(DualityInterface.class)
public abstract class MixinDualityInterface {

    @Shadow(remap = false)
    private boolean isFluidInterface;

    @Redirect(
        method = "pushPattern(Lappeng/api/networking/crafting/ICraftingPatternDetails;Lnet/minecraft/inventory/InventoryCrafting;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/implementations/tiles/ICraftingMachine;pushPattern(Lappeng/api/networking/crafting/ICraftingPatternDetails;Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraftforge/common/util/ForgeDirection;)Z"),
        remap = false)
    private boolean ae2t$pushFluidSubstitutionToMolecularAssembler(ICraftingMachine machine,
        ICraftingPatternDetails patternDetails, InventoryCrafting table, ForgeDirection side) {
        if (machine instanceof TileMolecularAssembler) {
            if (!this.isFluidInterface && patternDetails instanceof IFluidSubstitutionPatternDetails details
                && details.ae2t$hasFluidSubstitutionInputs()) {
                return false;
            }
            if (this.isFluidInterface) {
                return machine.pushPattern(
                    patternDetails,
                    FluidSubstitutionHelper.normalizeCraftingInput(patternDetails, table),
                    side);
            }
        }
        return machine.pushPattern(patternDetails, table, side);
    }
}
