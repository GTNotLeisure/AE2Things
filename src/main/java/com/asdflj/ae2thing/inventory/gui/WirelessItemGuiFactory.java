package com.asdflj.ae2thing.inventory.gui;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.inventory.item.IItemInventory;
import com.asdflj.ae2thing.util.InvUtil;
import com.asdflj.ae2thing.util.Util;

import appeng.api.AEApi;
import appeng.api.features.IWirelessTermHandler;
import appeng.container.AEBaseContainer;
import appeng.container.ContainerOpenContext;
import appeng.helpers.WirelessTerminalGuiObject;
import appeng.util.Platform;

public abstract class WirelessItemGuiFactory<T> implements IGuiFactory {

    private final Class<T> invClass;

    protected WirelessItemGuiFactory(Class<T> invClass) {
        this.invClass = invClass;
    }

    @Nullable
    protected T getInventory(Object inv) {
        return this.invClass.isInstance(inv) ? this.invClass.cast(inv) : null;
    }

    @Nullable
    private T resolveInventory(EntityPlayer player, World world, int x, int y, int z) {
        ItemStack item = Platform.isServer() ? InvUtil.readSlotRef(player, x) : Util.getGuiStack(player, x);
        if (item == null || item.getItem() == null) return null;

        if (item.getItem() instanceof IItemInventory itemInventory) {
            return this.getInventory(itemInventory.getInventoryAt(item, world, x, y, z, player));
        }

        IWirelessTermHandler handler = AEApi.instance()
            .registries()
            .wireless()
            .getWirelessTerminalHandler(item);
        if (handler == null) return null;

        if (PlayerInvType.typeOf(x) != PlayerInvType.PLAYER_INV) {
            return this.getInventory(new EquippedTerminal(handler, item, player, world, x, y, z));
        }
        return this.getInventory(
            new WirelessTerminalGuiObject(handler, item, player, world, PlayerInvType.slotOf(x), y, z));
    }

    @Nullable
    @Override
    public Object createServerGui(EntityPlayer player, World world, int x, int y, int z, ForgeDirection face) {
        T inv = this.resolveInventory(player, world, x, y, z);
        if (inv == null) return null;

        Object gui = this.createServerGui(player, inv);
        if (gui instanceof AEBaseContainer container) {
            ContainerOpenContext ctx = new ContainerOpenContext(inv);
            ctx.setWorld(world);
            ctx.setX(x);
            ctx.setY(y);
            ctx.setZ(z);
            ctx.setSide(face);
            container.setOpenContext(ctx);
        }
        return gui;
    }

    @Nullable
    @Override
    public Object createClientGui(EntityPlayer player, World world, int x, int y, int z, ForgeDirection face) {
        T inv = this.resolveInventory(player, world, x, y, z);
        if (inv == null) {
            if (Minecraft.getMinecraft().currentScreen != null) player.closeScreen();
            return null;
        }
        return this.createClientGui(player, inv);
    }

    @Nullable
    protected abstract Object createServerGui(EntityPlayer player, T inv);

    @Nullable
    protected abstract Object createClientGui(EntityPlayer player, T inv);

    public static final class EquippedTerminal extends WirelessTerminalGuiObject {

        private final int slotRef;

        private EquippedTerminal(IWirelessTermHandler handler, ItemStack item, EntityPlayer player, World world,
            int slotRef, int y, int z) {
            // Keep the encoded ref separate from AE2's vanilla inventory index.
            super(handler, item, player, world, PlayerInvType.NO_SLOT, y, z);
            this.slotRef = slotRef;
        }

        public int getSlotRef() {
            return this.slotRef;
        }

        @SuppressWarnings("BooleanMethodIsAlwaysInverted")
        public boolean isStillEquipped(EntityPlayer player) {
            return InvUtil.readSlotRef(player, this.slotRef) == this.getItemStack();
        }
    }
}
