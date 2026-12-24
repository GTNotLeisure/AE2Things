package com.asdflj.ae2thing.coremod.mixin.gregtech;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.util.Platform;
import cpw.mods.fml.common.FMLCommonHandler;
import gregtech.common.tileentities.machines.multi.MTELargeMolecularAssembler;

@SuppressWarnings("UnusedMixin")
@Mixin(MTELargeMolecularAssembler.class)
public abstract class MixinMTELargeMolecularAssembler {

    @Shadow(remap = false)
    private boolean aeJobsDirty;

    @Inject(method = "pushPattern", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$pushFluidSubstitutionPattern(ICraftingPatternDetails patternDetails, InventoryCrafting table,
        CallbackInfoReturnable<Boolean> cir) {
        if (!(patternDetails instanceof IFluidSubstitutionPatternDetails fluidDetails)
            || !fluidDetails.ae2t$hasFluidSubstitutionInputs()) {
            return;
        }
        final MTELargeMolecularAssembler machine = (MTELargeMolecularAssembler) (Object) this;
        final InventoryCrafting normalized = FluidSubstitutionHelper.normalizeCraftingInput(patternDetails, table);
        final boolean[] accepted = { false };
        final boolean result = ((MTELargeMolecularAssemblerInvoker) this).ae2t$withAeJobs((_, jobs) -> {
            final World world = Objects.requireNonNull(machine.getBaseMetaTileEntity())
                .getWorld();
            final ItemStack mainOutput = patternDetails.getOutput(normalized, world);
            if (mainOutput == null) return false;
            FMLCommonHandler.instance()
                .firePlayerCraftingEvent(Platform.getPlayer((WorldServer) world), mainOutput, normalized);
            final List<ItemStack> leftover = new ArrayList<>();
            for (int slot = 0; slot < normalized.getSizeInventory(); slot++) {
                if (fluidDetails.ae2t$getOriginalFluidContainer(slot) != null) continue;
                final ItemStack container = Platform.getContainerItem(normalized.getStackInSlot(slot));
                if (container != null) leftover.add(container);
            }
            leftover.add(mainOutput);
            jobs.add(leftover);
            this.aeJobsDirty = true;
            accepted[0] = true;
            return true;
        });
        cir.setReturnValue(result && accepted[0]);
    }
}
