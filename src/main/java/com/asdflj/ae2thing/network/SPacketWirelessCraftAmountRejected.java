package com.asdflj.ae2thing.network;

import com.asdflj.ae2thing.nei.WirelessQuickOrder;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class SPacketWirelessCraftAmountRejected implements IMessage {

    private int requestId;

    @SuppressWarnings("unused")
    public SPacketWirelessCraftAmountRejected() {}

    public SPacketWirelessCraftAmountRejected(int requestId) {
        this.requestId = requestId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.requestId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.requestId);
    }

    public static class Handler implements IMessageHandler<SPacketWirelessCraftAmountRejected, IMessage> {

        @Override
        public IMessage onMessage(SPacketWirelessCraftAmountRejected message, MessageContext ctx) {
            if (!ctx.side.isClient()) {
                return null;
            }

            final int requestId = message.requestId;
            WirelessQuickOrder.onServerRejected(requestId);
            return null;
        }
    }
}
