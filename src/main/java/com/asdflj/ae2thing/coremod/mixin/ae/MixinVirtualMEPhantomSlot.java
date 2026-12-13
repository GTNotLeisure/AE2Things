package com.asdflj.ae2thing.coremod.mixin.ae;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.client.ModernContainerInteraction;
import com.asdflj.ae2thing.client.gui.container.slot.IPhantomSlotAcceptance;
import com.asdflj.ae2thing.common.AE2ThingConfig;
import com.asdflj.ae2thing.util.Util;

import appeng.api.storage.data.IAEStackType;
import appeng.client.gui.slots.VirtualMEPhantomSlot;

@SuppressWarnings("UnusedMixin")
@Mixin(value = VirtualMEPhantomSlot.class, remap = false)
public abstract class MixinVirtualMEPhantomSlot implements IPhantomSlotAcceptance {

    @Final
    @Shadow(remap = false)
    private VirtualMEPhantomSlot.TypeAcceptPredicate acceptType;

    @Override
    public boolean ae2t$accepts(IAEStackType<?> type, int mouseButton) {
        return this.acceptType.test((VirtualMEPhantomSlot) (Object) this, type, mouseButton);
    }

    @Inject(method = "addTooltip", at = @At("HEAD"), cancellable = true)
    private void ae2t$modernInteractionTooltip(List<String> lines, CallbackInfo ci) {
        if (!AE2ThingConfig.modernInteraction) {
            return;
        }

        final ItemStack hand = ModernContainerInteraction.tooltipHand();
        if (hand == null || !Util.isContainerItem(hand)) {
            return;
        }

        final List<String> interaction = new ArrayList<>();
        final var self = (VirtualMEPhantomSlot) (Object) this;
        ModernContainerInteraction.addContainerTooltip(interaction, self, self.getAEStack(), hand);

        lines.clear();
        lines.addAll(interaction);
        ci.cancel();
    }
}
