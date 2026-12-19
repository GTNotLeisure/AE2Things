package com.asdflj.ae2thing.coremod.mixin.nee;

import net.minecraft.inventory.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.client.gui.container.IRecipeOutputSelectionContainer;
import com.asdflj.ae2thing.integration.neenergistics.IByproductFilterPacket;
import com.github.vfyjxf.nee.network.packet.PacketNEIPatternRecipe;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

@SuppressWarnings("UnusedMixin")
@Mixin(PacketNEIPatternRecipe.Handler.class)
public abstract class MixinPacketNEIPatternRecipeHandler {

    @Inject(method = "onMessage*", at = @At("RETURN"), remap = false)
    private void ae2t$filterByproducts(PacketNEIPatternRecipe message, MessageContext ctx,
        CallbackInfoReturnable<IMessage> cir) {
        final Container container = ctx.getServerHandler().playerEntity.openContainer;
        if (!(container instanceof IRecipeOutputSelectionContainer selection)) return;
        if (((IByproductFilterPacket) message).ae2t$getByproductFilter()) {
            selection.applyRecipeOutputFilterToCurrentOutputs();
        } else {
            selection.clearRecipeOutputSelection();
        }
    }
}
