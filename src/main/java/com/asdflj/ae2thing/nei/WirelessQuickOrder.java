package com.asdflj.ae2thing.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.api.AE2ThingAPI;
import com.asdflj.ae2thing.api.adapter.terminal.IGuiCraftAmount;
import com.asdflj.ae2thing.api.adapter.terminal.ITerminal;
import com.asdflj.ae2thing.client.event.UpdateAmountTextEvent;
import com.asdflj.ae2thing.client.gui.GuiCraftAmount;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.snl.YogIntegration;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;
import com.asdflj.ae2thing.network.CPacketCraftRequest;
import com.asdflj.ae2thing.network.CPacketInventoryAction;
import com.asdflj.ae2thing.network.CPacketWirelessCraftAmount;
import com.asdflj.ae2thing.util.Ae2ReflectClient;
import com.asdflj.ae2thing.util.InvUtil;
import com.asdflj.ae2thing.util.Util;

import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.api.parts.IPart;
import appeng.api.parts.PartItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IDisplayRepo;
import appeng.api.storage.data.IItemList;
import appeng.client.gui.AEBaseGui;
import appeng.client.me.ItemRepo;
import appeng.container.AEBaseContainer;
import appeng.container.implementations.ContainerCraftAmount;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketMonitorableAction;
import appeng.helpers.InventoryAction;
import appeng.helpers.MonitorableAction;
import appeng.util.Platform;
import codechicken.nei.ItemPanels;
import codechicken.nei.NEIClientUtils;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.ints.IntObjectPair;

public final class WirelessQuickOrder {

    private static FallbackDrag pending;
    private static int nextRequestId;
    private static int activeRequestId;

    public static void trackFallbackDrag(GuiScreen source, ItemStack draggedStack, Runnable clearDrag) {
        pending = draggedStack == null ? null : new FallbackDrag(source, activeRequestId, clearDrag);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onGuiOpen(GuiOpenEvent event) {
        final FallbackDrag drag = pending;
        if (drag == null || !(event.gui instanceof GuiCraftAmount)
            || drag.source() != Minecraft.getMinecraft().currentScreen) {
            return;
        }

        pending = null;
        drag.clearDrag()
            .run();
    }

    public static ClickResult handleMiddleClick(ItemStack hovered, Runnable clearDrag) {
        if (hovered == null || !NEI_TH_Config.getConfigValue(ButtonConstants.NEI_CRAFT_ITEM)) {
            return ClickResult.ignored;
        }

        final IAEStack<?> aes = Util.toPatternStack(hovered);
        if (aes == null) {
            return ClickResult.ignored;
        }

        final Minecraft mc = Minecraft.getMinecraft();
        final GuiScreen gui = mc.currentScreen;

        if (gui instanceof IGuiCraftAmount g) {
            final long amount = Math.clamp(aes.getStackSize(), 1, Long.MAX_VALUE);
            final IAEStack<?> current = g.getTarget();

            if (mc.thePlayer.openContainer instanceof ContainerCraftAmount && !aes.isSameType(current)) {
                aes.setStackSize(amount);
                AE2Thing.proxy.netHandler.sendToServer(new CPacketCraftRequest(aes, amount));
            }

            g.setAmount(amount);
            clearDrag.run();
            return ClickResult.handled;
        }

        if (gui instanceof AEBaseGui g) {
            final IDisplayRepo repo = Util.getDisplayRepo(g);

            if (repo != null) {
                if (NEIClientUtils.altKey()) {
                    repo.setSearchString(hovered.getDisplayName());
                    Util.setSearchFieldText(g, Platform.getItemDisplayName(hovered));
                    clearDrag.run();
                    return ClickResult.handled;
                }

                if (g.inventorySlots instanceof AEBaseContainer c) {
                    if (NEIClientUtils.shiftKey()) {
                        c.setTargetStack(aes);
                        NetworkHandler.instance
                            .sendToServer(new PacketMonitorableAction(MonitorableAction.PICKUP_OR_SET_DOWN, -1));
                        clearDrag.run();
                        return ClickResult.handled;
                    }

                    if (GuiScreen.isCtrlKeyDown()) {
                        c.setTargetStack(aes);
                        NetworkHandler.instance
                            .sendToServer(new PacketMonitorableAction(MonitorableAction.PICKUP_SINGLE, -1));
                        clearDrag.run();
                        return ClickResult.handled;
                    }

                    if (canCraft(repo, aes)) {
                        if (aes.getStackSize() <= 0) {
                            aes.setStackSize(1);
                        }

                        if (c.getTarget() instanceof IGuiItemObject o && o.getItemStack() != null
                            && o.getItemStack()
                                .getItem() != null) {
                            openCraftAmount(
                                o.getItemStack()
                                    .getItem()
                                    .getClass(),
                                c,
                                aes);
                            clearDrag.run();
                            return ClickResult.handled;
                        }

                        if (c.getTarget() instanceof IPart p) {
                            final ItemStack part = p.getItemStack(PartItemStack.Network);
                            if (part != null && part.getItem() != null) {
                                openCraftAmount(
                                    part.getItem()
                                        .getClass(),
                                    c,
                                    aes);
                                clearDrag.run();
                                return ClickResult.handled;
                            }
                        }
                    }
                }

                return ClickResult.ignored;
            }
        }

        return openWirelessCraftAmount(aes);
    }

    public static boolean canCraft(IDisplayRepo repo, IAEStack<?> target) {
        if (repo == null || target == null) {
            return false;
        }

        if (repo instanceof ItemRepo itemRepo) {
            final IItemList<IAEStack<?>> list = Ae2ReflectClient.getList(itemRepo);
            final IAEStack<?> found = list == null ? null : list.findPrecise(target);
            if (found != null) {
                return found.isCraftable();
            }
        }

        for (int i = 0; i < repo.size(); i++) {
            final IAEStack<?> found = repo.getReferenceStack(i);
            if (found != null && found.isSameType(target)) {
                return found.isCraftable();
            }
        }

        return false;
    }

    private static void openCraftAmount(Class<? extends Item> itemClass, AEBaseContainer c, IAEStack<?> aes) {
        for (ITerminal terminal : AE2ThingAPI.instance()
            .terminal()
            .getTerminalSet()) {
            if (terminal.getClasses()
                .contains(itemClass)) {
                c.setTargetStack(aes);
                terminal.openCraftAmount();
                MinecraftForge.EVENT_BUS.post(new UpdateAmountTextEvent(aes.getStackSize()));
                return;
            }
        }

        c.setTargetStack(aes);
        AE2Thing.proxy.netHandler.sendToServer(new CPacketInventoryAction(InventoryAction.AUTO_CRAFT, 0, 0, aes));
    }

    private static ClickResult openWirelessCraftAmount(IAEStack<?> aes) {
        final EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return ClickResult.ignored;
        }

        final IntObjectPair<?> terminal = InvUtil.findWirelessTerminal(player);
        final boolean noTerminal = terminal == null;
        if (noTerminal) {
            if (!Mods.BAUBLES.isModLoaded() && !YogIntegration.isAvailable()) {
                return ClickResult.ignored;
            }

            if (NEIClientUtils.getHeldItem() != null || ItemPanels.itemPanel.draggedStack != null
                || ItemPanels.bookmarkPanel.draggedStack != null) {
                return ClickResult.ignored;
            }
        }

        if (aes.getStackSize() <= 0) {
            aes.setStackSize(1);
        }

        final int slot = !noTerminal && PlayerInvType.typeOf(terminal.leftInt()) == PlayerInvType.PLAYER_INV
            ? terminal.leftInt()
            : PlayerInvType.NO_SLOT;
        final int requestId = ++nextRequestId;
        activeRequestId = requestId;
        AE2Thing.proxy.netHandler.sendToServer(new CPacketWirelessCraftAmount(slot, aes, requestId));
        return noTerminal ? ClickResult.fallback : ClickResult.handled;
    }

    public static void onServerRejected(int requestId) {
        final FallbackDrag drag = pending;
        if (drag == null || drag.requestId() != requestId) {
            return;
        }

        pending = null;
        drag.clearDrag()
            .run();
    }

    public enum ClickResult {
        ignored,
        handled,
        fallback
    }

    private record FallbackDrag(GuiScreen source, int requestId, Runnable clearDrag) {}
}
