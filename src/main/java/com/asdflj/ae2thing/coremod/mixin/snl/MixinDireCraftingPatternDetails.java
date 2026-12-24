package com.asdflj.ae2thing.coremod.mixin.snl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.science.gtnl.utils.DireCraftingPatternDetails;

import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.helpers.PatternHelper;

@SuppressWarnings("UnusedMixin")
@Mixin(DireCraftingPatternDetails.class)
public abstract class MixinDireCraftingPatternDetails {

    @Shadow(remap = false)
    private IAEItemStack[] inputs;

    @Shadow(remap = false)
    private IAEItemStack[] condensedInputs;

    @Unique
    private IAEStack<?>[] ae2t$fluidInputs;

    @Unique
    private IAEStack<?>[] ae2t$condensedFluidInputs;

    @Inject(
        method = "<init>([Lappeng/api/storage/data/IAEStack;[Lappeng/api/storage/data/IAEStack;I)V",
        at = @At("RETURN"),
        remap = false)
    private void ae2t$captureFluidInputs(IAEStack<?>[] inputs, IAEStack<?>[] outputs, int multiply, CallbackInfo ci) {
        boolean hasFluid = false;
        for (final IAEStack<?> stack : inputs) {
            if (stack instanceof IAEFluidStack) {
                hasFluid = true;
                break;
            }
        }
        if (!hasFluid) return;
        final int multiplier = Math.max(1, multiply);
        final IAEStack<?>[] fluidInputs = new IAEStack<?>[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            final IAEStack<?> stack = inputs[i];
            if (stack != null) {
                fluidInputs[i] = stack.copy()
                    .setStackSize(ae2t$multiply(stack.getStackSize(), multiplier));
            }
        }
        this.ae2t$fluidInputs = fluidInputs;
        this.ae2t$condensedFluidInputs = PatternHelper.convertToCondensedAEList(fluidInputs);
    }

    public IAEStack<?>[] getAEInputs() {
        if (this.ae2t$fluidInputs != null) return this.ae2t$fluidInputs;
        return (IAEStack<?>[]) (Object) this.inputs;
    }

    public IAEStack<?>[] getCondensedAEInputs() {
        if (this.ae2t$condensedFluidInputs != null) return this.ae2t$condensedFluidInputs;
        return (IAEStack<?>[]) (Object) this.condensedInputs;
    }

    @Unique
    private static long ae2t$multiply(long stackSize, int multiplier) {
        if (stackSize <= 0) return stackSize;
        if (stackSize > Long.MAX_VALUE / multiplier) return Long.MAX_VALUE;
        return stackSize * multiplier;
    }
}
