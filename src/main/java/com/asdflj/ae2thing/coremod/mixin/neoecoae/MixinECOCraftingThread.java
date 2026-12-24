package com.asdflj.ae2thing.coremod.mixin.neoecoae;

import java.util.List;
import java.util.UUID;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import cn.dancingsnow.neoecoae.crafting.execution.fastpath.ECOExtractedPatternExecution;
import cn.dancingsnow.neoecoae.crafting.execution.worker.ECOCraftingControllerHost;
import cn.dancingsnow.neoecoae.crafting.execution.worker.ECOCraftingThread;
import cn.dancingsnow.neoecoae.platform.ae2.crafting.NativeCraftingPattern;
import cn.dancingsnow.neoecoae.platform.ae2.key.AEFluidKey;
import cn.dancingsnow.neoecoae.platform.ae2.key.GenericStack;

@SuppressWarnings("UnusedMixin")
@Mixin(ECOCraftingThread.class)
public abstract class MixinECOCraftingThread {

    @Final
    @Shadow(remap = false)
    private List<ItemStack> inputItems;

    @Final
    @Shadow(remap = false)
    private List<GenericStack> batchInputItems;

    @Inject(method = "acceptPattern", at = @At("RETURN"), remap = false)
    private void ae2t$preserveFluidRecoveryInputs(ECOExtractedPatternExecution execution,
        ECOCraftingControllerHost controller, UUID craftingJobId, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        if (!(execution.molecularPattern() instanceof NativeCraftingPattern nativePattern)) return;
        final ICraftingPatternDetails details = nativePattern.nativeDetails();
        if (!(details instanceof IFluidSubstitutionPatternDetails fluidDetails)
            || !fluidDetails.ae2t$hasFluidSubstitutionInputs()) return;

        this.inputItems.removeIf(stack -> ae2t$isOriginalFluidContainer(fluidDetails, stack));
        for (final GenericStack stack : execution.inputItems()) {
            if (stack != null && stack.what() instanceof AEFluidKey) {
                this.batchInputItems.add(new GenericStack(stack.what(), stack.amount()));
            }
        }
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
