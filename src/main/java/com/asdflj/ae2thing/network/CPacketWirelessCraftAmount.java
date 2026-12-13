package com.asdflj.ae2thing.network;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.api.WirelessObject;
import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiRestore;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;
import com.asdflj.ae2thing.util.InvUtil;

import appeng.api.AEApi;
import appeng.api.features.IWirelessTermHandler;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingGrid;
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
    private int requestId;

    @SuppressWarnings("unused")
    public CPacketWirelessCraftAmount() {}

    public CPacketWirelessCraftAmount(int slot, IAEStack<?> stack, int requestId) {
        this.slot = slot;
        this.stack = stack == null ? null : stack.copy();
        this.requestId = requestId;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.slot);
        buf.writeInt(this.requestId);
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
        this.requestId = buf.readInt();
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

            try {
                if (message.stack == null || message.stack.getStackSize() <= 0)
                    return reject(player, message.requestId);

                // Baubles and YOG inventories are not always available to the client that submitted the request.
                int slot = message.slot;
                if (slot == PlayerInvType.NO_SLOT) {
                    final var found = InvUtil.findWirelessTerminal(player);
                    if (found == null) return reject(player, message.requestId);
                    slot = found.leftInt();
                }

                final ItemStack terminal = InvUtil.readSlotRef(player, slot);
                if (terminal == null || terminal.getItem() == null) return reject(player, message.requestId);

                final IWirelessTermHandler handler = AEApi.instance()
                    .registries()
                    .wireless()
                    .getWirelessTerminalHandler(terminal);
                if (handler == null) return reject(player, message.requestId);

                final WirelessObject wirelessObject = new WirelessObject(terminal, player.worldObj, slot, 0, 0, player);
                final IGrid grid = wirelessObject.getGrid();
                final ICraftingGrid craftingGrid = grid == null ? null : grid.getCache(ICraftingGrid.class);
                if (craftingGrid == null || (craftingGrid.getCraftingFor(message.stack, null, -1, player.worldObj).isEmpty() && !craftingGrid.canEmitFor(message.stack))) {
                    return reject(player, message.requestId);
                }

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
                } else {
                    if (previousGui != null) {
                        previousGui.open(player);
                    }
                    return reject(player, message.requestId);
                }
            } catch (Throwable e) {
                return reject(player, message.requestId);
            }

            return null;
        }

        public IMessage reject(EntityPlayerMP player, int requestId) {
            if (player != null) {
                AE2Thing.proxy.netHandler.sendTo(new SPacketWirelessCraftAmountRejected(requestId), player);
            }
            return null;
        }
    }
}
