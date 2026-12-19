package com.asdflj.ae2thing.coremod.mixin.nee;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.integration.neenergistics.IByproductFilterPacket;
import com.asdflj.ae2thing.nei.ButtonConstants;
import com.asdflj.ae2thing.nei.NEI_TH_Config;
import com.github.vfyjxf.nee.network.packet.PacketNEIPatternRecipe;

@SuppressWarnings("UnusedMixin")
@Mixin(PacketNEIPatternRecipe.class)
public abstract class MixinPacketNEIPatternRecipeClient {

    @Inject(
        method = "<init>(Lnet/minecraft/nbt/NBTTagCompound;Lnet/minecraft/nbt/NBTTagCompound;)V",
        at = @At("RETURN"),
        remap = false)
    private void ae2t$setByproductFilter(NBTTagCompound input, NBTTagCompound output, CallbackInfo ci) {
        if (output != null) {
            ((IByproductFilterPacket) this).ae2t$setByproductFilter(
                NEI_TH_Config.getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_FILTER_BYPRODUCTS));
        }
    }
}
