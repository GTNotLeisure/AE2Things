package com.asdflj.ae2thing.coremod.mixin.ae;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.crafting.v2.CraftingContext;

@SuppressWarnings("UnusedMixin")
@Mixin(value = CraftingContext.class, remap = false)
public abstract class MixinCraftingContext {

    @Inject(method = "isPatternComplex", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$skipItemOnlyComplexSimulation(ICraftingPatternDetails pattern,
        CallbackInfoReturnable<Boolean> cir) {
        if (pattern instanceof IFluidSubstitutionPatternDetails details && details.hasFluidSubstitutionInputs()) {
            cir.setReturnValue(false);
        }
    }
}
