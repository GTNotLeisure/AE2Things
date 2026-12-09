package com.asdflj.ae2thing.client.gui.container;

import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.util.BlockPos;

import appeng.api.AEApi;
import appeng.container.PrimaryGui;

public final class AE2ThingPrimaryGui extends PrimaryGui {

    private final Consumer<EntityPlayer> opener;

    private AE2ThingPrimaryGui(GuiType guiType, ItemStack icon, ForgeDirection side, Consumer<EntityPlayer> opener) {
        super(guiType, icon, null, side);
        this.opener = opener;
    }

    public static PrimaryGui create(GuiType guiType, ItemStack icon, BlockPos pos, ForgeDirection side) {
        return new AE2ThingPrimaryGui(
            guiType,
            icon,
            side,
            player -> InventoryHandler.openGui(player, player.worldObj, pos, side, guiType));
    }

    public static PrimaryGui createItem(GuiType guiType, ItemStack icon, int itemSlot, ForgeDirection side) {
        return new AE2ThingPrimaryGui(
            guiType,
            icon,
            side,
            player -> InventoryHandler.openItemGui(player, player.worldObj, itemSlot, side, guiType));
    }

    public static PrimaryGui createWireless(ItemStack icon) {
        return new AE2ThingPrimaryGui(
            null,
            icon,
            ForgeDirection.UNKNOWN,
            player -> AEApi.instance()
                .registries()
                .wireless()
                .openWirelessTerminalGui(icon, player.worldObj, player));
    }

    @Override
    public void open(EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        this.opener.accept(player);
    }
}
