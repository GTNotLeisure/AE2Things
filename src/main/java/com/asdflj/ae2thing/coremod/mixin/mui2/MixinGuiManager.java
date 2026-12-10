package com.asdflj.ae2thing.coremod.mixin.mui2;

import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.integration.mui2.Mui2Compat;
import com.cleanroommc.modularui.api.UIFactory;
import com.cleanroommc.modularui.factory.GuiData;
import com.cleanroommc.modularui.factory.GuiManager;

@SuppressWarnings("UnusedMixin")
@Mixin(value = GuiManager.class, remap = false)
public class MixinGuiManager {

    @Inject(method = "open", at = @At("RETURN"), remap = false)
    private static void ae2thing$remember(UIFactory<?> factory, GuiData guiData, EntityPlayerMP player,
        CallbackInfo ci) {
        Mui2Compat.capture(player, factory, guiData);
    }
}
