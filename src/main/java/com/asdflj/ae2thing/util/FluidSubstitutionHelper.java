package com.asdflj.ae2thing.util;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.asdflj.ae2thing.inventory.IFluidSubstitutionPatternTerminal;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.parts.IPatternTerminal;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.container.ContainerNull;
import appeng.tile.inventory.IAEStackInventory;
import appeng.util.Platform;
import appeng.util.item.AEFluidStack;
import appeng.util.item.AEItemStack;

public final class FluidSubstitutionHelper {

    public static final String NBT_KEY = "substituteFluids";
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
        if (tag == null || !tag.hasKey(NBT_KEY, NBT.TAG_BYTE)) {
            return defaultValue;
        }
        return isEnabled(tag);
    }

    public static boolean isEnabled(NBTTagCompound tag) {
        return tag != null && tag.getBoolean(NBT_KEY);
    }

    public static boolean isCraftingPattern(NBTTagCompound tag) {
        return tag != null && tag.getBoolean("crafting");
    }

    public static boolean isFluidSubstitutionEnabled(IPatternTerminal terminal) {
        return terminal instanceof IFluidSubstitutionPatternTerminal capability
            && capability.ae2t$isFluidSubstitution();
    }

    public static boolean isFluidSubstitutionEnabled(ICraftingPatternDetails pattern) {
        return pattern instanceof IFluidSubstitutionPatternDetails details && details.ae2t$canSubstituteFluids();
    }

    public static IAEFluidStack getFluidSubstitute(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return null;
        final Item item = stack.getItem();
        if (item == null || !item.hasContainerItem(stack)) return null;

        final ItemStack unit = stack.copy();
        unit.stackSize = 1;
        final FluidStack fluid = getFluidContent(unit);
        if (fluid == null) return null;
        final ItemStack remainder = item.getContainerItem(unit.copy());
        if (remainder == null) return null;
        long amount = fluid.amount;
        final FluidStack remainderFluid = getFluidContent(remainder);
        if (remainderFluid != null) {
            if (!fluid.isFluidEqual(remainderFluid)) return null;
            amount -= remainderFluid.amount;
        }
        if (amount <= 0) return null;
        amount *= stack.stackSize;
        final IAEFluidStack result = AEFluidStack.create(fluid.copy());
        if (result == null) return null;
        result.setStackSize(amount);
        return result;
    }

    private static FluidStack getFluidContent(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || stack.getItem() == null) return null;
        FluidStack fluid = FluidContainerRegistry.getFluidForFilledItem(stack);
        if (fluid == null && stack.getItem() instanceof IFluidContainerItem containerItem) {
            fluid = containerItem.getFluid(stack.copy());
        }
        if (fluid == null || fluid.getFluid() == null || fluid.amount <= 0) return null;
        return fluid;
    }

    public static IAEFluidStack getFluidFromPlaceholder(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        final IAEStack<?> converted = Platform.convertStackPacket(stack);
        if (converted instanceof IAEFluidStack fluid && fluid.getStackSize() > 0) {
            return fluid;
        }
        return null;
    }

    public static ItemStack resolveFluidContainerFromPattern(IPatternTerminal terminal, int slot, IAEFluidStack fluid) {
        if (terminal != null && fluid != null) {
            final IInventory patternInventory = terminal.getInventoryByName("pattern");
            if (patternInventory != null) {
                final ItemStack pattern = patternInventory.getStackInSlot(1);
                if (IPatternTerminal.isEncodedPattern(pattern) && pattern.getTagCompound() != null) {
                    final NBTTagList inputs = pattern.getTagCompound()
                        .getTagList("in", 10);
                    if (slot >= 0 && slot < inputs.tagCount()) {
                        final IAEStack<?> decoded = IAEStack.fromNBTGeneric(inputs.getCompoundTagAt(slot));
                        if (decoded instanceof IAEItemStack item) {
                            final ItemStack candidate = item.getItemStack();
                            final IAEFluidStack candidateFluid = getFluidSubstitute(candidate);
                            if (candidateFluid != null && candidateFluid.isSameType(fluid)
                                && candidateFluid.getStackSize() == fluid.getStackSize()) {
                                return candidate;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public static void restoreOriginalContainers(IPatternTerminal terminal, IAEStackInventory inventory) {
        if (terminal == null || inventory == null) return;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            final IAEStack<?> stack = inventory.getAEStackInSlot(slot);
            if (!(stack instanceof IAEFluidStack fluid)) continue;
            final ItemStack container = resolveFluidContainerFromPattern(terminal, slot, fluid);
            if (container != null) {
                inventory.putAEStackInSlot(slot, AEItemStack.create(container));
            }
        }
    }

    public static InventoryCrafting normalizeCraftingInput(ICraftingPatternDetails patternDetails,
        InventoryCrafting table) {
        if (!(patternDetails instanceof IFluidSubstitutionPatternDetails details)
            || !details.ae2t$hasFluidSubstitutionInputs()) {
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
            final ItemStack original = details.ae2t$getOriginalFluidContainer(slot);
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
