package com.asdflj.ae2thing.client.gui.container;

import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.client.localization.GuiTexts;
import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.network.SPacketOpenPlayerInventory;
import com.asdflj.ae2thing.util.BlockPos;
import com.asdflj.ae2thing.util.Util;

import appeng.api.AEApi;
import appeng.container.PrimaryGui;

public final class AE2ThingPrimaryGui extends PrimaryGui {

    private final Consumer<EntityPlayer> opener;

    private AE2ThingPrimaryGui(GuiType guiType, ItemStack icon, ForgeDirection side, Consumer<EntityPlayer> opener) {
        final ItemStack copy;
        if (icon == null) {
            copy = null;
        } else {
            copy = icon.copy();
            copy.stackSize = 1;
        }
        super(guiType, copy, null, side);
        this.opener = opener;
    }

    public static PrimaryGui create(GuiType guiType, ItemStack icon, BlockPos pos, ForgeDirection side) {
        return new AE2ThingPrimaryGui(
            guiType,
            icon,
            side,
            player -> InventoryHandler.openGui(player, player.worldObj, pos, side, guiType));
    }

    public static PrimaryGui item(GuiType guiType, ItemStack icon, int itemSlot, ForgeDirection side) {
        return new AE2ThingPrimaryGui(
            guiType,
            icon,
            side,
            player -> InventoryHandler.openItemGui(player, player.worldObj, itemSlot, side, guiType));
    }

    public static PrimaryGui wireless(ItemStack icon) {
        return new AE2ThingPrimaryGui(
            null,
            icon,
            ForgeDirection.UNKNOWN,
            player -> AEApi.instance()
                .registries()
                .wireless()
                .openWirelessTerminalGui(icon, player.worldObj, player));
    }

    public static PrimaryGui custom(ItemStack icon, Consumer<EntityPlayer> opener) {
        return new AE2ThingPrimaryGui(null, icon, ForgeDirection.UNKNOWN, opener);
    }

    public static PrimaryGui close() {
        return custom(null, EntityPlayer::closeScreen);
    }

    public static PrimaryGui inventory(EntityPlayerMP mp) {
        return custom(
            Util.head(mp.getGameProfile(), GuiTexts.player_backpack.getLocal(mp.getCommandSenderName())),
            _ -> {
                if (mp.openContainer != mp.inventoryContainer) mp.closeContainer();
                mp.openContainer = mp.inventoryContainer;
                AE2Thing.proxy.netHandler.sendTo(new SPacketOpenPlayerInventory(), mp);
            });
    }

    @Override
    public void open(EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        this.opener.accept(player);
    }
}
