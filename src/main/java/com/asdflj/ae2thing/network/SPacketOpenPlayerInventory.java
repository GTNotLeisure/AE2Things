package com.asdflj.ae2thing.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class SPacketOpenPlayerInventory implements IMessage {

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    @SideOnly(Side.CLIENT)
    public static class Handler implements IMessageHandler<SPacketOpenPlayerInventory, IMessage> {

        @Override
        public IMessage onMessage(SPacketOpenPlayerInventory message, MessageContext ctx) {
            final Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft.thePlayer == null) return null;

            minecraft.func_152344_a(() -> {
                minecraft.thePlayer.closeScreen();
                minecraft.thePlayer.openContainer = minecraft.thePlayer.inventoryContainer;
                minecraft.displayGuiScreen(new GuiInventory(minecraft.thePlayer));
            });
            return null;
        }
    }
}
