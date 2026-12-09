package com.asdflj.ae2thing.common.item;

import java.util.EnumSet;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

import com.asdflj.ae2thing.client.gui.GuiWirelessConnectorTerminal;
import com.asdflj.ae2thing.client.me.WirelessConnectorRepo;
import com.asdflj.ae2thing.integration.ae2stuff.Ae2StuffIntegration;
import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;
import com.asdflj.ae2thing.inventory.item.IItemInventory;
import com.asdflj.ae2thing.util.BlockPos;
import com.asdflj.ae2thing.util.InvUtil;
import com.asdflj.ae2thing.util.Util;

import appeng.api.AEApi;
import appeng.api.features.ILocatable;
import appeng.api.features.IWirelessTermHandler;
import appeng.api.features.IWirelessTermRegistry;
import appeng.core.features.AEFeature;
import appeng.core.localization.PlayerMessages;
import appeng.items.tools.powered.ToolWirelessTerminal;
import appeng.util.Platform;
import baubles.api.BaubleType;
import baubles.api.expanded.BaubleExpandedSlots;
import cpw.mods.fml.common.Optional;

public abstract class ItemBaseWirelessTerminal extends ToolWirelessTerminal implements IItemInventory {

    private static final String[] NO_BAUBLE_TYPES = new String[0];

    public ItemBaseWirelessTerminal() {
        super();
        this.setFeature(EnumSet.of(AEFeature.WirelessAccessTerminal, AEFeature.PoweredTools));
    }

    public ItemStack stack() {
        return new ItemStack(this, 1);
    }

    protected boolean canBePlacedInBaubles(final ItemStack is) {
        return false;
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public BaubleType getBaubleType(ItemStack stack) {
        return canBePlacedInBaubles(stack) ? BaubleType.UNIVERSAL : null;
    }

    @Override
    public String[] getBaubleTypes(final ItemStack is) {
        return this.canBePlacedInBaubles(is) ? new String[] { BaubleExpandedSlots.universalType } : NO_BAUBLE_TYPES;
    }

    @Override
    public boolean canHandle(final ItemStack is) {
        return is != null && is.getItem() instanceof ItemBaseWirelessTerminal;
    }

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        return this.canBePlacedInBaubles(itemstack);
    }

    @Override
    public ItemStack onItemRightClick(final ItemStack item, final World w, final EntityPlayer player) {
        if (ForgeEventFactory.onItemUseStart(player, item, 1) > 0) {
            if (Platform.isClient()) return item;
            IWirelessTermRegistry term = AEApi.instance()
                .registries()
                .wireless();
            if (!term.isWirelessTerminal(item)) {
                player.addChatMessage(PlayerMessages.DeviceNotWirelessTerminal.toChat());
                return item;
            }
            final IWirelessTermHandler handler = term.getWirelessTerminalHandler(item);
            final String unparsedKey = handler.getEncryptionKey(item);
            if (unparsedKey.isEmpty()) {
                player.addChatMessage(PlayerMessages.DeviceNotLinked.toChat());
                return item;
            }
            final long parsedKey = Long.parseLong(unparsedKey);
            final ILocatable securityStation = AEApi.instance()
                .registries()
                .locatable()
                .getLocatableBy(parsedKey);
            if (securityStation == null) {
                player.addChatMessage(PlayerMessages.StationCanNotBeLocated.toChat());
                return item;
            }
            if (handler.hasPower(player, 0.5, item)) {
                InventoryHandler.openGui(
                    player,
                    w,
                    new BlockPos(player.inventory.currentItem, 0, 0),
                    ForgeDirection.UNKNOWN,
                    this.guiGuiType(item));
            } else {
                player.addChatMessage(PlayerMessages.DeviceNotPowered.toChat());
            }
        }

        return item;
    }

    @Override
    public boolean onItemUseFirst(ItemStack itemstack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (Platform.isClient()) {
            TileEntity te = world.getTileEntity(x, y, z);
            if (Ae2StuffIntegration.wirelessConnectorBackend()
                .isWirelessTile(te)) {
                GuiWirelessConnectorTerminal.memoryText = String
                    .format("%s%s,%s,%s", WirelessConnectorRepo.SearchMode.POS.getPrefix(), x, y, z);
            }
        }
        return super.onItemUseFirst(itemstack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }

    @Override
    public boolean hasInfinityPower(ItemStack is) {
        return Util.hasEnergyCard(is);
    }

    @Override
    public boolean hasInfinityRange(ItemStack is) {
        return Util.hasInfinityBoosterCard(is);
    }

    @Override
    public void openGui(ItemStack is, World w, EntityPlayer player, Object mode) {
        if (Platform.isClient() || is == null || player == null) return;

        final ItemStack current = player.inventory.getCurrentItem();
        final int slot = current != null && Platform.isSameItemPrecise(current, is) ? player.inventory.currentItem
            : InvUtil.findEquippableTerminal(player, is, item -> item instanceof ItemBaseWirelessTerminal);
        if (slot == PlayerInvType.NO_SLOT) return;

        InventoryHandler.openItemGui(player, w, slot, ForgeDirection.UNKNOWN, this.guiGuiType(is));
    }

    protected abstract GuiType guiGuiType(ItemStack item);
}
