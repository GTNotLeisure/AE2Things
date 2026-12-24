package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.crafting.v2.CraftingRequest;
import appeng.crafting.v2.resolvers.CraftableItemResolver.CraftFromPatternTask;
import appeng.util.Platform;

@SuppressWarnings("UnusedMixin")
@Mixin(CraftFromPatternTask.class)
public abstract class MixinCraftableItemResolverCraftFromPatternTask {

    @Redirect(
        method = "calculateOneStep",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/crafting/v2/CraftingRequest;getOneResolvedType()Lappeng/api/storage/data/IAEStack;"),
        remap = false)
    private IAEStack<?> ae2t$useFluidPlaceholderForComplexSimulation(CraftingRequest request) {
        final IAEStack<?> resolved = request.getOneResolvedType();
        if (resolved instanceof IAEFluidStack) {
            final IAEItemStack placeholder = Platform.stackConvertPacket(resolved);
            if (placeholder != null) return placeholder;
        }
        return resolved;
    }

    @Inject(
        method = "isValidSubstitute(Lappeng/api/storage/data/IAEStack;Lappeng/api/storage/data/IAEStack;Lnet/minecraft/world/World;I)Z",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void ae2t$validateFluidSubstitute(IAEStack<?> reference, IAEStack<?> stack, World world, int slot,
        CallbackInfoReturnable<Boolean> cir) {
        if (!(stack instanceof IAEFluidStack)) return;
        final ICraftingPatternDetails pattern = ((CraftFromPatternTask) (Object) this).pattern;
        if (pattern != null) {
            cir.setReturnValue(pattern.isValidItemForSlot(slot, stack, world));
        }
    }
}
