package com.asdflj.ae2thing.api.pattern;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.crafting.ICraftingPatternDetails;

/**
 * Extension point for crafting machines that need a machine-specific view of a fluid-substituted crafting grid.
 * Adapters are registered by machine type and invoked by the DualityInterface push path before the machine sees the
 * crafting table.
 */
public interface IFluidCraftingMachineAdapter {

    Class<? extends ICraftingMachine> getMachineClass();

    boolean pushPattern(ICraftingMachine machine, ICraftingPatternDetails patternDetails, InventoryCrafting table,
        ForgeDirection side);
}
