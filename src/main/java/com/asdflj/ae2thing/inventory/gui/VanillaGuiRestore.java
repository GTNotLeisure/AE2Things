package com.asdflj.ae2thing.inventory.gui;

import java.util.function.Consumer;

import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerDispenser;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;

import com.asdflj.ae2thing.client.gui.container.AE2ThingPrimaryGui;
import com.asdflj.ae2thing.util.Util;

import appeng.container.PrimaryGui;

public final class VanillaGuiRestore {

    private VanillaGuiRestore() {}

    public static PrimaryGui create(EntityPlayerMP player, Container container, ItemStack icon) {
        final Consumer<EntityPlayer> opener = opener(container);
        if (opener == null) return null;

        final ItemStack primaryIcon = icon != null ? icon : icon(container);
        final SavedInputs saved = SavedInputs.capture(container);
        if (player != null && saved != null) {
            GuiRestoreState.setAbort(player, saved::giveToPlayer);
        }
        return AE2ThingPrimaryGui.custom(primaryIcon, playerEntity -> {
            if (!(playerEntity instanceof EntityPlayerMP mp)) return;

            boolean canInteract;
            try {
                canInteract = container instanceof ContainerMerchant || container.canInteractWith(mp);
            } catch (Exception e) {
                canInteract = false;
            }
            if (!canInteract) {
                if (saved != null) saved.giveToPlayer(mp);
                return;
            }

            try {
                opener.accept(mp);
            } catch (Exception e) {
                if (saved != null) saved.giveToPlayer(mp);
                return;
            }

            if (saved != null && !saved.restore(mp.openContainer)) {
                saved.giveToPlayer(mp);
            }
            mp.openContainer.detectAndSendChanges();
        });
    }

    private static Consumer<EntityPlayer> opener(Container container) {
        return switch(container) {
            case ContainerChest chest -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.displayGUIChest(chest.getLowerChestInventory());
            };
            case ContainerFurnace _ when slotInventory(container) instanceof TileEntityFurnace furnace -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.func_146101_a(furnace);
            };
            case ContainerDispenser _ when slotInventory(container) instanceof TileEntityDispenser dispenser -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.func_146102_a(dispenser);
            };
            case ContainerHopper _ when slotInventory(container) instanceof TileEntityHopper hopper -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.func_146093_a(hopper);
            };
            case ContainerHopper _ when slotInventory(container) instanceof EntityMinecartHopper hopper -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.displayGUIHopperMinecart(hopper);
            };
            case ContainerBrewingStand _ when slotInventory(container) instanceof TileEntityBrewingStand brewingStand -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.func_146098_a(brewingStand);
            };
            case ContainerBeacon beacon when beacon.tileBeacon != null -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.func_146104_a(beacon.tileBeacon);
            };
            case ContainerWorkbench workbench -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.displayGUIWorkbench(workbench.posX, workbench.posY, workbench.posZ);
            };
            case ContainerEnchantment enchantment -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.displayGUIEnchantment(enchantment.posX, enchantment.posY, enchantment.posZ, null);
            };
            case ContainerRepair repair -> player -> {
                if (player instanceof EntityPlayerMP mp) mp.displayGUIAnvil(repair.field_82861_i, repair.field_82858_j, repair.field_82859_k);
            };
            case ContainerMerchant merchant -> player -> {
                if (player instanceof EntityPlayerMP mp && merchant.theMerchant != null) {
                    merchant.theMerchant.setCustomer(mp);
                    mp.displayGUIMerchant(merchant.theMerchant, null);
                }
            };
            default -> null;
        };
    }

    private static IInventory slotInventory(Container container) {
        return container.inventorySlots.isEmpty() ? null : container.getSlot(0).inventory;
    }

    private static ItemStack icon(Container container) {
        return switch (container) {
            case ContainerChest chest -> new ItemStack(
                chest.getLowerChestInventory() instanceof InventoryEnderChest ? Blocks.ender_chest : Blocks.chest);
            case ContainerFurnace _ -> new ItemStack(Blocks.furnace);
            case ContainerDispenser _ -> new ItemStack(
                slotInventory(container) instanceof TileEntityDropper ? Blocks.dropper : Blocks.dispenser);
            case ContainerHopper _ ->
                slotInventory(container) instanceof EntityMinecartHopper ? new ItemStack(Items.hopper_minecart)
                    : new ItemStack(Blocks.hopper);
            case ContainerBrewingStand _ -> new ItemStack(Items.brewing_stand);
            case ContainerBeacon _ -> new ItemStack(Blocks.beacon);
            case ContainerWorkbench _ -> new ItemStack(Blocks.crafting_table);
            case ContainerEnchantment _ -> new ItemStack(Blocks.enchanting_table);
            case ContainerRepair _ -> new ItemStack(Blocks.anvil);
            case ContainerMerchant _ -> Util.villagerHead();
            default -> null;
        };
    }

    private record SavedInputs(int kind, ItemStack[] items) {

        private static final int WORKBENCH = 1;
        private static final int ENCHANTMENT = 2;
        private static final int REPAIR = 3;
        private static final int MERCHANT = 4;

        private static SavedInputs capture(Container container) {
            if (container instanceof ContainerWorkbench workbench) {
                final InventoryCrafting matrix = workbench.craftMatrix;
                final ItemStack[] items = new ItemStack[matrix.getSizeInventory()];
                for (int i = 0; i < items.length; i++) {
                    items[i] = copy(matrix.getStackInSlot(i));
                    matrix.setInventorySlotContents(i, null);
                }
                return new SavedInputs(WORKBENCH, items);
            }

            if (container instanceof ContainerEnchantment enchantment) {
                final IInventory table = enchantment.tableInventory;
                final ItemStack item = copy(table.getStackInSlot(0));
                table.setInventorySlotContents(0, null);
                return new SavedInputs(ENCHANTMENT, new ItemStack[] { item });
            }

            if (container instanceof ContainerRepair repair) {
                final ItemStack[] items = new ItemStack[2];
                for (int i = 0; i < items.length; i++) {
                    final IInventory inventory = repair.getSlot(i).inventory;
                    items[i] = copy(inventory.getStackInSlot(i));
                    inventory.setInventorySlotContents(i, null);
                }
                return new SavedInputs(REPAIR, items);
            }

            if (container instanceof ContainerMerchant merchant) {
                final InventoryMerchant inv = merchant.getMerchantInventory();
                final ItemStack[] items = new ItemStack[2];

                for (int i = 0; i < items.length; i++) {
                    items[i] = copy(inv.getStackInSlot(i));
                    inv.setInventorySlotContents(i, null);
                }

                return new SavedInputs(MERCHANT, items);
            }

            return null;
        }

        private boolean restore(Container container) {
            if (this.kind == WORKBENCH && container instanceof ContainerWorkbench workbench) {
                for (int i = 0; i < this.items.length; i++) {
                    workbench.craftMatrix.setInventorySlotContents(i, this.items[i]);
                }
                return true;
            }

            if (this.kind == ENCHANTMENT && container instanceof ContainerEnchantment enchantment) {
                enchantment.tableInventory.setInventorySlotContents(0, this.items[0]);
                return true;
            }

            if (this.kind == REPAIR && container instanceof ContainerRepair repair) {
                for (int i = 0; i < this.items.length; i++) {
                    repair.getSlot(i).inventory.setInventorySlotContents(i, this.items[i]);
                }
                return true;
            }

            if (this.kind == MERCHANT && container instanceof ContainerMerchant merchant) {
                final InventoryMerchant inv = merchant.getMerchantInventory();
                for (int i = 0; i < this.items.length; i++) {
                    inv.setInventorySlotContents(i, this.items[i]);
                }
                return true;
            }

            return false;
        }

        private void giveToPlayer(EntityPlayerMP player) {
            for (ItemStack item : this.items) {
                if (item == null) continue;
                if (!player.inventory.addItemStackToInventory(item)) {
                    player.dropPlayerItemWithRandomChoice(item, false);
                }
            }
            player.inventory.markDirty();
        }

        private static ItemStack copy(ItemStack stack) {
            return stack == null ? null : stack.copy();
        }
    }
}
