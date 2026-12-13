package com.asdflj.ae2thing.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;

import com.asdflj.ae2thing.client.gui.GuiCraftAmount;

import codechicken.nei.PanelWidget;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class WirelessQuickOrder {

    private static FallbackDrag pending;

    public static void trackFallbackDrag(PanelWidget<?> panel, ItemStack stack) {
        pending = stack == null ? null : new FallbackDrag(Minecraft.getMinecraft().currentScreen, panel, stack);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onGuiOpen(GuiOpenEvent event) {
        final FallbackDrag drag = pending;
        pending = null;
        if (drag != null && event.gui instanceof GuiCraftAmount
            && drag.source() == Minecraft.getMinecraft().currentScreen
            && drag.panel().draggedStack == drag.stack()) {
            drag.panel().draggedStack = null;
        }
    }

    private record FallbackDrag(GuiScreen source, PanelWidget<?> panel, ItemStack stack) {}
}
