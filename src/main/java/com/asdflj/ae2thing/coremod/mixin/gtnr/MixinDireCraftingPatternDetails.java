package com.asdflj.ae2thing.coremod.mixin.gtnr;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.xyp.gtneverreset.common.me.DireCraftingPatternDetails;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.helpers.PatternHelper;

@SuppressWarnings("UnusedMixin")
@Mixin(DireCraftingPatternDetails.class)
public abstract class MixinDireCraftingPatternDetails
    implements ICraftingPatternDetails, IFluidSubstitutionPatternDetails {

    @Final
    @Shadow(remap = false)
    private IAEItemStack[] inputs;

    @Shadow(remap = false)
    private IAEItemStack[] condensedInputs;

    @Shadow(remap = false)
    private int multiply;

    @Unique
    private IAEStack<?>[] ae2t$baseFluidInputs;

    @Unique
    private IAEStack<?>[] ae2t$fluidInputs;

    @Unique
    private IAEStack<?>[] ae2t$condensedFluidInputs;

    @Unique
    private ItemStack[] ae2t$fluidContainers;

    @Inject(
        method = "<init>(Lappeng/api/networking/crafting/ICraftingPatternDetails;)V",
        at = @At("RETURN"),
        remap = false)
    private void ae2t$captureFluidInputs(ICraftingPatternDetails is, CallbackInfo ci) {
        final IAEStack<?>[] sourceInputs = is.getAEInputs();
        boolean hasFluid = false;
        for (final IAEStack<?> stack : sourceInputs) {
            if (stack instanceof IAEFluidStack) {
                hasFluid = true;
                break;
            }
        }
        if (!hasFluid) return;
        this.ae2t$baseFluidInputs = ae2t$copy(sourceInputs);
        this.ae2t$fluidContainers = new ItemStack[sourceInputs.length];
        for (int slot = 0; slot < sourceInputs.length; slot++) {
            if (!(sourceInputs[slot] instanceof IAEFluidStack)) continue;
            ItemStack container = is instanceof IFluidSubstitutionPatternDetails details
                ? details.ae2t$getOriginalFluidContainer(slot)
                : null;
            this.ae2t$fluidContainers[slot] = container == null ? null : container.copy();
        }
        this.ae2t$applyFluidMultiplier();
    }

    @Inject(method = "setMultiply", at = @At("RETURN"), remap = false)
    private void ae2t$multiplyFluidInputs(int multiply, CallbackInfo ci) {
        if (this.ae2t$baseFluidInputs != null) {
            this.ae2t$applyFluidMultiplier();
        }
    }

    @Override
    public IAEStack<?>[] getAEInputs() {
        if (this.ae2t$fluidInputs != null) return this.ae2t$fluidInputs;
        return this.inputs;
    }

    @Override
    public IAEStack<?>[] getCondensedAEInputs() {
        if (this.ae2t$condensedFluidInputs != null) return this.ae2t$condensedFluidInputs;
        return this.condensedInputs;
    }

    @Override
    public boolean ae2t$canSubstituteFluids() {
        return this.ae2t$fluidInputs != null;
    }

    @Override
    public boolean ae2t$hasFluidSubstitutionInputs() {
        return this.ae2t$fluidInputs != null;
    }

    @Override
    public ItemStack ae2t$getOriginalFluidContainer(int slot) {
        if (this.ae2t$fluidContainers == null || slot < 0 || slot >= this.ae2t$fluidContainers.length) return null;
        final ItemStack container = this.ae2t$fluidContainers[slot];
        return container == null ? null : container.copy();
    }

    @Override
    public boolean isValidItemForSlot(int slot, IAEStack<?> stack, World world) {
        if (this.ae2t$fluidInputs != null && slot >= 0
            && slot < this.ae2t$fluidInputs.length
            && this.ae2t$fluidInputs[slot] instanceof IAEFluidStack expected) {
            if (!(stack instanceof IAEFluidStack actual)) return false;
            return actual.isSameType(expected) && actual.getStackSize() >= expected.getStackSize();
        }
        if (stack instanceof IAEItemStack item) {
            return this.isValidItemForSlot(slot, item.getItemStack(), world);
        }
        return false;
    }

    @Unique
    private void ae2t$applyFluidMultiplier() {
        final IAEStack<?>[] scaled = new IAEStack<?>[this.ae2t$baseFluidInputs.length];
        for (int i = 0; i < scaled.length; i++) {
            final IAEStack<?> stack = this.ae2t$baseFluidInputs[i];
            if (stack != null) {
                scaled[i] = stack.copy()
                    .setStackSize(ae2t$multiply(stack.getStackSize(), this.multiply));
            }
        }
        this.ae2t$fluidInputs = scaled;
        this.ae2t$condensedFluidInputs = PatternHelper.convertToCondensedAEList(scaled);
    }

    @Unique
    private static IAEStack<?>[] ae2t$copy(IAEStack<?>[] source) {
        final IAEStack<?>[] copy = new IAEStack<?>[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i] == null ? null : source[i].copy();
        }
        return copy;
    }

    @Unique
    private static long ae2t$multiply(long stackSize, int multiplier) {
        if (stackSize <= 0) return stackSize;
        if (stackSize > Long.MAX_VALUE / multiplier) return Long.MAX_VALUE;
        return stackSize * multiplier;
    }
}
