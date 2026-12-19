package com.asdflj.ae2thing.coremod.mixin.nee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.integration.neenergistics.IByproductFilterPacket;
import com.github.vfyjxf.nee.network.packet.PacketNEIPatternRecipe;

import io.netty.buffer.ByteBuf;

@SuppressWarnings("UnusedMixin")
@Mixin(PacketNEIPatternRecipe.class)
public abstract class MixinPacketNEIPatternRecipe implements IByproductFilterPacket {

    @Unique
    private boolean ae2t$filterByproducts;

    @Override
    public boolean ae2t$getByproductFilter() {
        return this.ae2t$filterByproducts;
    }

    @Override
    public void ae2t$setByproductFilter(boolean filter) {
        this.ae2t$filterByproducts = filter;
    }

    @Inject(method = "toBytes", at = @At("RETURN"), remap = false)
    private void ae2t$writeByproductFilter(ByteBuf buf, CallbackInfo ci) {
        buf.writeBoolean(this.ae2t$filterByproducts);
    }

    @Inject(method = "fromBytes", at = @At("RETURN"), remap = false)
    private void ae2t$readByproductFilter(ByteBuf buf, CallbackInfo ci) {
        this.ae2t$filterByproducts = buf.isReadable() && buf.readBoolean();
    }
}
