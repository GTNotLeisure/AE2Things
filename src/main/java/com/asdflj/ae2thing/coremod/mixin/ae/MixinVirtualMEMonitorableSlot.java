package com.asdflj.ae2thing.coremod.mixin.ae;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.client.ModernContainerInteraction;
import com.asdflj.ae2thing.client.localization.ButtonTooltips;
import com.asdflj.ae2thing.client.pin.PinTooltips;
import com.asdflj.ae2thing.common.AE2ThingConfig;

import appeng.client.gui.slots.VirtualMEMonitorableSlot;

@SuppressWarnings("UnusedMixin")
@Mixin(VirtualMEMonitorableSlot.class)
public abstract class MixinVirtualMEMonitorableSlot {

    @Inject(method = "addTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$modernInteractionTooltip(List<String> lines, CallbackInfo ci) {
        if (PinTooltips.add((VirtualMEMonitorableSlot) (Object) this, lines)) {
            ci.cancel();
            return;
        }
        if (!AE2ThingConfig.modernInteraction) return;

        final EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;

        final List<String> interaction = new java.util.ArrayList<>();
        final ItemStack hand = player.inventory.getItemStack();
        if (!ModernContainerInteraction.addInteractionTooltip(
            interaction,
            hand,
            ButtonTooltips.store_action,
            true)) {
            return;
        }

        lines.clear();
        lines.addAll(interaction);
        ci.cancel();
    }
}
