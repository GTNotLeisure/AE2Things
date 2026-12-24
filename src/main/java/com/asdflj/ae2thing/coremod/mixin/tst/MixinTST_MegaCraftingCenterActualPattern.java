package com.asdflj.ae2thing.coremod.mixin.tst;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaCraftingCenter;
import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;

@SuppressWarnings("UnusedMixin")
@Mixin(TST_MegaCraftingCenter.ActualPattern.class)
public abstract class MixinTST_MegaCraftingCenterActualPattern implements ICraftingPatternDetails {

    @Shadow(remap = false)
    protected IAEItemStack[] inputs;

    @Shadow(remap = false)
    public ICraftingPatternDetails originPattern;

    @Shadow(remap = false)
    public int multiplier;

    @Unique
    private IAEStack<?>[] ae2t$fluidInputs;

    @Inject(
        method = "<init>(Lappeng/api/networking/crafting/ICraftingPatternDetails;I)V",
        at = @At("RETURN"),
        remap = false)
    private void ae2t$captureFluidInputs(ICraftingPatternDetails origin, int multiplier, CallbackInfo ci) {
        if (!(this.originPattern instanceof IFluidSubstitutionPatternDetails details)
            || !details.ae2t$hasFluidSubstitutionInputs()) {
            return;
        }
        final IAEStack<?>[] condensed = origin.getCondensedAEInputs();
        final IAEStack<?>[] multiplied = new IAEStack<?>[condensed.length];
        for (int i = 0; i < condensed.length; i++) {
            final IAEStack<?> stack = condensed[i];
            if (stack != null) {
                multiplied[i] = stack.copy()
                    .setStackSize(ae2t$multiply(stack.getStackSize(), this.multiplier));
            }
        }
        this.ae2t$fluidInputs = multiplied;
    }

    @Override
    public IAEStack<?>[] getAEInputs() {
        if (this.ae2t$fluidInputs != null) return this.ae2t$fluidInputs;
        return this.inputs;
    }

    @Override
    public IAEStack<?>[] getCondensedAEInputs() {
        if (this.ae2t$fluidInputs != null) return this.ae2t$fluidInputs;
        return this.inputs;
    }

    @Override
    public IAEItemStack[] getInputs() {
        if (this.ae2t$fluidInputs == null) return this.inputs;
        return this.ae2t$itemInputs();
    }

    @Override
    public IAEItemStack[] getCondensedInputs() {
        if (this.ae2t$fluidInputs == null) return this.inputs;
        return this.ae2t$itemInputs();
    }

    @Unique
    private IAEItemStack[] ae2t$itemInputs() {
        final List<IAEItemStack> items = new ArrayList<>();
        for (final IAEStack<?> stack : this.ae2t$fluidInputs) {
            if (stack instanceof IAEItemStack) {
                items.add((IAEItemStack) stack);
            }
        }
        return items.toArray(new IAEItemStack[0]);
    }

    @Unique
    private static long ae2t$multiply(long stackSize, int multiplier) {
        if (stackSize <= 0) return stackSize;
        if (stackSize > Long.MAX_VALUE / multiplier) return Long.MAX_VALUE;
        return stackSize * multiplier;
    }
}
