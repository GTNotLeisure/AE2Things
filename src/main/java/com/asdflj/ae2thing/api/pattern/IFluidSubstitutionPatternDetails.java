package com.asdflj.ae2thing.api.pattern;

import net.minecraft.item.ItemStack;

/**
 * Implemented by crafting patterns that can replace fluid-container ingredients with the fluid they consume.
 */
public interface IFluidSubstitutionPatternDetails {

    boolean ae2t$canSubstituteFluids();

    boolean ae2t$hasFluidSubstitutionInputs();

    ItemStack ae2t$getOriginalFluidContainer(int slot);
}
