package com.asdflj.ae2thing.integration.enderio;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.client.gui.GuiCraftAmount;
import com.asdflj.ae2thing.coremod.mixin.enderio.AccessorGuiExternalConnection;
import com.asdflj.ae2thing.util.BlockPos;
import com.enderio.core.api.client.gui.ITabPanel;

import appeng.client.gui.implementations.GuiCraftConfirm;
import appeng.client.gui.implementations.GuiCraftingStatus;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import crazypants.enderio.conduit.gui.GuiExternalConnection;

public final class EIOConduitTabRestore {

    private Selection pending;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onGuiOpen(GuiOpenEvent event) {
        final GuiScreen previous = Minecraft.getMinecraft().currentScreen;
        final GuiScreen next = event.gui;

        if (previous instanceof GuiExternalConnection conduit && next instanceof GuiCraftAmount) {
            pending = Selection.capture(conduit);
            return;
        }

        if (pending == null || previous == next) return;
        if (isCraftScreen(previous) && isCraftScreen(next)) return;

        final Selection selection = pending;
        pending = null;
        if (isCraftScreen(previous) && next instanceof GuiExternalConnection conduit) {
            selection.restore(conduit);
        }
    }

    private static boolean isCraftScreen(GuiScreen screen) {
        return screen instanceof GuiCraftAmount || screen instanceof GuiCraftConfirm
            || screen instanceof GuiCraftingStatus;
    }

    private record Selection(BlockPos pos, ForgeDirection side, Class<? extends ITabPanel> panelType) {

        private static Selection capture(GuiExternalConnection gui) {
            if (!(gui instanceof AccessorGuiExternalConnection accessor)) return null;

            final TileEntity tile = gui.getContainer()
                .getTileEntity();
            final int index = accessor.ae2t$getActiveTab();
            final List<ITabPanel> tabs = accessor.ae2t$getTabs();
            if (tile == null || tile.getWorldObj() == null || index < 0 || index >= tabs.size()) return null;

            return new Selection(
                new BlockPos(tile),
                gui.getDir(),
                tabs.get(index)
                    .getClass());
        }

        private void restore(GuiExternalConnection gui) {
            if (gui.getDir() != side || !(gui instanceof AccessorGuiExternalConnection accessor)) return;

            final TileEntity tile = gui.getContainer()
                .getTileEntity();
            if (tile == null || !pos.equals(new BlockPos(tile))) return;

            final List<ITabPanel> tabs = accessor.ae2t$getTabs();
            for (int i = 0; i < tabs.size(); i++) {
                if (tabs.get(i)
                    .getClass() == panelType) {
                    // GuiOpenEvent precedes initGui(), so Ender IO initializes the restored panel itself.
                    accessor.ae2t$setActiveTab(i);
                    return;
                }
            }
        }
    }
}
