package com.asdflj.ae2thing.coremod.mixin.ae;

import java.util.Arrays;
import java.util.IdentityHashMap;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.config.FuzzyMode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.crafting.v2.CraftingContext;
import appeng.util.Platform;

@SuppressWarnings("UnusedMixin")
@Mixin(value = CraftingContext.class, remap = false)
public abstract class MixinCraftingContext {

    @Final
    @Shadow
    private IdentityHashMap<ICraftingPatternDetails, Boolean> isPatternComplexCache;

    @Inject(method = "isPatternComplex", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$simulateFluidPattern(ICraftingPatternDetails pattern, CallbackInfoReturnable<Boolean> cir) {
        if (!pattern.isCraftable()) {
            return;
        }
        final IAEStack<?>[] inputs = pattern.getAEInputs();
        if (inputs == null || Arrays.stream(inputs)
            .noneMatch(IAEFluidStack.class::isInstance)) return;
        final Boolean cached = this.isPatternComplexCache.get(pattern);
        if (cached != null) {
            cir.setReturnValue(cached);
            return;
        }
        final IAEItemStack[] itemInputs = new IAEItemStack[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            final IAEStack<?> input = inputs[i];
            if (input instanceof IAEItemStack item) {
                itemInputs[i] = item;
            } else if (input instanceof IAEFluidStack fluid) {
                itemInputs[i] = Platform.stackConvertPacket(fluid);
            }
        }
        final IAEItemStack[] mcOutputs = ((CraftingContext) (Object) this).simulateComplexCrafting(itemInputs, pattern);
        boolean complex = false;
        for (int i = 0; i < mcOutputs.length; i++) {
            if (i < inputs.length && inputs[i] instanceof IAEFluidStack) {
                continue;
            }
            if (mcOutputs[i] != null) {
                complex = true;
                break;
            }
        }

        if (!complex && pattern.canSubstitute()) {
            // noinspection DataFlowIssue
            final CraftingContext context = (CraftingContext) (Object) this;
            for (int slot = 0; slot < inputs.length && !complex; slot++) {
                final IAEStack<?> input = inputs[slot];
                if (!(input instanceof IAEItemStack itemInput)) continue;
                for (final IAEItemStack candidate : context.itemModel.findFuzzy(itemInput, FuzzyMode.IGNORE_ALL)) {
                    if (candidate == null || candidate.getStackSize() <= 0) continue;
                    final IAEItemStack candidateCopy = candidate.copy();
                    final ItemStack candidateStack = candidateCopy.getItemStack();
                    final Item candidateItem = candidateStack == null ? null : candidateStack.getItem();
                    if (candidateItem == null || !candidateItem.hasContainerItem(candidateStack)) continue;
                    if (Platform.getContainerItem(candidateStack) != null
                        && pattern.isValidItemForSlot(slot, candidate, context.world)) {
                        complex = true;
                        break;
                    }
                }
            }
        }
        this.isPatternComplexCache.put(pattern, complex);
        cir.setReturnValue(complex);
    }
}
