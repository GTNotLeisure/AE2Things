package com.asdflj.ae2thing.api.adapter.pattern;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.api.pattern.IFluidCraftingMachineAdapter;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.tile.crafting.TileMolecularAssembler;

public final class MolecularAssemblerFluidCraftingAdapter implements IFluidCraftingMachineAdapter {

    @Override
    public Class<? extends ICraftingMachine> getMachineClass() {
        return TileMolecularAssembler.class;
    }

    @Override
    public boolean pushPattern(ICraftingMachine machine, ICraftingPatternDetails patternDetails,
        InventoryCrafting table, ForgeDirection side) {
        return machine
            .pushPattern(patternDetails, FluidSubstitutionHelper.normalizeCraftingInput(patternDetails, table), side);
    }
}
