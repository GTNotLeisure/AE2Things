package com.asdflj.ae2thing.integration.thaumcraft;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;

import com.asdflj.ae2thing.coremod.mixin.thaumcraft.AccessorArcaneWorkbench;
import com.asdflj.ae2thing.inventory.gui.ExternalGuiSupport;

import thaumcraft.common.Thaumcraft;
import thaumcraft.common.container.ContainerAlchemyFurnace;
import thaumcraft.common.container.ContainerArcaneWorkbench;
import thaumcraft.common.container.ContainerDeconstructionTable;
import thaumcraft.common.container.ContainerResearchTable;
import thaumcraft.common.container.ContainerThaumatorium;

public final class ThaumcraftGuiSupport {

    private ThaumcraftGuiSupport() {}

    public static void register() {
        register(ContainerArcaneWorkbench.class, 13);
        register(ContainerResearchTable.class, 10);
        register(ContainerDeconstructionTable.class, 8);
        register(ContainerAlchemyFurnace.class, 9);
        register(ContainerThaumatorium.class, 3);
    }

    private static void register(Class<? extends Container> type, int guiId) {
        ExternalGuiSupport.register(type, (player, container) -> {
            final TileEntity tile = tile(container);
            if (tile == null) return null;

            return ExternalGuiSupport.primary(tile, player, mp -> open(tile, mp, guiId));
        });
    }

    private static void open(TileEntity tile, EntityPlayerMP player, int guiId) {
        player.openGui(Thaumcraft.instance, guiId, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
    }

    private static TileEntity tile(Container container) {
        if (container instanceof ContainerArcaneWorkbench arcaneWorkbench) {
            return ((AccessorArcaneWorkbench) arcaneWorkbench).ae2t$getTile();
        }

        if (container.inventorySlots.isEmpty()) return null;
        return container.getSlot(0).inventory instanceof TileEntity tile ? tile : null;
    }
}
