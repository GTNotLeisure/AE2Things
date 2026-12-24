package com.asdflj.ae2thing.inventory;

/**
 * Optional capability for pattern terminals that expose the fluid substitution toggle.
 */
public interface IFluidSubstitutionPatternTerminal {

    boolean ae2t$isFluidSubstitution();

    void ae2t$setFluidSubstitution(boolean enabled);

}
