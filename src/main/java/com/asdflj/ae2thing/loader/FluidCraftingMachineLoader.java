package com.asdflj.ae2thing.loader;

import com.asdflj.ae2thing.api.adapter.pattern.MolecularAssemblerFluidCraftingAdapter;
import com.asdflj.ae2thing.api.pattern.FluidCraftingMachineAdapters;

public final class FluidCraftingMachineLoader implements Runnable {

    public static final FluidCraftingMachineLoader INSTANCE = new FluidCraftingMachineLoader();

    private FluidCraftingMachineLoader() {}

    @Override
    public void run() {
        FluidCraftingMachineAdapters.register(new MolecularAssemblerFluidCraftingAdapter());
    }
}
