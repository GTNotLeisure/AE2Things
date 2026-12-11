package com.asdflj.ae2thing.integration.tinkers;

import java.util.function.Function;

import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;

import com.asdflj.ae2thing.coremod.mixin.tinkers.AccessorFurnaceContainer;
import com.asdflj.ae2thing.coremod.mixin.tinkers.AccessorPartCrafterChestContainer;
import com.asdflj.ae2thing.coremod.mixin.tinkers.AccessorPartCrafterContainer;
import com.asdflj.ae2thing.inventory.gui.ExternalGuiSupport;

import tconstruct.TConstruct;
import tconstruct.smeltery.SmelteryProxyCommon;
import tconstruct.smeltery.inventory.SmelteryContainer;
import tconstruct.tools.ToolProxyCommon;
import tconstruct.tools.inventory.CraftingStationContainer;
import tconstruct.tools.inventory.FrypanContainer;
import tconstruct.tools.inventory.FurnaceContainer;
import tconstruct.tools.inventory.PartChestContainer;
import tconstruct.tools.inventory.PartCrafterChestContainer;
import tconstruct.tools.inventory.PartCrafterContainer;
import tconstruct.tools.inventory.PatternChestContainer;
import tconstruct.tools.inventory.PatternShaperChestContainer;
import tconstruct.tools.inventory.PatternShaperContainer;
import tconstruct.tools.inventory.ToolForgeContainer;
import tconstruct.tools.inventory.ToolStationContainer;

public final class TinkersGuiSupport {

    public static void register() {
        register(
            CraftingStationContainer.class,
            ToolProxyCommon.craftingStationID,
            container -> ((CraftingStationContainer) container).logic);
        register(FrypanContainer.class, ToolProxyCommon.frypanGuiID, container -> ((FrypanContainer) container).logic);
        register(
            FurnaceContainer.class,
            ToolProxyCommon.furnaceID,
            container -> ((AccessorFurnaceContainer) container).ae2t$getLogic());
        register(
            PartCrafterContainer.class,
            ToolProxyCommon.partBuilderID,
            container -> ((AccessorPartCrafterContainer) container).ae2t$getLogic());
        register(
            PartCrafterChestContainer.class,
            ToolProxyCommon.partBuilderID,
            container -> ((AccessorPartCrafterChestContainer) container).ae2t$getLogic());
        register(
            PartChestContainer.class,
            ToolProxyCommon.partChestID,
            container -> ((PartChestContainer) container).logic);
        register(
            PatternChestContainer.class,
            ToolProxyCommon.patternChestID,
            container -> ((PatternChestContainer) container).logic);
        register(
            PatternShaperContainer.class,
            ToolProxyCommon.stencilTableID,
            container -> ((PatternShaperContainer) container).logic);
        register(
            PatternShaperChestContainer.class,
            ToolProxyCommon.stencilTableID,
            container -> ((PatternShaperChestContainer) container).logic);
        register(
            SmelteryContainer.class,
            SmelteryProxyCommon.smelteryGuiID,
            container -> ((SmelteryContainer) container).logic);
        register(
            ToolStationContainer.class,
            ToolProxyCommon.toolStationID,
            container -> ((ToolStationContainer) container).logic);
        register(
            ToolForgeContainer.class,
            ToolProxyCommon.toolForgeID,
            container -> ((ToolForgeContainer) container).logic);
    }

    private static void register(Class<? extends Container> type, int guiId,
        Function<Container, TileEntity> tileGetter) {
        ExternalGuiSupport.register(type, (player, container) -> {
            TileEntity tile = tileGetter.apply(container);
            if (tile == null) return null;

            return ExternalGuiSupport.primary(
                tile,
                player,
                mp -> mp
                    .openGui(TConstruct.instance, guiId, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord));
        });
    }
}
