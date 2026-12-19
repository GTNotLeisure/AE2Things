package com.asdflj.ae2thing.nei;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import net.minecraftforge.common.MinecraftForge;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.Tags;
import com.asdflj.ae2thing.client.gui.GuiCraftingTerminal;
import com.asdflj.ae2thing.client.gui.GuiInfusionPatternTerminal;
import com.asdflj.ae2thing.client.gui.GuiWirelessDualInterfaceTerminal;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.nei.recipes.NEIRecipeUtil;
import com.github.vfyjxf.nee.nei.NEETerminalBookmarkContainerHandler;

import appeng.core.AELog;
import codechicken.lib.config.ConfigTagParent;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.config.Option;
import codechicken.nei.event.NEIConfigsLoadedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

@SuppressWarnings("unused")
public class NEI_TH_Config implements IConfigureNEI {

    private static final ConfigTagParent tag = NEIClientConfig.global.config;
    private static boolean registered = false;

    @Override
    public void loadConfig() {
        API.registerNEIGuiHandler(new AE2TH_NEIGuiHandler());
        API.registerUsageHandler(new InfinityStorageCellUsageHandler());
        List<String> recipes = new ObjectArrayList<>();
        recipes.add("crafting");
        recipes.add("crafting2x2");
        for (String identifier : recipes) {
            // that NEE handlers take priority
            if (!API.hasGuiOverlayHandler(GuiCraftingTerminal.class, identifier)) {
                API.registerGuiOverlayHandler(GuiCraftingTerminal.class, CraftingTransferHandler.INSTANCE, identifier);
            }
        }
        recipes.clear();
        recipes.add("infusionCrafting");
        recipes.add("cruciblerecipe");
        for (String identifier : recipes) {
            if (!API.hasGuiOverlayHandler(GuiInfusionPatternTerminal.class, identifier)) {
                API.registerGuiOverlayHandler(
                    GuiInfusionPatternTerminal.class,
                    PatternTerminalRecipeTransferHandler.INSTANCE,
                    identifier);
            }
        }
        for (String identifier : NEIRecipeUtil.getSupportRecipes()) {
            if (!API.hasGuiOverlayHandler(GuiWirelessDualInterfaceTerminal.class, identifier)) {
                API.registerGuiOverlayHandler(
                    GuiWirelessDualInterfaceTerminal.class,
                    PatternTerminalRecipeTransferHandler.INSTANCE,
                    identifier);
            }
        }
        addOption(new BaseToggleButton(ButtonConstants.HISTORY, false));
        addOption(new BaseToggleButton(ButtonConstants.INVENTORY_STATE));
        addOption(new BaseToggleButton(ButtonConstants.ULTRA_TERMINAL_MODE));
        addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL, false));
        if (Mods.isGt5Loaded()) {
            addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_APPEND_CIRCUIT_DAMAGE));
            addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_APPEND_NON_CONSUMED_ITEMS, false));
            addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_INCLUDE_NON_CONSUMED, false));
        }
        addOption(new BaseTextField(ButtonConstants.DUAL_INTERFACE_TERMINAL_NO_MERGE));
        addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_AUTO_UPLOAD, false));
        addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_FILTER_BYPRODUCTS));
        addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_ENHANCED_SEARCH, false));
        addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_ENHANCED_SEARCH_DEBUG, false));
        addOption(new BaseToggleButton(ButtonConstants.HIDE_ENCODE_BUTTON_TOOLTIP, false));
        // API.addOption(new BaseToggleButton(ButtonConstants.PINNED_BAR)); //remove
        // API.addOption(new BaseToggleButton(ButtonConstants.PINNED_BAR_REMOVE));
        // API.addOption(new BaseToggleButton(ButtonConstants.PINNED_BAR_CRAFTING_STATE));
        addOption(new BaseToggleButton(ButtonConstants.NEI_CRAFT_ITEM));
        addOption(new BaseToggleButton(ButtonConstants.TERMINAL_AUTO_CRAFT));
        if (Mods.PROGRAMMABLE_HATCHES.isModLoaded()) {
            addOption(new BaseToggleButton(ButtonConstants.DUAL_INTERFACE_TERMINAL_FILL_CIRCUIT, false));
        }
        if (Mods.BLOCK_RENDERER.isModLoaded()) {
            addOption(new BaseToggleButton(ButtonConstants.BLOCK_RENDER));
        }
        if (Mods.NOT_ENOUGH_ENERGISTICS.isModLoaded()) {
            API.registerBookmarkContainerHandler(
                GuiWirelessDualInterfaceTerminal.class,
                NEETerminalBookmarkContainerHandler.instance);

            if (!registered) {
                MinecraftForge.EVENT_BUS.register(this);
                registered = true;
            }
        }
        addOption(
            new OptionLabel(
                "ae2thing.dual_interface_terminal.encode_auto_upload",
                "ae2thing.dual_interface_terminal.encode_auto_upload",
                "ae2thing.dual_interface_terminal.encode_auto_upload.desc",
                "ae2thing.dual_interface_terminal.encode_auto_upload.desc_sum",
                "ae2thing.dual_interface_terminal.encode_auto_upload.desc_click",
                "ae2thing.dual_interface_terminal.encode_auto_upload.desc_scroll",
                "ae2thing.dual_interface_terminal.enhanced_search.desc",
                "ae2thing.dual_interface_terminal.enhanced_search_debug.desc"));
    }

    private static void addOption(Option option) {
        try {
            API.addOption(option);
        } catch (Throwable t) {
            AELog.error("[AE2Thing]: failed to register NEI option '{}'", option.name, t);
        }
    }

    public static boolean getConfigValue(String identifier) {
        return tag.getTag(identifier)
            .getBooleanValue(true);
    }

    public static Set<String> getConfigList(String identifier) {
        final Set<String> values = new ObjectLinkedOpenHashSet<>();
        final String raw = tag.getTag(identifier)
            .getValue("");
        for (String part : raw.split(",")) {
            final String trimmed = part.trim();
            if (!trimmed.isEmpty()) values.add(trimmed);
        }
        return values;
    }

    @Override
    public String getName() {
        return AE2Thing.NAME;
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }

    @SubscribeEvent
    public void installNEERecipeProcessor(NEIConfigsLoadedEvent event) {
        if (!Mods.NOT_ENOUGH_ENERGISTICS.isModLoaded()) {
            return;
        }

        Set<String> defaultIdentifiers = new ObjectOpenHashSet<>(
            Arrays.asList("crafting", "crafting2x2", "brewing", "smelting", "fuel", null));
        Set<String> identifiers = new ObjectOpenHashSet<>(defaultIdentifiers);
        identifiers.addAll(NEEUtils.allIdentifiers());

        for (String identifier : identifiers) {
            if (!API.hasGuiOverlayHandler(GuiWirelessDualInterfaceTerminal.class, identifier)) {
                API.registerGuiOverlay(GuiWirelessDualInterfaceTerminal.class, identifier);
                API.registerGuiOverlayHandler(
                    GuiWirelessDualInterfaceTerminal.class,
                    PatternTerminalRecipeTransferHandler.INSTANCE,
                    identifier);
            }
        }
    }
}
