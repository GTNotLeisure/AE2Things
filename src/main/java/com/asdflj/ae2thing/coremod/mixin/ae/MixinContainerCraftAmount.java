package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.inventory.gui.GuiRestoreState;

import appeng.container.ContainerSubGui;
import appeng.container.implementations.ContainerCraftAmount;

@SuppressWarnings("UnusedMixin")
@Mixin(ContainerCraftAmount.class)
public abstract class MixinContainerCraftAmount extends ContainerSubGui {

    public MixinContainerCraftAmount(InventoryPlayer ip, Object anchor) {
        super(ip, anchor);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true, remap = false)
    public void onUpdate(String field, Object oldValue, Object newValue, CallbackInfo ci) {
        if (field.equals("initialCraftAmount")) {
            ci.cancel();
        }
    }

    @Override
    public void onContainerClosed(EntityPlayer p_75134_1_) {
        super.onContainerClosed(p_75134_1_);
        if (p_75134_1_ instanceof EntityPlayerMP mp && !GuiRestoreState.isConfirming(mp)) {
            GuiRestoreState.abort(mp);
        }
    }
}
