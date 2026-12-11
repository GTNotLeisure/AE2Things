package com.asdflj.ae2thing.network;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiRestore;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;
import com.asdflj.ae2thing.util.InvUtil;

import appeng.api.AEApi;
import appeng.api.features.IWirelessTermHandler;
import appeng.api.storage.data.IAEStack;
import appeng.container.PrimaryGui;
import appeng.container.implementations.ContainerCraftAmount;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;

public class CPacketWirelessCraftAmount implements IMessage {

    private int slot;
    private IAEStack<?> stack;

    @SuppressWarnings("unused")
    public CPacketWirelessCraftAmount() {}

    public CPacketWirelessCraftAmount(int slot, IAEStack<?> stack) {
        this.slot = slot;
        this.stack = stack == null ? null : stack.copy();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.slot);
        buf.writeBoolean(this.stack != null);
        if (this.stack == null) return;
        try {
            IAEStack.writeToPacketGeneric(buf, this.stack);
        } catch (IOException e) {
            throw new EncoderException("Failed to encode wireless craft amount request", e);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.slot = buf.readInt();
        if (!buf.readBoolean()) {
            this.stack = null;
            return;
        }
        try {
            this.stack = IAEStack.fromPacketGeneric(buf);
        } catch (IOException | RuntimeException e) {
            throw new DecoderException("Failed to decode wireless craft amount request", e);
        }
    }

    public static class Handler implements IMessageHandler<CPacketWirelessCraftAmount, IMessage> {

        @Nullable
        @Override
        public IMessage onMessage(CPacketWirelessCraftAmount message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null || !player.isEntityAlive()) return null;
            if (message.stack == null || message.stack.getStackSize() <= 0) return null;

            // Baubles and YOG inventories are not always available to the client that submitted the request.
            int slot = message.slot;
            if (slot == PlayerInvType.NO_SLOT) {
                final var found = InvUtil.findWirelessTerminal(player);
                if (found == null) return null;
                slot = found.leftInt();
            }

            final ItemStack terminal = InvUtil.readSlotRef(player, slot);
            if (terminal == null || terminal.getItem() == null) return null;

            final IWirelessTermHandler handler = AEApi.instance()
                .registries()
                .wireless()
                .getWirelessTerminalHandler(terminal);
            if (handler == null) return null;

            final PrimaryGui previousGui = GuiRestore.capture(player);

            InventoryHandler.openItemGui(
                player,
                player.worldObj,
                slot,
                ForgeDirection.UNKNOWN,
                GuiType.CRAFTING_AMOUNT_ITEM);

            if (player.openContainer instanceof final ContainerCraftAmount container) {
                container.setItemToCraft(message.stack);
                container.setInitialCraftAmount(message.stack.getStackSize());
                if (previousGui != null) container.setPrimaryGui(previousGui);
                container.detectAndSendChanges();
            } else if (previousGui != null) {
                previousGui.open(player);
            }

            return null;
        }
    }
}
