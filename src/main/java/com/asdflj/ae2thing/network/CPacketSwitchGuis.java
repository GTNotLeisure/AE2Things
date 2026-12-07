package com.asdflj.ae2thing.network;

import java.util.Objects;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.common.item.ItemBackpackTerminal;
import com.asdflj.ae2thing.common.item.ItemWirelessDualInterfaceTerminal;
import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;
import com.asdflj.ae2thing.inventory.item.WirelessTerminal;
import com.asdflj.ae2thing.util.BlockPos;
import com.asdflj.ae2thing.util.InvUtil;

import appeng.client.gui.AEBaseGui;
import appeng.container.AEBaseContainer;
import appeng.container.ContainerOpenContext;
import appeng.container.PrimaryGui;
import appeng.container.interfaces.IContainerSubGui;
import appeng.container.interfaces.IInventorySlotAware;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class CPacketSwitchGuis implements IMessage {

    private GuiType guiType;
    private ItemStack is;

    @SuppressWarnings("unused")
    public CPacketSwitchGuis() {}

    public CPacketSwitchGuis(GuiType guiType) {
        this(guiType, null);
    }

    public CPacketSwitchGuis(GuiType guiType, ItemStack is) {
        this.guiType = guiType;
        this.is = is;
        AEBaseGui.setSwitchingGuis(true);
    }

    @Override
    public void fromBytes(ByteBuf byteBuf) {
        guiType = GuiType.getByOrdinal(byteBuf.readByte());
        if (byteBuf.readBoolean()) {
            try {
                is = ByteBufUtils.readItemStack(byteBuf);
            } catch (Exception e) {
                is = null;
            }
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(guiType != null ? guiType.ordinal() : 0);
        buf.writeBoolean(is != null);
        if (is != null) {
            ByteBufUtils.writeItemStack(buf, is);
        }
    }

    public static class Handler implements IMessageHandler<CPacketSwitchGuis, IMessage> {

        @Nullable
        @Override
        public IMessage onMessage(CPacketSwitchGuis message, MessageContext ctx) {
            if (message.guiType == null) {
                return null;
            }
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            Container cont = player.openContainer;
            World w = player.worldObj;
            if (message.guiType == GuiType.BACKPACK_TERMINAL) {
                final int found = InvUtil
                    .findEquippableTerminal(player, message.is, item -> item instanceof ItemBackpackTerminal);
                if (found != PlayerInvType.NO_SLOT) {
                    InventoryHandler.openItemGui(player, w, found, message.guiType);
                }
                return null;
            } else if (message.guiType == GuiType.WIRELESS_DUAL_INTERFACE_TERMINAL) {
                final int found = InvUtil.findEquippableTerminal(
                    player,
                    message.is,
                    item -> item instanceof ItemWirelessDualInterfaceTerminal);
                if (found != PlayerInvType.NO_SLOT) {
                    InventoryHandler.openItemGui(player, w, found, message.guiType);
                }
                return null;
            } else if (message.guiType == GuiType.TERMINAL_MENU) {
                InventoryHandler.openGui(player, w, new BlockPos(0, 0, 0), ForgeDirection.UNKNOWN, message.guiType);
                return null;
            } else if (message.guiType == GuiType.PATTERN_MODIFIER) {
                int found = InvUtil.findPatternModifier(player);
                if (found != PlayerInvType.NO_SLOT) {
                    InventoryHandler.openItemGui(player, w, found, message.guiType);
                }
                return null;
            }
            if (cont instanceof AEBaseContainer c) {
                ContainerOpenContext context = c.getOpenContext();
                if (context == null) {
                    return null;
                }
                TileEntity te = context.getTile();
                if (te != null) {
                    InventoryHandler.openGui(
                        player,
                        player.worldObj,
                        new BlockPos(te),
                        Objects.requireNonNull(context.getSide()),
                        message.guiType);
                } else if (c.getTarget() instanceof IInventorySlotAware target) {
                    final int x = target instanceof WirelessTerminal wt ? wt.getX() : target.getInventorySlot();
                    InventoryHandler
                        .openItemGui(player, player.getEntityWorld(), x, context.getSide(), message.guiType);
                }
                if (player.openContainer != c && player.openContainer instanceof AEBaseContainer next
                    && next instanceof IContainerSubGui subGui
                    && next.getPrimaryGui() == null) {
                    final PrimaryGui primary = c instanceof IContainerSubGui ? c.getPrimaryGui() : c.createPrimaryGui();
                    if (primary != null) subGui.setPrimaryGui(primary);
                }
            }
            return null;
        }

    }

}
