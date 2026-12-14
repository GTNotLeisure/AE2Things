package com.asdflj.ae2thing.client.render;

import net.minecraft.client.Minecraft;

import com.asdflj.ae2thing.util.Ae2ReflectClient;
import com.asdflj.ae2thing.util.Util;

import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IDisplayRepo;
import appeng.api.storage.data.IItemList;
import appeng.client.gui.AEBaseGui;
import appeng.client.me.ItemRepo;

public final class PatternSlotOverlay {

    private PatternSlotOverlay() {}

    public static void drawCraftable(AEBaseGui gui, int x, int y, IAEStack<?> patternStack) {
        IDisplayRepo displayRepo = Util.getDisplayRepo(gui);
        if (!(displayRepo instanceof ItemRepo repo)) return;

        IItemList<IAEStack<?>> list = Ae2ReflectClient.getList(repo);
        IAEStack<?> lookup = Util.toAEStack(patternStack);
        if (lookup == null) return;

        IAEStack<?> networkStack = list.findPrecise(lookup);
        if (networkStack == null || !networkStack.isCraftable()) return;
        IAEStack<?> iconStack = networkStack.copy();
        iconStack.setStackSize(1);
        iconStack.drawOverlayInGui(Minecraft.getMinecraft(), x, y, false, false, true, true);
    }
}
