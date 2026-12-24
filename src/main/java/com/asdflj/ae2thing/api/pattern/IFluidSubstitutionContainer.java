package com.asdflj.ae2thing.api.pattern;

/**
 * Client/server view of the fluid substitution toggle in the regular pattern terminal container.
 */
public interface IFluidSubstitutionContainer {

    boolean isFluidSubstitutionEnabled();

    void toggleFluidSubstitution();
}
