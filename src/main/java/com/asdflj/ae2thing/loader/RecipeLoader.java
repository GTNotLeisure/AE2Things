package com.asdflj.ae2thing.loader;

import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.BACKPACK_MANAGER;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.BLOCK_FISHBIG;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.BLOCK_MDDyue;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.CRAFTING_DEBUG_CARD;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ESSENTIA_DISCRETIZER;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.EX_IO_PORT;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.FLUID_PACKET_ENCODER;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.GLOBAL_FLUID_PACKET_DECODER;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.INFUSION_INTERFACE;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.INFUSION_PATTERN_TERMINAL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_CREATIVE_COBBLESTONE_CELL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_CREATIVE_WATER_CELL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_INFINITY_CELL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_INFINITY_ESSENTIA_CELL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_INFINITY_FLUID_CELL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_INFINITY_UNIVERSAL_CELL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_PATTERN_MODIFIER;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_WIRELESS_CONNECTOR_TERMINAL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.THAUMATRIUM_INTERFACE;
import static com.asdflj.ae2thing.loader.ItemAndBlockHolder.WIRELESS_CONNECTOR_TERMINAL;
import static com.glodblock.github.loader.ItemAndBlockHolder.CELL_HOUSING;
import static com.glodblock.github.loader.ItemAndBlockHolder.WIRELESS_INTERFACE_TERM;
import static com.glodblock.github.loader.ItemAndBlockHolder.WIRELESS_PATTERN_TERM;
import static thaumcraft.common.config.ConfigItems.itemResource;
import static thaumcraft.common.config.ConfigItems.itemThaumonomicon;
import static thaumicenergistics.common.blocks.BlockEnum.DISTILLATION_ENCODER;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.asdflj.ae2thing.api.AE2ThingAPI;
import com.asdflj.ae2thing.common.AE2ThingConfig;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.ae2stuff.Ae2StuffIntegration;
import com.asdflj.ae2thing.loader.recipe.WirelessTerminalEnergyRecipe;
import com.asdflj.ae2thing.loader.recipe.WirelessTerminalQuantumBridgeRecipe;
import com.asdflj.ae2thing.util.TicUtil;
import com.asdflj.ae2thing.util.Util;
import com.glodblock.github.common.storage.CellType;

import appeng.api.AEApi;
import cpw.mods.fml.common.registry.GameRegistry;
import thaumcraft.common.config.ConfigBlocks;
import thaumicenergistics.api.ThEApi;

public class RecipeLoader implements Runnable {

    public static final RecipeLoader INSTANCE = new RecipeLoader();
    public static final ItemStack CHEST = new ItemStack(Blocks.chest, 1);
    public static final ItemStack CRAFTING_TABLE = new ItemStack(Blocks.crafting_table, 1);
    public static final ItemStack DIAMOND = new ItemStack(Items.diamond, 1);
    public static final ItemStack FISH = new ItemStack(Items.fish);
    public static final ItemStack EGG = new ItemStack(Items.egg);
    public static final ItemStack AE2_PATTERN_TERM = new ItemStack(
        GameRegistry.findItem("appliedenergistics2", "item.ItemMultiPart"),
        1,
        340);
    public static final ItemStack AE2_DIGITAL_SINGULARITY_CELL = new ItemStack(
        GameRegistry.findItem("appliedenergistics2", "item.ItemExtremeStorageCell.Singularity"),
        1);
    public static final ItemStack AE2FC_DIGITAL_SINGULARITY_CELL = com.glodblock.github.loader.ItemAndBlockHolder.SINGULARITY_CELL
        .stack();
    public static final ItemStack AE2_WIRELESS_TERMINAL = GameRegistry
        .findItemStack("appliedenergistics2", "item.ToolWirelessTerminal", 1);
    public static final ItemStack AE2_TERMINAL = new ItemStack(
        GameRegistry.findItem("appliedenergistics2", "item.ItemMultiPart"),
        1,
        380);
    public static final ItemStack AE2_ME_IO_PORT = AEApi.instance()
        .definitions()
        .blocks()
        .iOPort()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_SINGULARITY = AEApi.instance()
        .definitions()
        .materials()
        .singularity()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_SUPER_SPEED_CARD = new ItemStack(
        GameRegistry.findItem("appliedenergistics2", "item.ItemMultiMaterial"),
        1,
        56);
    public static final ItemStack AE2_MEMORY_CARD = AEApi.instance()
        .definitions()
        .items()
        .memoryCard()
        .maybeStack(1)
        .orNull();

    public static final ItemStack AE2_CRAFTING_CARD = AEApi.instance()
        .definitions()
        .materials()
        .cardCrafting()
        .maybeStack(1)
        .orNull();

    public static final ItemStack AE2_ADV_HOUSING = AEApi.instance()
        .definitions()
        .materials()
        .emptyAdvancedStorageCell()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_64K_PART = AEApi.instance()
        .definitions()
        .materials()
        .cell64kPart()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_BLANK_PATTERN = AEApi.instance()
        .definitions()
        .materials()
        .blankPattern()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_PROCESS_LOG = AEApi.instance()
        .definitions()
        .materials()
        .logicProcessor()
        .maybeStack(1)
        .orNull();

    public static final ItemStack AE2_STORAGE_BUS = AEApi.instance()
        .definitions()
        .parts()
        .storageBus()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_IMPORT_BUS = AEApi.instance()
        .definitions()
        .parts()
        .importBus()
        .maybeStack(1)
        .orNull();
    public static final ItemStack AE2_EXPORT_BUS = AEApi.instance()
        .definitions()
        .parts()
        .exportBus()
        .maybeStack(1)
        .orNull();

    public static ItemStack fluidStorageBus() {
        return com.glodblock.github.loader.ItemAndBlockHolder.FLUID_STORAGE_BUS.stack();
    }

    public static ItemStack fluidImportBus() {
        return com.glodblock.github.loader.ItemAndBlockHolder.FLUID_IMPORT_BUS.stack();
    }

    public static ItemStack fluidExportBus() {
        return com.glodblock.github.loader.ItemAndBlockHolder.FLUID_EXPORT_BUS.stack();
    }

    @Override
    public void run() {
        // GameRegistry.addShapelessRecipe(TOGGLE_VIEW_CELL.stack(), AE2_VIEW_CELL, AE2_PROCESS_LOG);
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                ITEM_PATTERN_MODIFIER.stack(),
                "   ",
                "GPG",
                " L ",
                'G',
                "dyeGreen",
                'P',
                AE2_BLANK_PATTERN,
                'L',
                AE2_PROCESS_LOG));
        GameRegistry.addShapelessRecipe(ITEM_CREATIVE_COBBLESTONE_CELL.stack(), AE2_ADV_HOUSING, AE2_64K_PART);
        GameRegistry.addShapelessRecipe(CRAFTING_DEBUG_CARD.stack(), AE2_MEMORY_CARD, AE2_CRAFTING_CARD);
        GameRegistry.addRecipe(new BackpackManagerRecipe());
        GameRegistry.addRecipe(
            new ShapedOreRecipe(ITEM_INFINITY_CELL.stack(), "CCC", "CCC", "CCC", 'C', AE2_DIGITAL_SINGULARITY_CELL));
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                ITEM_INFINITY_FLUID_CELL.stack(),
                "CCC",
                "CCC",
                "CCC",
                'C',
                AE2FC_DIGITAL_SINGULARITY_CELL));
        if (Mods.THAUMIC_ENERGISTICS.isModLoaded()) {
            var ThE = ThEApi.instance();
            final ItemStack AE2TE_DIGITAL_SINGULARITY_CELL;
            if (ThE != null) {
                AE2TE_DIGITAL_SINGULARITY_CELL = ThE.items().EssentiaCell_Singularity.getStack();
            } else {
                AE2TE_DIGITAL_SINGULARITY_CELL = null;
            }

            if (AE2TE_DIGITAL_SINGULARITY_CELL != null) {
                GameRegistry.addRecipe(
                    new ShapedOreRecipe(
                        ITEM_INFINITY_ESSENTIA_CELL.stack(),
                        "CCC",
                        "CCC",
                        "CCC",
                        'C',
                        AE2TE_DIGITAL_SINGULARITY_CELL));
                GameRegistry.addRecipe(
                    new ShapelessOreRecipe(
                        ITEM_INFINITY_UNIVERSAL_CELL.stack(),
                        ITEM_INFINITY_CELL.stack(),
                        ITEM_INFINITY_FLUID_CELL.stack(),
                        ITEM_INFINITY_ESSENTIA_CELL.stack()));
            }
        } else {
            GameRegistry.addRecipe(
                new ShapelessOreRecipe(
                    ITEM_INFINITY_UNIVERSAL_CELL.stack(),
                    ITEM_INFINITY_CELL.stack(),
                    ITEM_INFINITY_FLUID_CELL.stack()));
        }
        ItemStack ae2StuffWireless = Ae2StuffIntegration.wirelessBlockStack();
        if (ae2StuffWireless != null) {
            GameRegistry
                .addShapelessRecipe(ITEM_WIRELESS_CONNECTOR_TERMINAL.stack(), AE2_WIRELESS_TERMINAL, ae2StuffWireless);
            GameRegistry.addShapelessRecipe(WIRELESS_CONNECTOR_TERMINAL.stack(), AE2_TERMINAL, ae2StuffWireless);
        }
        GameRegistry.addShapelessRecipe(
            EX_IO_PORT.stack(),
            AE2_ME_IO_PORT,
            AE2_SINGULARITY,
            AE2_SUPER_SPEED_CARD,
            AE2_SUPER_SPEED_CARD);
        if (ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL != null) {
            GameRegistry.addShapelessRecipe(
                ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL.stack(),
                WIRELESS_INTERFACE_TERM,
                WIRELESS_PATTERN_TERM.stack());
            WirelessTerminalQuantumBridgeRecipe.register(ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL.stack());
            WirelessTerminalEnergyRecipe.register(ITEM_WIRELESS_DUAL_INTERFACE_TERMINAL.stack());
        }
        GameRegistry.addShapelessRecipe(
            FLUID_PACKET_ENCODER.stack(),
            com.glodblock.github.loader.ItemAndBlockHolder.DECODER.stack());
        GameRegistry.addShapelessRecipe(
            com.glodblock.github.loader.ItemAndBlockHolder.DECODER.stack(),
            FLUID_PACKET_ENCODER.stack());
        GameRegistry.addShapelessRecipe(
            GLOBAL_FLUID_PACKET_DECODER.stack(),
            com.glodblock.github.loader.ItemAndBlockHolder.DECODER.stack(),
            FLUID_PACKET_ENCODER.stack());
        if (Mods.THAUMIC_ENERGISTICS.isModLoaded() && Util.getAEVersion() < 1080) {
            final ItemStack THAUMIUM_INGOT = new ItemStack(itemResource, 1, 2);
            final ItemStack RUNIC_MATRIX = new ItemStack(ConfigBlocks.blockStoneDevice, 1, 2);
            final ItemStack THAUMONOMICON = new ItemStack(itemThaumonomicon, 1);
            final ItemStack THE_DISTILLATION_ENCODER = new ItemStack(DISTILLATION_ENCODER.getBlock(), 1);
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    INFUSION_PATTERN_TERMINAL.stack(),
                    "IRI",
                    "DPE",
                    "ICI",
                    'P',
                    AE2_PATTERN_TERM,
                    'I',
                    THAUMIUM_INGOT,
                    'R',
                    RUNIC_MATRIX,
                    'C',
                    THAUMONOMICON,
                    'D',
                    THE_DISTILLATION_ENCODER,
                    'E',
                    ESSENTIA_DISCRETIZER.stack()));
            GameRegistry.addShapelessRecipe(
                INFUSION_INTERFACE.stack(),
                com.glodblock.github.loader.ItemAndBlockHolder.INTERFACE,
                AE2ThingAPI.PHIAL);
            GameRegistry.addShapelessRecipe(ESSENTIA_DISCRETIZER.stack(), THE_DISTILLATION_ENCODER, AE2ThingAPI.PHIAL);
            GameRegistry.addShapelessRecipe(INFUSION_INTERFACE.stack(), THAUMATRIUM_INTERFACE.stack());
            GameRegistry.addShapelessRecipe(THAUMATRIUM_INTERFACE.stack(), INFUSION_INTERFACE.stack());

        }
        if (Mods.isGt5Loaded()) {
            GTRecipeLoader.INSTANCE.run();
        }
        if (!Mods.SNL.isModLoaded()) {
            GameRegistry.addShapelessRecipe(
                ItemAndBlockHolder.UNIVERSAL_STORAGE_BUS.stack(),
                fluidStorageBus(),
                AE2_STORAGE_BUS);
            GameRegistry
                .addShapelessRecipe(ItemAndBlockHolder.UNIVERSAL_IMPORT_BUS.stack(), fluidImportBus(), AE2_IMPORT_BUS);
            GameRegistry
                .addShapelessRecipe(ItemAndBlockHolder.UNIVERSAL_EXPORT_BUS.stack(), fluidExportBus(), AE2_EXPORT_BUS);
        }
        GameRegistry.addRecipe(new ShapedOreRecipe(BLOCK_FISHBIG.stack(), "FFF", "F F", "FFF", 'F', FISH));
        GameRegistry.addRecipe(new ShapedOreRecipe(BLOCK_MDDyue.stack(), "EEE", "E E", "EEE", 'E', EGG));
        GameRegistry.addRecipe(
            new ShapelessOreRecipe(ITEM_CREATIVE_WATER_CELL, CELL_HOUSING.stack(1, 1), CellType.Cell64kPart.stack(1)));
    }

    private static final class BackpackManagerRecipe extends ShapedOreRecipe {

        private final ShapedOreRecipe ticRecipe;

        private BackpackManagerRecipe() {
            super(BACKPACK_MANAGER.stack(), ingredients(CRAFTING_TABLE));
            ticRecipe = Mods.TINKERS_CONSTRUCT.isModLoaded()
                ? new ShapedOreRecipe(BACKPACK_MANAGER.stack(), ingredients(TicUtil.getToolStation()))
                : null;
        }

        private static Object[] ingredients(ItemStack station) {
            return new Object[] { "TDT", "TCT", "TDT", 'C', CHEST, 'D', DIAMOND, 'T', station };
        }

        @Override
        public boolean matches(InventoryCrafting inv, World world) {
            return ticRecipe != null && AE2ThingConfig.backpackTerminalAddTicSupport ? ticRecipe.matches(inv, world)
                : super.matches(inv, world);
        }

        @Override
        public Object[] getInput() {
            return ticRecipe != null && AE2ThingConfig.backpackTerminalAddTicSupport ? ticRecipe.getInput()
                : super.getInput();
        }
    }
}
