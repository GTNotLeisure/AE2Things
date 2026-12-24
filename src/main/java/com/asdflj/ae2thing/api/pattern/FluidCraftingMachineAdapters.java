package com.asdflj.ae2thing.api.pattern;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.crafting.ICraftingPatternDetails;

public final class FluidCraftingMachineAdapters {

    private static final List<IFluidCraftingMachineAdapter> ADAPTERS = new CopyOnWriteArrayList<>();

    private FluidCraftingMachineAdapters() {}

    public static void register(IFluidCraftingMachineAdapter adapter) {
        if (adapter == null) return;
        ADAPTERS.removeIf(existing -> existing.getMachineClass() == adapter.getMachineClass());
        ADAPTERS.add(adapter);
    }

    public static boolean pushPattern(ICraftingMachine machine, ICraftingPatternDetails patternDetails,
        InventoryCrafting table, ForgeDirection side) {
        for (final IFluidCraftingMachineAdapter adapter : ADAPTERS) {
            if (adapter.getMachineClass() == machine.getClass()) {
                return adapter.pushPattern(machine, patternDetails, table, side);
            }
        }
        for (final IFluidCraftingMachineAdapter adapter : ADAPTERS) {
            if (adapter.getMachineClass()
                .isInstance(machine)) {
                return adapter.pushPattern(machine, patternDetails, table, side);
            }
        }
        return machine.pushPattern(patternDetails, table, side);
    }
}
