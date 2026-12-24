package com.asdflj.ae2thing.util;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.asdflj.ae2thing.inventory.IFluidSubstitutionPatternTerminal;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.parts.IPatternTerminal;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEStack;
import appeng.container.ContainerNull;
import appeng.util.Platform;
import appeng.util.item.AEFluidStack;

public final class FluidSubstitutionHelper {

    public static final String NBT_KEY = "substituteFluids";
    public static final String LEGACY_NBT_KEY = "canSubstituteFluids";
    private static final ThreadLocal<Boolean> PENDING_ENCODING = new ThreadLocal<>();

    private FluidSubstitutionHelper() {}

    public static void beginEncoding(boolean enabled) {
        PENDING_ENCODING.set(enabled);
    }

    public static Boolean takePendingEncoding() {
        final Boolean result = PENDING_ENCODING.get();
        PENDING_ENCODING.remove();
        return result;
    }

    public static boolean readEnabled(NBTTagCompound tag, boolean defaultValue) {
        if (tag == null || !tag.hasKey(NBT_KEY, NBT.TAG_BYTE) && !tag.hasKey(LEGACY_NBT_KEY, NBT.TAG_BYTE)) {
            return defaultValue;
        }
        return isEnabled(tag);
    }

    public static boolean isEnabled(NBTTagCompound tag) {
        return tag != null && (tag.getBoolean(NBT_KEY) || tag.getBoolean(LEGACY_NBT_KEY));
    }

    public static boolean isFluidSubstitutionEnabled(IPatternTerminal terminal) {
        return terminal instanceof IFluidSubstitutionPatternTerminal capability && capability.isFluidSubstitution();
    }

    public static boolean isFluidSubstitutionEnabled(ICraftingPatternDetails pattern) {
        return pattern instanceof IFluidSubstitutionPatternDetails details && details.canSubstituteFluids();
    }

    public static IAEFluidStack getFluidSubstitute(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return null;
        final Item item = stack.getItem();
        if (item == null || !item.hasContainerItem(stack)) return null;

        final ItemStack remainder = item.getContainerItem(stack.copy());
        if (remainder == null || remainder.getItem() != Items.bucket
            || remainder.getItemDamage() != 0
            || remainder.stackSize != 1) {
            return null;
        }

        FluidStack fluid = FluidContainerRegistry.getFluidForFilledItem(stack);
        if (fluid == null && item instanceof IFluidContainerItem containerItem) {
            fluid = containerItem.getFluid(stack.copy());
        }
        if (fluid == null || fluid.getFluid() == null || fluid.amount <= 0) return null;

        final long amount = fluid.amount;
        if (amount <= 0) return null;
        final IAEFluidStack result = AEFluidStack.create(fluid.copy());
        if (result == null) return null;
        result.setStackSize(amount);
        return result;
    }

    public static IAEFluidStack getFluidFromPlaceholder(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        final IAEStack<?> converted = Platform.convertStackPacket(stack);
        if (converted instanceof IAEFluidStack fluid && fluid.getStackSize() > 0) {
            return fluid;
        }
        return null;
    }

    public static InventoryCrafting normalizeCraftingInput(ICraftingPatternDetails patternDetails,
        InventoryCrafting table) {
        if (!(patternDetails instanceof IFluidSubstitutionPatternDetails details)
            || !details.hasFluidSubstitutionInputs()) {
            return table;
        }
        final int width = table.inventoryWidth;
        if (width <= 0 || table.getSizeInventory() % width != 0) return table;
        final InventoryCrafting normalized = new InventoryCrafting(
            new ContainerNull(),
            width,
            table.getSizeInventory() / width);
        boolean changed = false;
        for (int slot = 0; slot < normalized.getSizeInventory(); slot++) {
            final ItemStack original = details.getOriginalFluidContainer(slot);
            if (original != null) {
                normalized.setInventorySlotContents(slot, original.copy());
                changed = true;
                continue;
            }
            final ItemStack stack = table.getStackInSlot(slot);
            if (stack != null) {
                normalized.setInventorySlotContents(slot, stack.copy());
            }
        }
        return changed ? normalized : table;
    }
}
