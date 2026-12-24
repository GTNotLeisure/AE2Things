package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.parts.IPatternTerminal;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.StorageName;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.container.ContainerNull;
import appeng.helpers.PatternEncodingHelper;
import appeng.tile.inventory.IAEStackInventory;
import appeng.util.Platform;
import appeng.util.item.AEItemStack;

@SuppressWarnings("UnusedMixin")
@Mixin(PatternEncodingHelper.class)
public abstract class MixinPatternEncodingHelper {

    @Inject(method = "encode", at = @At("HEAD"), remap = false)
    private static void ae2t$resetFluidSubstitution(IPatternTerminal terminal, IEnergySource powerSource,
        IMEMonitor<IAEItemStack> itemMonitor, BaseActionSource actionSource, String auther, World world,
        CallbackInfoReturnable<Boolean> cir) {
        FluidSubstitutionHelper.takePendingEncoding();
    }

    @Redirect(
        method = "encode",
        at = @At(value = "INVOKE", target = "Lappeng/api/parts/IPatternTerminal;isSubstitution()Z"),
        remap = false)
    private static boolean ae2t$captureFluidSubstitution(IPatternTerminal terminal) {
        if (terminal.isCraftingRecipe()) {
            FluidSubstitutionHelper.beginEncoding(FluidSubstitutionHelper.isFluidSubstitutionEnabled(terminal));
        } else {
            FluidSubstitutionHelper.takePendingEncoding();
        }
        return terminal.isSubstitution();
    }

    @Redirect(
        method = "encode",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/nbt/NBTTagCompound;setBoolean(Ljava/lang/String;Z)V",
            ordinal = 1))
    private static void ae2t$writeFluidSubstitution(NBTTagCompound tag, String key, boolean value) {
        tag.setBoolean(key, value);
        final Boolean enabled = FluidSubstitutionHelper.takePendingEncoding();
        if (enabled != null) {
            tag.setBoolean(FluidSubstitutionHelper.NBT_KEY, enabled);
        }
    }

    @Redirect(
        method = "encode",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/helpers/PatternEncodingHelper;getInputs(Lappeng/api/parts/IPatternTerminal;)[Lappeng/api/storage/data/IAEStack;"),
        remap = false)
    private static IAEStack<?>[] ae2t$normalizeFluidInputsForEncoding(IPatternTerminal terminal) {
        final IAEStackInventory inputs = terminal.getAEInventoryByName(StorageName.CRAFTING_INPUT);
        if (inputs == null) return null;
        final IAEStack<?>[] input = new IAEStack<?>[inputs.getSizeInventory()];
        boolean hasValue = false;
        final boolean normalizeFluids = terminal.isCraftingRecipe()
            && FluidSubstitutionHelper.isFluidSubstitutionEnabled(terminal);
        for (int i = 0; i < inputs.getSizeInventory(); i++) {
            IAEStack<?> stack = inputs.getAEStackInSlot(i);
            if (normalizeFluids && stack instanceof IAEFluidStack fluid) {
                final ItemStack container = FluidSubstitutionHelper
                    .resolveFluidContainerFromPattern(terminal, i, fluid);
                if (container != null) stack = AEItemStack.create(container);
            }
            input[i] = stack;
            if (stack != null) hasValue = true;
        }
        return hasValue ? input : null;
    }

    @Redirect(
        method = "getOutputs",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/helpers/PatternEncodingHelper;getCraftingOutput(Lappeng/api/parts/IPatternTerminal;Lnet/minecraft/world/World;)Lnet/minecraft/item/ItemStack;"),
        remap = false)
    private static ItemStack ae2t$getCraftingOutputWithFluidSubstitutes(IPatternTerminal terminal, World world) {
        if (!terminal.isCraftingRecipe() || !Platform.isServer()) return null;
        final InventoryCrafting ic = new InventoryCrafting(new ContainerNull(), 3, 3);
        final IAEStackInventory inputs = terminal.getAEInventoryByName(StorageName.CRAFTING_INPUT);
        if (inputs == null) return null;
        final boolean normalizeFluids = FluidSubstitutionHelper.isFluidSubstitutionEnabled(terminal);
        for (int x = 0; x < ic.getSizeInventory() && x < inputs.getSizeInventory(); x++) {
            final IAEStack<?> stack = inputs.getAEStackInSlot(x);
            if (stack instanceof IAEItemStack item) {
                ic.setInventorySlotContents(x, item.getItemStack());
            } else if (normalizeFluids && stack instanceof IAEFluidStack fluid) {
                final ItemStack container = FluidSubstitutionHelper
                    .resolveFluidContainerFromPattern(terminal, x, fluid);
                if (container != null) ic.setInventorySlotContents(x, container);
            }
        }
        return Platform.findMatchingRecipeOutput(ic, world);
    }

}
