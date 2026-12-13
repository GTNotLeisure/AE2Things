package com.asdflj.ae2thing.coremod.mixin.nei;

import static com.asdflj.ae2thing.nei.NEI_TH_Config.getConfigValue;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.api.AE2ThingAPI;
import com.asdflj.ae2thing.api.adapter.terminal.IGuiCraftAmount;
import com.asdflj.ae2thing.api.adapter.terminal.ITerminal;
import com.asdflj.ae2thing.client.event.UpdateAmountTextEvent;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.snl.YogIntegration;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;
import com.asdflj.ae2thing.nei.ButtonConstants;
import com.asdflj.ae2thing.nei.WirelessQuickOrder;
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
import codechicken.nei.PanelWidget;
import codechicken.nei.Widget;
import codechicken.nei.guihook.IContainerTooltipHandler;
import it.unimi.dsi.fastutil.ints.IntObjectPair;

@SuppressWarnings("UnusedMixin")
@Mixin(PanelWidget.class)
public abstract class MixinPanelWidget extends Widget implements IContainerTooltipHandler {

    @Shadow(remap = false)
    public abstract ItemStack getStackMouseOver(int mousex, int mousey);

    @Shadow(remap = false)
    public ItemStack draggedStack;

    @Unique
    private boolean ae2t$requestedWirelessLookup;

    @Inject(method = "handleClick", at = @At(value = "HEAD"), remap = false, cancellable = true)
    public void handleClick(int mousex, int mousey, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 2) return;
        try {
            ItemStack is = this.getStackMouseOver(mousex, mousey);
            if (is == null) return;
            IAEStack<?> aes = Util.toAEStack(is);
            GuiScreen gui = Minecraft.getMinecraft().currentScreen;

            if (gui instanceof IGuiCraftAmount g) {
                final long amount = Math.clamp(aes.getStackSize(), 1, Long.MAX_VALUE);
                final IAEStack<?> current = g.getTarget();
                if (Minecraft.getMinecraft().thePlayer.openContainer instanceof ContainerCraftAmount
                    && (current == null || !current.isSameType(aes))) {
                    aes.setStackSize(amount);
                    AE2Thing.proxy.netHandler.sendToServer(new CPacketCraftRequest(aes, amount));
                }
                g.setAmount(amount);
                this.ae2t$cancelHandledClick(cir);
                return;
            }

            if (gui instanceof AEBaseGui g) {
                IDisplayRepo repo = Util.getDisplayRepo(g);
                if (repo != null) {
                    if (NEIClientUtils.altKey()) {
                        repo.setSearchString(is.getDisplayName());
                        Util.setSearchFieldText(g, Platform.getItemDisplayName(is));
                        this.ae2t$cancelHandledClick(cir);
                        return;
                    }

                    if (g.inventorySlots instanceof AEBaseContainer c) {
                        if (NEIClientUtils.shiftKey()) {
                            c.setTargetStack(aes);
                            NetworkHandler.instance
                                .sendToServer(new PacketMonitorableAction(MonitorableAction.PICKUP_OR_SET_DOWN, -1));
                            this.ae2t$cancelHandledClick(cir);
                            return;
                        }

                        if (GuiScreen.isCtrlKeyDown()) {
                            c.setTargetStack(aes);
                            NetworkHandler.instance
                                .sendToServer(new PacketMonitorableAction(MonitorableAction.PICKUP_SINGLE, -1));
                            this.ae2t$cancelHandledClick(cir);
                            return;
                        }

                        if (getConfigValue(ButtonConstants.NEI_CRAFT_ITEM) && aes != null
                            && repo instanceof ItemRepo itemRepo
                            && this.ae2t$canCraft(itemRepo, aes)) {
                            if (aes.getStackSize() <= 0) {
                                aes.setStackSize(1);
                            }

                            if (c.getTarget() instanceof IGuiItemObject o && o.getItemStack() != null
                                && o.getItemStack()
                                    .getItem() != null) {
                                this.ae2t$openCraftAmount(
                                    o.getItemStack()
                                        .getItem()
                                        .getClass(),
                                    c,
                                    aes);
                                this.ae2t$cancelHandledClick(cir);
                                return;
                            }

                            if (c.getTarget() instanceof IPart p) {
                                ItemStack part = p.getItemStack(PartItemStack.Network);
                                if (part != null && part.getItem() != null) {
                                    this.ae2t$openCraftAmount(
                                        part.getItem()
                                            .getClass(),
                                        c,
                                        aes);
                                    this.ae2t$cancelHandledClick(cir);
                                    return;
                                }
                            }
                        }
                    }
                }

                ae2t$tryWirelessCraftAmount(aes, cir);
                return;
            }

            ae2t$tryWirelessCraftAmount(aes, cir);
        } catch (Exception ignored) {}
    }

    @Inject(method = "handleClick", at = @At("RETURN"), remap = false)
    private void ae2t$trackWirelessLookupDrag(int mousex, int mousey, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 2 || !this.ae2t$requestedWirelessLookup) return;

        this.ae2t$requestedWirelessLookup = false;
        WirelessQuickOrder.trackFallbackDrag((PanelWidget<?>) (Object) this, this.draggedStack);
    }

    @Unique
    private void ae2t$cancelHandledClick(CallbackInfoReturnable<Boolean> cir) {
        this.draggedStack = null;
        cir.setReturnValue(true);
    }

    @Unique
    private void ae2t$tryWirelessCraftAmount(IAEStack<?> aes, CallbackInfoReturnable<Boolean> cir) {
        if (aes == null || !getConfigValue(ButtonConstants.NEI_CRAFT_ITEM)) return;
        if (!ae2t$openWirelessCraftAmount(aes)) return;

        this.ae2t$cancelHandledClick(cir);
    }

    @Unique
    private boolean ae2t$openWirelessCraftAmount(@NotNull IAEStack<?> aes) {
        final EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return false;

        final IntObjectPair<?> terminal = InvUtil.findWirelessTerminal(player);
        if (terminal == null) {
            if (!Mods.BAUBLES.isModLoaded() && !YogIntegration.isAvailable()) return false;
            if (NEIClientUtils.getHeldItem() != null || ItemPanels.itemPanel.draggedStack != null
                || ItemPanels.bookmarkPanel.draggedStack != null) return false;
        }

        if (aes.getStackSize() <= 0) aes.setStackSize(1);
        final int slot = terminal != null && PlayerInvType.typeOf(terminal.leftInt()) == PlayerInvType.PLAYER_INV
            ? terminal.leftInt()
            : PlayerInvType.NO_SLOT;
        AE2Thing.proxy.netHandler.sendToServer(new CPacketWirelessCraftAmount(slot, aes));
        // If the client could not see a terminal, leave the regular NEI click in place unless the server opens a GUI.
        this.ae2t$requestedWirelessLookup = terminal == null;
        return terminal != null;
    }

    @Unique
    private boolean ae2t$canCraft(ItemRepo repo, IAEStack<?> aes) {
        if (repo == null || aes == null) return false;

        final IItemList<IAEStack<?>> list = Ae2ReflectClient.getList(repo);
        if (list == null) return false;
        final IAEStack<?> found = list.findPrecise(aes);
        return found != null && found.isCraftable();
    }

    @Unique
    private void ae2t$openCraftAmount(Class<? extends Item> o, AEBaseContainer c, IAEStack<?> aes) {
        for (ITerminal terminal : AE2ThingAPI.instance()
            .terminal()
            .getTerminalSet()) {
            if (terminal.getClasses()
                .contains(o)) {
                c.setTargetStack(aes);
                terminal.openCraftAmount();
                MinecraftForge.EVENT_BUS.post(new UpdateAmountTextEvent(aes.getStackSize()));
                return;
            }
        }

        c.setTargetStack(aes);
        AE2Thing.proxy.netHandler.sendToServer(new CPacketInventoryAction(InventoryAction.AUTO_CRAFT, 0, 0, aes));
    }
}
