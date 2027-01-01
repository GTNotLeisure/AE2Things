package com.asdflj.ae2thing.loader;

import static com.asdflj.ae2thing.common.item.ItemCreativeCell.cobblestone;
import static com.asdflj.ae2thing.common.item.ItemCreativeFluidCell.lava_bucket;
import static com.asdflj.ae2thing.common.item.ItemCreativeFluidCell.water_bucket;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.asdflj.ae2thing.common.block.BaseDollBlockContainer;
import com.asdflj.ae2thing.common.block.BlockEssentiaDiscretizer;
import com.asdflj.ae2thing.common.block.BlockExIOPort;
import com.asdflj.ae2thing.common.block.BlockFluidPacketEncoder;
import com.asdflj.ae2thing.common.block.BlockGlobalFluidPacketDecoder;
import com.asdflj.ae2thing.common.block.BlockInfusionInterface;
import com.asdflj.ae2thing.common.block.BlockWirelessDistributor;
import com.asdflj.ae2thing.common.item.ItemBackpackTerminal;
import com.asdflj.ae2thing.common.item.ItemCraftingDebugCard;
import com.asdflj.ae2thing.common.item.ItemCreativeCell;
import com.asdflj.ae2thing.common.item.ItemCreativeFluidCell;
import com.asdflj.ae2thing.common.item.ItemInfinityStorageCell;
import com.asdflj.ae2thing.common.item.ItemInfinityStorageFluidCell;
import com.asdflj.ae2thing.common.item.ItemInfinityStorageUniversalCell;
import com.asdflj.ae2thing.common.item.ItemPartInfusionPatternTerminal;
import com.asdflj.ae2thing.common.item.ItemPartThaumatoriumInterface;
import com.asdflj.ae2thing.common.item.ItemPartWirelessConnectorTerminal;
import com.asdflj.ae2thing.common.item.ItemPatternModifier;
import com.asdflj.ae2thing.common.item.ItemPhial;
import com.asdflj.ae2thing.common.item.ItemUniversalExportBus;
import com.asdflj.ae2thing.common.item.ItemUniversalImportBus;
import com.asdflj.ae2thing.common.item.ItemUniversalStorageBus;
import com.asdflj.ae2thing.common.item.ItemWireCutter;
import com.asdflj.ae2thing.common.item.ItemWirelessConnectorTerminal;
import com.asdflj.ae2thing.common.item.ItemWirelessDualInterfaceTerminal;
import com.asdflj.ae2thing.common.item.MaterialItem;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.util.NameConst;

public class ItemAndBlockHolder implements Runnable {

    public static final ItemAndBlockHolder INSTANCE = new ItemAndBlockHolder();

    public static ItemBackpackTerminal BACKPACK_MANAGER = new ItemBackpackTerminal().register();
    public static ItemPartInfusionPatternTerminal INFUSION_PATTERN_TERMINAL;
    public static ItemPartThaumatoriumInterface THAUMATRIUM_INTERFACE;
    public static ItemCraftingDebugCard CRAFTING_DEBUG_CARD = new ItemCraftingDebugCard().register();
    // public static ItemToggleableViewCell TOGGLE_VIEW_CELL = new ItemToggleableViewCell().register();
    public static ItemWireCutter WIRE_CUTTER;
    public static BlockInfusionInterface INFUSION_INTERFACE;
    public static ItemPhial PHIAL;
    public static ItemUniversalImportBus UNIVERSAL_IMPORT_BUS;
    public static ItemUniversalExportBus UNIVERSAL_EXPORT_BUS;
    public static ItemUniversalStorageBus UNIVERSAL_STORAGE_BUS;
    public static BlockEssentiaDiscretizer ESSENTIA_DISCRETIZER;
    public static BlockFluidPacketEncoder FLUID_PACKET_ENCODER = new BlockFluidPacketEncoder().register();
    public static BlockGlobalFluidPacketDecoder GLOBAL_FLUID_PACKET_DECODER = new BlockGlobalFluidPacketDecoder()
        .register();
    public static BlockWirelessDistributor WIRELESS_DISTRIBUTOR;
    public static ItemInfinityStorageCell ITEM_INFINITY_CELL = new ItemInfinityStorageCell().register();
    public static ItemInfinityStorageFluidCell ITEM_INFINITY_FLUID_CELL = new ItemInfinityStorageFluidCell().register();
    public static MaterialItem ITEM_INFINITY_ESSENTIA_CELL;
    public static ItemInfinityStorageUniversalCell ITEM_INFINITY_UNIVERSAL_CELL = new ItemInfinityStorageUniversalCell()
        .register();
    public static ItemPartWirelessConnectorTerminal WIRELESS_CONNECTOR_TERMINAL = new ItemPartWirelessConnectorTerminal()
        .register();
    public static ItemWirelessConnectorTerminal ITEM_WIRELESS_CONNECTOR_TERMINAL = new ItemWirelessConnectorTerminal()
        .register();
    public static ItemWirelessDualInterfaceTerminal ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL;
    public static ItemPatternModifier ITEM_PATTERN_MODIFIER = new ItemPatternModifier().register();
    public static ItemCreativeFluidCell ITEM_CREATIVE_WATER_CELL = new ItemCreativeFluidCell(
        NameConst.ITEM_CREATIVE_FLUID_CELL_WATER,
        water_bucket).register();
    public static ItemCreativeFluidCell ITEM_CREATIVE_LAVA_CELL = new ItemCreativeFluidCell(
        NameConst.ITEM_CREATIVE_FLUID_CELL_LAVA,
        lava_bucket).register();
    public static ItemCreativeCell ITEM_CREATIVE_COBBLESTONE_CELL = new ItemCreativeCell(
        NameConst.ITEM_CREATIVE_CELL_COBBLESTONE,
        cobblestone,
        String.format("%s_%s", NameConst.ITEM_CREATIVE_CELL, "cobblestone")).register();
    public static BlockExIOPort EX_IO_PORT = new BlockExIOPort().register();

    public static BaseDollBlockContainer BLOCK_FISHBIG = new BaseDollBlockContainer(NameConst.BLOCK_FISHBIG).register();

    public static BaseDollBlockContainer BLOCK_MDDyue = new BaseDollBlockContainer(NameConst.BLOCK_MDDyue).register();

    @Nullable
    public static ItemStack wirelessDualInterfaceTerminalStack() {
        return ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL == null ? null : ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL.stack();
    }

    @Override
    public void run() {
        if (Mods.THAUMIC_ENERGISTICS.isModLoaded()) {
            INFUSION_PATTERN_TERMINAL = new ItemPartInfusionPatternTerminal().register();
            THAUMATRIUM_INTERFACE = new ItemPartThaumatoriumInterface().register();
            INFUSION_INTERFACE = new BlockInfusionInterface().register();
            PHIAL = new ItemPhial().register();
            ESSENTIA_DISCRETIZER = new BlockEssentiaDiscretizer().register();
            ITEM_INFINITY_ESSENTIA_CELL = new MaterialItem("infinity_essentia_cell", 1).register();
        }
        if (Mods.isLegacyGt5Loaded() || Mods.isGt5UnofficialLoaded()) {
            WIRELESS_DISTRIBUTOR = new BlockWirelessDistributor().register();
            WIRE_CUTTER = new ItemWireCutter().register();
        }
        if (!Mods.SNL.isModLoaded()) {
            UNIVERSAL_IMPORT_BUS = new ItemUniversalImportBus().register();
            UNIVERSAL_EXPORT_BUS = new ItemUniversalExportBus().register();
            UNIVERSAL_STORAGE_BUS = new ItemUniversalStorageBus().register();
        }
        if (!Mods.GT_NEVER_RESET.isModLoaded()) {
            ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL = new ItemWirelessDualInterfaceTerminal().register();
        }
    }
}
