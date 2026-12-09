package com.asdflj.ae2thing.network;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.util.InvUtil;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class CPacketWirelessPull implements IMessage {

    private List<ItemStack> items = new ObjectArrayList<>();

    @SuppressWarnings("unused")
    public CPacketWirelessPull() {}

    public CPacketWirelessPull(List<ItemStack> items) {
        this.items = new ObjectArrayList<>(items);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        final int size = buf.readInt();
        this.items = new ObjectArrayList<>(size);
        for (int i = 0; i < size; i++) {
            this.items.add(ByteBufUtils.readItemStack(buf));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.items.size());
        for (ItemStack stack : this.items) {
            ByteBufUtils.writeItemStack(buf, stack);
        }
    }

    public static class Handler implements IMessageHandler<CPacketWirelessPull, IMessage> {

        @Nullable
        @Override
        public IMessage onMessage(CPacketWirelessPull message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null || !player.isEntityAlive()) return null;
            InvUtil.pullItemsFromME(player, message.items);
            return null;
        }
    }
}
