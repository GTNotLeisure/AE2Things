package com.asdflj.ae2thing.nei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.network.CPacketWirelessPull;
import com.asdflj.ae2thing.util.Util;

import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IDisplayRepo;
import appeng.client.gui.AEBaseGui;
import codechicken.nei.api.IBookmarkContainerHandler;

public class WirelessBookmarkContainerHandler implements IBookmarkContainerHandler {

    public static final WirelessBookmarkContainerHandler INSTANCE = new WirelessBookmarkContainerHandler();

    private WirelessBookmarkContainerHandler() {}

    @Override
    public List<ItemStack> getStorageStacks(GuiContainer guiContainer) {
        if (!(guiContainer instanceof AEBaseGui gui)) return Collections.emptyList();

        IDisplayRepo repo = Util.getDisplayRepo(gui);
        if (repo == null) return Collections.emptyList();

        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < repo.size(); i++) {
            IAEStack<?> stack = repo.getReferenceStack(i);
            if (!(stack instanceof IAEItemStack item) || item.getStackSize() <= 0) continue;
            ItemStack is = item.getItemStack();
            if (is != null) stacks.add(is.copy());
        }
        return stacks;
    }

    @Override
    public void pullBookmarkItemsFromContainer(GuiContainer guiContainer, ArrayList<ItemStack> bookmarkItems) {
        if (bookmarkItems == null || bookmarkItems.isEmpty()) return;

        final int chunkSize = 16;
        for (int i = 0; i < bookmarkItems.size(); i += chunkSize) {
            final int end = Math.min(bookmarkItems.size(), i + chunkSize);
            AE2Thing.proxy.netHandler
                .sendToServer(new CPacketWirelessPull(new ArrayList<>(bookmarkItems.subList(i, end))));
        }
    }
}
