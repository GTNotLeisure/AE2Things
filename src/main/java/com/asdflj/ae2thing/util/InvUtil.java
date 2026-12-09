package com.asdflj.ae2thing.util;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.api.AE2ThingAPI;
import com.asdflj.ae2thing.api.WirelessObject;
import com.asdflj.ae2thing.common.AE2ThingConfig;
import com.asdflj.ae2thing.common.item.ItemPatternModifier;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.snl.YogIntegration;
import com.asdflj.ae2thing.inventory.AEStackItemInventory;
import com.asdflj.ae2thing.inventory.gui.PlayerInvType;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.exceptions.AppEngException;
import appeng.api.features.IWirelessTermHandler;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.core.AELog;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.Platform;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import it.unimi.dsi.fastutil.objects.ObjectIntPair;

public class InvUtil {

    // region Slot references

    public static IntList getSlotRefs(EntityPlayerMP player, Set<PlayerInvType> types) {
        IntList result = new IntArrayList();
        if (player == null || types == null || types.isEmpty()) {
            return result;
        }

        for (PlayerInvType type : PlayerInvType.values()) {
            if (!types.contains(type)) {
                continue;
            }

            int size = switch (type) {
                case PLAYER_INV -> player.inventory.mainInventory.length;

                case PLAYER_BAUBLES -> {
                    IInventory inventory = Mods.BAUBLES.isModLoaded() ? BaublesUtil.getBaublesInv(player) : null;

                    yield inventory == null ? 0 : inventory.getSizeInventory();
                }

                case YOG_STORAGE -> YogIntegration.isAvailable() ? YogIntegration.getStoredTerminalCount(player) : 0;
            };

            for (int slot = 0; slot < size; slot++) {
                result.add(PlayerInvType.encode(slot, type));
            }
        }

        return result;
    }

    public static ItemStack readSlotRef(EntityPlayer player, int x) {
        if (player == null) return null;
        if (x == PlayerInvType.NO_SLOT) return player.inventory.getCurrentItem();
        ObjectIntPair<PlayerInvType> decoded = PlayerInvType.decode(x);
        int slot = decoded.rightInt();
        if (slot < 0) return null;
        if (decoded.left() == PlayerInvType.PLAYER_BAUBLES) {
            if (!Mods.BAUBLES.isModLoaded()) return null;
            IInventory inv = BaublesUtil.getBaublesInv(player);
            return inv != null && slot < inv.getSizeInventory() ? inv.getStackInSlot(slot) : null;
        }
        if (decoded.left() == PlayerInvType.YOG_STORAGE) {
            return YogIntegration.isAvailable() ? YogIntegration.getStoredStack(player, slot) : null;
        }
        return slot < player.inventory.mainInventory.length ? player.inventory.getStackInSlot(slot) : null;
    }

    public static void writeSlotRef(EntityPlayer player, int x, ItemStack stack) {
        if (player == null) return;
        if (x == PlayerInvType.NO_SLOT) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
            return;
        }
        ObjectIntPair<PlayerInvType> decoded = PlayerInvType.decode(x);
        int slot = decoded.rightInt();
        if (slot < 0) return;
        if (decoded.left() == PlayerInvType.PLAYER_BAUBLES) {
            if (!Mods.BAUBLES.isModLoaded()) return;
            IInventory inv = BaublesUtil.getBaublesInv(player);
            if (inv == null || slot >= inv.getSizeInventory()) return;
            inv.setInventorySlotContents(slot, stack);
            inv.markDirty();
            return;
        }
        if (decoded.left() == PlayerInvType.YOG_STORAGE) {
            if (!YogIntegration.isAvailable()) return;
            if (!YogIntegration.setStoredStack(player, slot, stack)) {
                AELog.warn(
                    "Yog storage slot %s no longer holds the terminal that is being saved, skipping NBT write-back",
                    slot);
            }
            return;
        }
        if (slot < player.inventory.mainInventory.length) {
            player.inventory.setInventorySlotContents(slot, stack);
        }
    }

    // endregion
    // region Inventory lookup

    public static IntList getBackpackSlot(EntityPlayer player) {
        IntList result = new IntArrayList();
        for (int x = 0; x < player.inventory.mainInventory.length; x++) {
            ItemStack item = player.inventory.mainInventory[x];
            if (item == null || item.getItem() == null) continue;
            if (AE2ThingAPI.instance()
                .isBackpackItem(item)) {
                result.add(x);
            }
        }
        return result;
    }

    public static int findEquippableTerminal(EntityPlayer player, ItemStack is, Predicate<Item> condition) {
        IntObjectPair<ItemStack> found = scanItem(player, PlayerInvType.PLAYER_INV, is, condition);
        if (found != null) return found.leftInt();
        if (!AE2ThingConfig.terminalBaubles) return PlayerInvType.NO_SLOT;
        found = scanItem(player, PlayerInvType.PLAYER_BAUBLES, is, condition);
        return found != null ? found.leftInt() : PlayerInvType.NO_SLOT;
    }

    public static int findPatternModifier(EntityPlayer player) {
        IntObjectPair<ItemStack> found = scanItem(
            player,
            PlayerInvType.PLAYER_INV,
            null,
            item -> item instanceof ItemPatternModifier);
        return found != null ? found.leftInt() : PlayerInvType.NO_SLOT;
    }

    private static IntObjectPair<ItemStack> scanItem(EntityPlayer player, PlayerInvType type, ItemStack stack,
        Predicate<Item> condition) {
        if (type == PlayerInvType.PLAYER_BAUBLES && !Mods.BAUBLES.isModLoaded()) return null;
        int size = player.inventory.mainInventory.length;
        IntFunction<ItemStack> accessor = i -> player.inventory.getStackInSlot(i);
        if (type == PlayerInvType.PLAYER_BAUBLES) {
            final IInventory baubles = BaublesUtil.getBaublesInv(player);
            if (baubles == null) return null;
            size = baubles.getSizeInventory();
            accessor = baubles::getStackInSlot;
        }

        int fallbackSlot = PlayerInvType.NO_SLOT;
        ItemStack fallback = null;
        for (int i = 0; i < size; i++) {
            ItemStack item = accessor.apply(i);
            if (item == null || !(condition.test(item.getItem()))) continue;
            if (stack != null && Platform.isSameItemPrecise(item, stack)) {
                return new IntObjectImmutablePair<>(PlayerInvType.encode(i, type), item);
            }
            if (fallback == null) {
                fallbackSlot = i;
                fallback = item;
            }
        }
        return fallback == null ? null
            : new IntObjectImmutablePair<>(PlayerInvType.encode(fallbackSlot, type), fallback);
    }

    // endregion
    // region Inventory contents

    public static int getMainSlotMissingCount(EntityPlayer player, ItemStack target, int slot) {
        if (player == null || target == null
            || target.getItem() == null
            || slot < 0
            || slot >= player.inventory.mainInventory.length) {
            return 0;
        }

        ItemStack destination = player.inventory.getStackInSlot(slot);

        if (destination != null && !Util.sameStackType(destination, target)) {
            return 0;
        }

        int maxSize = Math.min(target.getMaxStackSize(), player.inventory.getInventoryStackLimit());

        int currentSize = destination == null ? 0 : destination.stackSize;
        return Math.max(0, maxSize - currentSize);
    }

    public static int refillMainSlotFromInv(EntityPlayer player, ItemStack target, int slot) {
        int remaining = InvUtil.getMainSlotMissingCount(player, target, slot);
        if (remaining <= 0) {
            return 0;
        }

        int moved = 0;

        for (int sourceSlot = 0; sourceSlot < player.inventory.mainInventory.length && remaining > 0; sourceSlot++) {

            if (sourceSlot == slot) {
                continue;
            }

            ItemStack source = player.inventory.getStackInSlot(sourceSlot);

            if (source == null || source.stackSize <= 0 || !Util.sameStackType(source, target)) {
                continue;
            }

            int amount = Math.min(remaining, source.stackSize);
            ItemStack taken = player.inventory.decrStackSize(sourceSlot, amount);

            if (taken == null || taken.stackSize <= 0) {
                continue;
            }

            ItemStack destination = player.inventory.getStackInSlot(slot);

            if (destination == null) {
                player.inventory.setInventorySlotContents(slot, taken);
            } else {
                destination.stackSize += taken.stackSize;
            }

            moved += taken.stackSize;
            remaining -= taken.stackSize;
        }

        return moved;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean canStoreInPlayerInv(EntityPlayer player, ItemStack stack, int excludeSlot) {
        if (player == null || stack == null || stack.stackSize <= 0) {
            return false;
        }

        final int limit = player.inventory.getInventoryStackLimit();
        int remaining = stack.stackSize;

        for (int i = 0; i < player.inventory.mainInventory.length && remaining > 0; i++) {
            if (i == excludeSlot) {
                continue;
            }

            ItemStack slot = player.inventory.getStackInSlot(i);

            if (slot == null) {
                remaining -= Math.min(remaining, Math.min(stack.getMaxStackSize(), limit));
            } else if (Util.sameStackType(slot, stack)) {
                int space = Math.min(slot.getMaxStackSize(), limit) - slot.stackSize;
                if (space > 0) {
                    remaining -= Math.min(remaining, space);
                }
            }
        }

        return remaining <= 0;
    }

    public static boolean storeInPlayerInv(EntityPlayer player, ItemStack stack, int excludeSlot) {
        if (player == null || stack == null || stack.stackSize <= 0) {
            return true;
        }

        final int limit = player.inventory.getInventoryStackLimit();

        for (int i = 0; i < player.inventory.mainInventory.length && stack.stackSize > 0; i++) {
            if (i == excludeSlot) {
                continue;
            }

            ItemStack slot = player.inventory.getStackInSlot(i);

            if (!Util.sameStackType(slot, stack)) {
                continue;
            }

            int space = Math.min(slot.getMaxStackSize(), limit) - slot.stackSize;
            if (space <= 0) {
                continue;
            }

            int amount = Math.min(space, stack.stackSize);
            slot.stackSize += amount;
            stack.stackSize -= amount;
        }

        for (int i = 0; i < player.inventory.mainInventory.length && stack.stackSize > 0; i++) {
            if (i == excludeSlot || player.inventory.getStackInSlot(i) != null) {
                continue;
            }

            int amount = Math.min(stack.stackSize, Math.min(stack.getMaxStackSize(), limit));
            player.inventory.setInventorySlotContents(i, stack.splitStack(amount));
        }

        player.inventory.markDirty();
        return stack.stackSize <= 0;
    }

    public static void extractItemFromME(EntityPlayerMP player, IAEItemStack requestItem, int slot, int limit) {
        ItemStack expected = requestItem.getItemStack();
        limit = Math.min(limit, getMainSlotMissingCount(player, expected, slot));
        if (limit <= 0) return;
        int remaining = limit;

        for (int sourceSlot : getSlotRefs(
            player,
            EnumSet.of(PlayerInvType.PLAYER_INV, PlayerInvType.PLAYER_BAUBLES, PlayerInvType.YOG_STORAGE))) {
            if (remaining <= 0) break;

            try {
                ItemStack terminal = readSlotRef(player, sourceSlot);
                if (terminal == null || terminal.getItem() == null) continue;

                IWirelessTermHandler handler = AEApi.instance()
                    .registries()
                    .wireless()
                    .getWirelessTerminalHandler(terminal);
                if (handler == null) continue;

                WirelessObject object = new WirelessObject(terminal, player.worldObj, sourceSlot, 0, 0, player);
                IAEItemStack request = requestItem.copy();
                request.setStackSize(remaining);
                IAEItemStack extracted = object.getItemInventory()
                    .extractItems(request, Actionable.MODULATE, object.getSource());
                if (extracted == null || extracted.getStackSize() <= 0) continue;

                ItemStack received = extracted.getItemStack();
                ItemStack destination = player.inventory.getStackInSlot(slot);
                if (destination == null) {
                    player.inventory.setInventorySlotContents(slot, received);
                } else {
                    destination.stackSize += received.stackSize;
                }

                remaining -= received.stackSize;
            } catch (AppEngException e) {
                AELog.debug("[AE2Thing] pick-block: terminal slot %s unavailable: %s", sourceSlot, e.getMessage());
            } catch (Exception e) {
                AELog.warn("[AE2Thing] pick-block: failed at terminal slot %s", sourceSlot);
                AELog.error(e);
            }
        }

        if (remaining >= limit) {
            AELog.debug("AE2Things pick-block: no items extracted into hotbar slot %s", slot);
        }
    }

    public static void clearAEInv(AEStackItemInventory inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            inv.putAEStackInSlot(i, null);
        }
    }

    public static void clearAEInv(AppEngInternalInventory inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            inv.setInventorySlotContents(i, null);
        }
    }

    public static void putCompact(AEStackItemInventory inventory, IAEStack<?>[] stacks) {
        int index = 0;
        for (IAEStack<?> stack : stacks) {
            if (stack != null) {
                inventory.putAEStackInSlot(index++, stack.copy());
            }
        }
    }

    // endregion
}
