package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.helpers.PatternHelper;

@SuppressWarnings("UnusedMixin")
@Mixin(PatternHelper.class)
public abstract class MixinPatternHelper implements ICraftingPatternDetails, IFluidSubstitutionPatternDetails {

    @Shadow(remap = false)
    @Final
    private IAEItemStack[] inputs;

    @Shadow(remap = false)
    @Final
    private IAEItemStack[] condensedInputs;

    @Shadow(remap = false)
    @Final
    private InventoryCrafting crafting;

    @Shadow(remap = false)
    @Final
    private boolean isCrafting;

    @Unique
    private boolean ae2t$canSubstituteFluids;

    @Unique
    private boolean ae2t$hasFluidSubstitutionInputs;

    @Unique
    private IAEStack<?>[] ae2t$fluidInputs;

    @Unique
    private IAEStack<?>[] ae2t$condensedFluidInputs;

    @Inject(
        method = "<init>(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;)V",
        at = @At("RETURN"),
        remap = false)
    private void ae2t$initFluidSubstitution(ItemStack is, World w, CallbackInfo ci) {
        final NBTTagCompound tag = is == null ? null : is.getTagCompound();
        this.ae2t$canSubstituteFluids = this.isCrafting && FluidSubstitutionHelper.isEnabled(tag);
        if (!this.ae2t$canSubstituteFluids) return;

        final IAEStack<?>[] fluidInputs = new IAEStack<?>[this.inputs.length];
        boolean hasFluid = false;
        for (int slot = 0; slot < this.inputs.length; slot++) {
            if (this.inputs[slot] == null) continue;
            final IAEFluidStack fluid = FluidSubstitutionHelper.getFluidSubstitute(this.crafting.getStackInSlot(slot));
            if (fluid != null) {
                fluidInputs[slot] = fluid;
                hasFluid = true;
            } else {
                fluidInputs[slot] = this.inputs[slot];
            }
        }
        if (hasFluid) {
            this.ae2t$hasFluidSubstitutionInputs = true;
            this.ae2t$fluidInputs = fluidInputs;
            this.ae2t$condensedFluidInputs = PatternHelper.convertToCondensedAEList(fluidInputs);
        }
    }

    @Unique
    private IAEFluidStack ae2t$getFluidInput(int slot) {
        if (!this.ae2t$hasFluidSubstitutionInputs || slot < 0
            || slot >= this.inputs.length
            || this.inputs[slot] == null) return null;
        return FluidSubstitutionHelper.getFluidSubstitute(this.crafting.getStackInSlot(slot));
    }

    @Override
    public IAEStack<?>[] getAEInputs() {
        return this.ae2t$fluidInputs == null ? this.inputs : this.ae2t$fluidInputs;
    }

    @Override
    public IAEStack<?>[] getCondensedAEInputs() {
        return this.ae2t$condensedFluidInputs == null ? this.condensedInputs : this.ae2t$condensedFluidInputs;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public boolean canSubstituteFluids() {
        return this.ae2t$canSubstituteFluids;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public boolean hasFluidSubstitutionInputs() {
        return this.ae2t$hasFluidSubstitutionInputs;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public ItemStack getOriginalFluidContainer(int slot) {
        if (this.ae2t$fluidInputs == null || slot < 0
            || slot >= this.ae2t$fluidInputs.length
            || !(this.ae2t$fluidInputs[slot] instanceof IAEFluidStack)) return null;
        final ItemStack stack = this.crafting.getStackInSlot(slot);
        return stack == null ? null : stack.copy();
    }

    @Inject(
        method = "isValidItemForSlot(ILappeng/api/storage/data/IAEStack;Lnet/minecraft/world/World;)Z",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void ae2t$validateFluidInput(int slotIndex, IAEStack<?> i, World w, CallbackInfoReturnable<Boolean> cir) {
        if (this.ae2t$fluidInputs == null || slotIndex < 0 || slotIndex >= this.ae2t$fluidInputs.length) return;
        final IAEStack<?> expected = this.ae2t$fluidInputs[slotIndex];
        if (!(expected instanceof IAEFluidStack expectedFluid)) return;
        if (i instanceof IAEFluidStack actual && actual.isSameType(expectedFluid)
            && actual.getStackSize() >= expectedFluid.getStackSize()) {
            cir.setReturnValue(true);
        } else {
            cir.setReturnValue(false);
        }
    }

    @Inject(
        method = "isValidItemForSlot(ILnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;)Z",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void ae2t$validateFluidPlaceholder(int slotIndex, ItemStack i, World w,
        CallbackInfoReturnable<Boolean> cir) {
        final IAEFluidStack expected = this.ae2t$getFluidInput(slotIndex);
        if (expected == null || i == null) return;
        final IAEFluidStack actual = FluidSubstitutionHelper.getFluidFromPlaceholder(i);
        if (actual != null && actual.isSameType(expected) && actual.getStackSize() >= expected.getStackSize()) {
            cir.setReturnValue(true);
        }
    }
}
