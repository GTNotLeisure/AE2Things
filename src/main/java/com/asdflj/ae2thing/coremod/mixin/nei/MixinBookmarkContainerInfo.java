package com.asdflj.ae2thing.coremod.mixin.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.nei.WirelessBookmarkContainerHandler;
import com.asdflj.ae2thing.util.InvUtil;

import codechicken.nei.BookmarkContainerInfo;
import codechicken.nei.api.IBookmarkContainerHandler;

@Mixin(BookmarkContainerInfo.class)
public class MixinBookmarkContainerInfo {

    @Inject(method = "getBookmarkContainerHandler", at = @At("RETURN"), cancellable = true, remap = false)
    private static void ae2thing$wirelessFallback(GuiContainer gui,
        CallbackInfoReturnable<IBookmarkContainerHandler> cir) {
        if (cir.getReturnValue() != null || gui == null) return;

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || InvUtil.findWirelessTerminal(player) == null) return;

        cir.setReturnValue(WirelessBookmarkContainerHandler.INSTANCE);
    }
}
