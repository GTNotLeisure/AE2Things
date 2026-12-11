package com.asdflj.ae2thing.integration.forestry;

import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;

import com.asdflj.ae2thing.coremod.mixin.forestry.AccessorContainerTile;
import com.asdflj.ae2thing.inventory.gui.ExternalGuiSupport;

import forestry.core.gui.ContainerForestry;
import forestry.core.gui.ContainerTile;
import forestry.core.gui.GuiHandler;
import forestry.core.gui.IGuiHandlerTile;

public final class ForestryGuiSupport {

    private ForestryGuiSupport() {}

    public static void register() {
        ExternalGuiSupport.register(ContainerForestry.class, (player, container) -> {
            final TileEntity tile = tile(container);
            if (!(tile instanceof IGuiHandlerTile gui)) return null;

            return ExternalGuiSupport.primary(tile, player, mp -> GuiHandler.openGui(mp, gui));
        });
    }

    private static TileEntity tile(Container container) {
        if (container instanceof ContainerTile<?>tile) {
            return ((AccessorContainerTile) tile).ae2t$getTile();
        }

        if (container.inventorySlots.isEmpty()) return null;
        return container.getSlot(0).inventory instanceof TileEntity tile ? tile : null;
    }
}
