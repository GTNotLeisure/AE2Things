package com.asdflj.ae2thing.inventory;

/**
 * Optional capability for pattern terminals that expose the fluid substitution toggle.
 */
public interface IFluidSubstitutionPatternTerminal {

    boolean isFluidSubstitution();

    void setFluidSubstitution(boolean enabled);

    default boolean canSubstituteFluids() {
        return this.isFluidSubstitution();
    }

    default void setSubstituteFluids(boolean enabled) {
        this.setFluidSubstitution(enabled);
    }
}
