package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.asdflj.ae2thing.api.pattern.FluidCraftingMachineAdapters;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.helpers.DualityInterface;

@SuppressWarnings("UnusedMixin")
@Mixin(DualityInterface.class)
public abstract class MixinDualityInterface {

    @Redirect(
        method = "pushPattern(Lappeng/api/networking/crafting/ICraftingPatternDetails;Lnet/minecraft/inventory/InventoryCrafting;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/implementations/tiles/ICraftingMachine;pushPattern(Lappeng/api/networking/crafting/ICraftingPatternDetails;Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraftforge/common/util/ForgeDirection;)Z"),
        remap = false)
    private boolean ae2t$pushThroughCraftingMachineAdapter(ICraftingMachine machine,
        ICraftingPatternDetails patternDetails, InventoryCrafting table, ForgeDirection side) {
        return FluidCraftingMachineAdapters.pushPattern(machine, patternDetails, table, side);
    }
}
