package com.asdflj.ae2thing.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Keyboard;

import com.asdflj.ae2thing.client.gui.container.slot.IPhantomSlotAcceptance;
import com.asdflj.ae2thing.client.localization.ButtonTooltips;
import com.asdflj.ae2thing.client.pin.PinHand;
import com.asdflj.ae2thing.client.pin.ScrollingPlayerPinSlot;
import com.asdflj.ae2thing.common.AE2ThingConfig;
import com.asdflj.ae2thing.common.ModernContainerPickup;
import com.asdflj.ae2thing.util.Util;

import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IAEStackType;
import appeng.client.gui.slots.VirtualMEMonitorableSlot;
import appeng.client.gui.slots.VirtualMEPhantomSlot;
import appeng.client.gui.slots.VirtualMEPinSlot;
import appeng.client.gui.slots.VirtualMESlot;
import appeng.helpers.MonitorableAction;
import appeng.util.item.AEItemStackType;

public final class ModernContainerInteraction {

    private ModernContainerInteraction() {}

    @Nullable
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static MonitorableAction resolveAction(@Nullable IAEStack<?> hovered, @Nullable ItemStack hand,
        int mouseBtn) {
        if (!AE2ThingConfig.modernInteraction) return null;
        if (hand == null) return null;
        if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) return null;
        final boolean all = GuiScreen.isShiftKeyDown();
        hovered = Util.toPatternStack(hovered);

        switch (mouseBtn) {
            case 0 -> {
                if (hovered == null || hovered.getStackSize() <= 0) return null;
                final IAEStackType type = hovered.getStackType();
                if (type == null || !type.isContainerItemForType(hand)) return null;
                if (type.fillContainer(hand.copy(), hovered)
                    .rightLong() <= 0) return null;
                return all ? MonitorableAction.FILL_CONTAINERS : MonitorableAction.FILL_SINGLE_CONTAINER;
            }
            case 1 -> {
                if (Util.fromContainerItem(hand) == null) return null;
                return all ? MonitorableAction.DRAIN_CONTAINERS : MonitorableAction.DRAIN_SINGLE_CONTAINER;
            }
            default -> {
                return null;
            }
        }
    }

    @Contract("null, _, _ -> false")
    public static boolean shouldFillFromNetwork(@Nullable IAEStack<?> hovered, @Nullable ItemStack hand, int mouseBtn) {
        hovered = Util.toPatternStack(hovered);
        if (!AE2ThingConfig.modernInteraction) return false;
        if (mouseBtn != 0 || hand != null) return false;
        if (hovered == null || hovered.getStackSize() <= 0) return false;
        if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) return false;
        return ModernContainerPickup.isSupported(hovered);
    }

    public static void addPinTooltip(List<String> lines, ItemStack hand, ButtonTooltips action) {
        if (hand == null || action == null) {
            return;
        }

        addTooltip(lines, hand, Util.fromContainerItem(hand), action);
    }

    public static boolean addContainerTooltip(List<String> lines, VirtualMESlot slot, @Nullable IAEStack<?> hovered,
        @Nullable ItemStack hand) {
        if (slot == null || hand == null) {
            return false;
        }

        if (slot instanceof VirtualMEPhantomSlot phantomSlot) {
            return addMarkTooltip(lines, hand, phantomSlot);
        }

        if (slot instanceof VirtualMEPinSlot
            || slot instanceof ScrollingPlayerPinSlot scrolling && scrolling.asPinSlot() != null) {
            return addMarkTooltip(lines, hand, null);
        }

        return addNetworkTooltip(lines, hovered, hand);
    }

    private static void addTooltip(List<String> lines, ItemStack hand, @Nullable IAEStack<?> contained,
        ButtonTooltips action) {
        final IAEStack<?> item = Util.toPatternStack(hand);
        if (item != null) {
            lines.add(
                action.getLocal(
                    EnumChatFormatting.DARK_GRAY,
                    ButtonTooltips.left_click.getLocal(),
                    EnumChatFormatting.GRAY + item.getDisplayName() + EnumChatFormatting.DARK_GRAY));
        }

        if (contained != null) {
            lines.add(
                action.getLocal(
                    EnumChatFormatting.DARK_GRAY,
                    ButtonTooltips.right_click.getLocal(),
                    EnumChatFormatting.GRAY + contained.getDisplayName() + EnumChatFormatting.DARK_GRAY));
        }
    }

    private static boolean addNetworkTooltip(List<String> lines, @Nullable IAEStack<?> hovered, ItemStack hand) {
        final IAEStack<?> normalized = Util.toPatternStack(hovered);
        final IAEStack<?> contained = Util.fromContainerItem(hand);
        boolean added = false;

        if (normalized != null && resolveAction(normalized, hand, 0) != null) {
            addActionLine(lines, ButtonTooltips.store_action, ButtonTooltips.left_click, normalized.getDisplayName());
            added = true;
        } else if (contained != null) {
            final IAEStack<?> item = Util.toPatternStack(hand);
            if (item != null) {
                addActionLine(lines, ButtonTooltips.store_action, ButtonTooltips.left_click, item.getDisplayName());
                added = true;
            }
        }

        if (contained != null) {
            addActionLine(lines, ButtonTooltips.store_action, ButtonTooltips.right_click, contained.getDisplayName());
            added = true;
        }

        return added;
    }

    private static boolean addMarkTooltip(List<String> lines, ItemStack hand,
        @Nullable VirtualMEPhantomSlot phantomSlot) {
        final IAEStack<?> contained = Util.fromContainerItem(hand);
        if (contained == null) {
            return false;
        }

        final IPhantomSlotAcceptance acceptance = phantomSlot instanceof IPhantomSlotAcceptance value ? value : null;
        boolean added = false;

        final IAEStack<?> item = Util.toPatternStack(hand);
        if (item != null && (acceptance == null || acceptance.ae2t$accepts(AEItemStackType.ITEM_STACK_TYPE, 0))) {
            addActionLine(lines, ButtonTooltips.mark_action, ButtonTooltips.left_click, item.getDisplayName());
            added = true;
        }

        if (acceptance == null || acceptance.ae2t$accepts(contained.getStackType(), 1)) {
            addActionLine(lines, ButtonTooltips.mark_action, ButtonTooltips.right_click, contained.getDisplayName());
            added = true;
        }

        return added;
    }

    private static void addActionLine(List<String> lines, ButtonTooltips action, ButtonTooltips click,
        String displayName) {
        lines.add(
            action.getLocal(
                EnumChatFormatting.DARK_GRAY,
                click.getLocal(),
                EnumChatFormatting.GRAY + displayName + EnumChatFormatting.DARK_GRAY));
    }

    @Nullable
    public static ItemStack tooltipHand() {
        if (Minecraft.getMinecraft().thePlayer == null) {
            return null;
        }

        final PinHand hand = PinHand.read();
        return hand.real() != null ? hand.real() : hand.ghost();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean shouldReplaceEntryTooltip(@Nullable VirtualMESlot slot) {
        if (!AE2ThingConfig.modernInteraction || slot == null) {
            return false;
        }

        if (!(slot instanceof VirtualMEMonitorableSlot) && !(slot instanceof VirtualMEPhantomSlot)) {
            return false;
        }

        final List<String> lines = new ArrayList<>();
        return addContainerTooltip(lines, slot, slot.getAEStack(), tooltipHand()) && !lines.isEmpty();
    }

    public static boolean shouldUseModernPhantomAction(VirtualMEPhantomSlot slot, @Nullable ItemStack hand,
        int mouseButton) {
        if (!AE2ThingConfig.modernInteraction) {
            return false;
        }

        if (hand == null || mouseButton != 1) {
            return false;
        }

        if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) {
            return false;
        }

        final IAEStack<?> contained = Util.fromContainerItem(hand);
        return contained != null && slot instanceof IPhantomSlotAcceptance acceptance
            && acceptance.ae2t$accepts(contained.getStackType(), 1);
    }
}
