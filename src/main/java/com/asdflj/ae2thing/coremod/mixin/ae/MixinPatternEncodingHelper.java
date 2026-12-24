package com.asdflj.ae2thing.coremod.mixin.ae;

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
import appeng.api.storage.data.IAEItemStack;
import appeng.helpers.PatternEncodingHelper;

@SuppressWarnings("UnusedMixin")
@Mixin(PatternEncodingHelper.class)
public abstract class MixinPatternEncodingHelper {

    @Inject(method = "encode", at = @At("HEAD"), remap = false)
    private static void ae2t$resetFluidSubstitution(IPatternTerminal terminal, IEnergySource powerSource,
        IMEMonitor<IAEItemStack> itemMonitor, BaseActionSource actionSource, String author, World world,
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
            ordinal = 1),
        remap = false)
    private static void ae2t$writeFluidSubstitution(NBTTagCompound tag, String key, boolean value) {
        tag.setBoolean(key, value);
        final Boolean enabled = FluidSubstitutionHelper.takePendingEncoding();
        if (enabled != null) {
            tag.setBoolean(FluidSubstitutionHelper.NBT_KEY, enabled);
            tag.setBoolean(FluidSubstitutionHelper.LEGACY_NBT_KEY, enabled);
        }
    }
}
