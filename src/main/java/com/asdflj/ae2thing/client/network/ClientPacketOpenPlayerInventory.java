package com.asdflj.ae2thing.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;

public class ClientPacketOpenPlayerInventory {

    public static void open() {
        final Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null) return;

        minecraft.func_152344_a(() -> {
            minecraft.thePlayer.closeScreen();
            minecraft.thePlayer.openContainer = minecraft.thePlayer.inventoryContainer;
            minecraft.displayGuiScreen(new GuiInventory(minecraft.thePlayer));
        });
    }
}
