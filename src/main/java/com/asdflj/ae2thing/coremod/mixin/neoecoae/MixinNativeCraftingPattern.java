package com.asdflj.ae2thing.coremod.mixin.neoecoae;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import cn.dancingsnow.neoecoae.platform.ae2.crafting.IMolecularAssemblerSupportedPattern;
import cn.dancingsnow.neoecoae.platform.ae2.crafting.IPatternDetails;
import cn.dancingsnow.neoecoae.platform.ae2.crafting.NativeCraftingPattern;
import cn.dancingsnow.neoecoae.platform.ae2.key.AEItemKey;
import cn.dancingsnow.neoecoae.platform.ae2.key.AEKey;
import cn.dancingsnow.neoecoae.platform.ae2.key.GenericStack;
import cn.dancingsnow.neoecoae.platform.ae2.key.KeyCounter;
import cn.dancingsnow.neoecoae.platform.minecraft.crafting.CraftingInput;
import it.unimi.dsi.fastutil.objects.Object2LongMap;

@SuppressWarnings("UnusedMixin")
@Mixin(NativeCraftingPattern.class)
public abstract class MixinNativeCraftingPattern {

    @Inject(method = "fillCraftingGrid", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$fillFluidCraftingGrid(KeyCounter[] table,
        IMolecularAssemblerSupportedPattern.CraftingGridAccessor accessor, CallbackInfo ci) {
        final NativeCraftingPattern pattern = (NativeCraftingPattern) (Object) this;
        final ICraftingPatternDetails nativeDetails = pattern.nativeDetails();
        if (!(nativeDetails instanceof IFluidSubstitutionPatternDetails fluidDetails)
            || !fluidDetails.ae2t$hasFluidSubstitutionInputs()) {
            return;
        }
        final GenericStack[] sparse = pattern.getSparseInputs();
        final IPatternDetails.IInput[] condensed = pattern.getInputs();
        if (table.length != condensed.length) {
            throw new IllegalArgumentException("Native crafting input dimensions");
        }
        for (int slot = 0; slot < sparse.length; slot++) {
            final GenericStack sparseInput = sparse[slot];
            if (sparseInput == null) continue;
            int index = -1;
            for (int candidate = 0; candidate < condensed.length; candidate++) {
                if (condensed[candidate].getPossibleInputs()[0].what()
                    .equals(sparseInput.what())) {
                    index = candidate;
                    break;
                }
            }
            if (index < 0) {
                throw new IllegalStateException("Sparse source input missing from native compressed inputs");
            }
            boolean filled = false;
            for (Object2LongMap.Entry<AEKey> entry : table[index]) {
                final AEKey key = entry.getKey();
                final long amount = entry.getLongValue();
                if (key instanceof AEItemKey itemKey && amount > 0) {
                    accessor.set(slot, itemKey.toStack(1));
                    table[index].remove(key, 1L);
                    filled = true;
                    break;
                }
                if (!(key instanceof AEItemKey) && key.equals(sparseInput.what()) && amount >= sparseInput.amount()) {
                    final ItemStack container = fluidDetails.ae2t$getOriginalFluidContainer(slot);
                    if (container == null) {
                        throw new IllegalStateException("Missing original fluid container for native slot " + slot);
                    }
                    accessor.set(slot, container.copy());
                    table[index].remove(key, sparseInput.amount());
                    filled = true;
                    break;
                }
            }
            if (!filled) {
                throw new IllegalArgumentException("Missing materialized native crafting slot " + slot);
            }
        }
        ci.cancel();
    }

    @Inject(method = "getRemainingItems", at = @At("RETURN"), cancellable = true, remap = false)
    private void ae2t$removeFluidContainerRemainders(CraftingInput input, CallbackInfoReturnable<List<ItemStack>> cir) {
        final NativeCraftingPattern pattern = (NativeCraftingPattern) (Object) this;
        final ICraftingPatternDetails nativeDetails = pattern.nativeDetails();
        if (!(nativeDetails instanceof IFluidSubstitutionPatternDetails fluidDetails)
            || !fluidDetails.ae2t$hasFluidSubstitutionInputs()) {
            return;
        }
        final List<ItemStack> remaining = cir.getReturnValue();
        if (remaining == null) return;
        final List<ItemStack> items = input.items();
        final List<ItemStack> adjusted = new ArrayList<>(remaining);
        for (int slot = 0; slot < adjusted.size() && slot < items.size(); slot++) {
            if (ae2t$isOriginalFluidContainer(fluidDetails, items.get(slot))) {
                adjusted.set(slot, null);
            }
        }
        cir.setReturnValue(adjusted);
    }

    @Unique
    private static boolean ae2t$isOriginalFluidContainer(IFluidSubstitutionPatternDetails details, ItemStack stack) {
        if (stack == null) return false;
        for (int slot = 0; slot < 9; slot++) {
            final ItemStack original = details.ae2t$getOriginalFluidContainer(slot);
            if (original != null && original.getItem() == stack.getItem()
                && original.getItemDamage() == stack.getItemDamage()
                && ItemStack.areItemStackTagsEqual(original, stack)) {
                return true;
            }
        }
        return false;
    }
}
