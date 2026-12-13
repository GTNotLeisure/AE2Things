package com.asdflj.ae2thing.coremod.mixin.ae;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.client.ModernContainerInteraction;
import com.asdflj.ae2thing.client.pin.PinTooltips;
import com.asdflj.ae2thing.common.AE2ThingConfig;
import com.asdflj.ae2thing.util.Util;

import appeng.client.gui.slots.VirtualMEMonitorableSlot;

@SuppressWarnings("UnusedMixin")
@Mixin(value = VirtualMEMonitorableSlot.class, remap = false)
public abstract class MixinVirtualMEMonitorableSlot {

    @Inject(method = "addTooltip", at = @At("HEAD"), cancellable = true)
    private void ae2t$modernInteractionTooltip(List<String> lines, CallbackInfo ci) {
        final var self = (VirtualMEMonitorableSlot) (Object) this;
        if (!AE2ThingConfig.modernInteraction) {
            if (PinTooltips.add(self, lines)) {
                ci.cancel();
            }
            return;
        }

        final ItemStack hand = ModernContainerInteraction.tooltipHand();
        if (Util.isContainerItem(hand)) {
            final List<String> interaction = new ArrayList<>();
            ModernContainerInteraction.addContainerTooltip(interaction, self, self.getAEStack(), hand);

            lines.clear();
            lines.addAll(interaction);
            ci.cancel();
            return;
        }

        if (PinTooltips.add(self, lines)) {
            ci.cancel();
        }
    }
}
