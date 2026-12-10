package com.asdflj.ae2thing.network;

import com.asdflj.ae2thing.client.network.ClientPacketOpenPlayerInventory;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class SPacketOpenPlayerInventory implements IMessage {

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<SPacketOpenPlayerInventory, IMessage> {

        @Override
        public IMessage onMessage(SPacketOpenPlayerInventory message, MessageContext ctx) {
            if (ctx.side.isClient()) {
                ClientPacketOpenPlayerInventory.open();
            }

            return null;
        }
    }
}
