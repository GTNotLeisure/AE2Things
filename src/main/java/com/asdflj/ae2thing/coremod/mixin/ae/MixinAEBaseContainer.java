package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.inventory.gui.WirelessItemGuiFactory.EquippedTerminal;

import appeng.container.AEBaseContainer;

@SuppressWarnings("UnusedMixin")
@Mixin(value = AEBaseContainer.class, remap = false)
public abstract class MixinAEBaseContainer {

    @Inject(method = "checkItem", at = @At("HEAD"), cancellable = true)
    private void ae2t$checkEquippedWirelessTerminal(Object target, CallbackInfo ci) {
        if (!(target instanceof EquippedTerminal terminal)) return;

        final AEBaseContainer container = (AEBaseContainer) (Object) this;
        final EntityPlayer player = container.getInventoryPlayer().player;
        if (!player.worldObj.isRemote && !terminal.isStillEquipped(player)) container.setValidContainer(false);
        ci.cancel();
    }
}
