package com.asdflj.ae2thing.api.pattern;

import net.minecraft.item.ItemStack;

/**
 * Implemented by crafting patterns that can replace bucket-like ingredients with a fluid stack.
 */
public interface IFluidSubstitutionPatternDetails {

    boolean canSubstituteFluids();

    boolean hasFluidSubstitutionInputs();

    ItemStack getOriginalFluidContainer(int slot);
}
