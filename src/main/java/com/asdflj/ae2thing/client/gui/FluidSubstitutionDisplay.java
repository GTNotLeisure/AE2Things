package com.asdflj.ae2thing.client.gui;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionContainer;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.storage.StorageName;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.client.gui.implementations.GuiPatternTerm;
import appeng.client.gui.slots.VirtualMEPhantomSlot;
import appeng.client.gui.slots.VirtualMESlot;
import appeng.container.implementations.ContainerPatternTerm;

public final class FluidSubstitutionDisplay {

    private static final Map<VirtualMESlot, CachedView> CACHE = new WeakHashMap<>();

    private FluidSubstitutionDisplay() {}

    public static IAEStack<?> getView(VirtualMESlot slot) {
        if (slot == null) return null;
        final IAEStack<?> actual = slot.getAEStack();
        if (!(actual instanceof IAEItemStack item)) return actual;
        if (!(slot instanceof VirtualMEPhantomSlot phantom) || phantom.getStorageName() != StorageName.CRAFTING_INPUT)
            return actual;
        final Minecraft mc = Minecraft.getMinecraft();
        if (!(mc.currentScreen instanceof GuiPatternTerm gui)) return actual;
        if (!(gui.inventorySlots instanceof ContainerPatternTerm container)) return actual;
        if (!container.isCraftingMode() || !(container instanceof IFluidSubstitutionContainer fluidContainer)
            || !fluidContainer.isFluidSubstitutionEnabled()) return actual;
        final int itemHash = item.hashCode();
        final long stackSize = item.getStackSize();
        final CachedView cached = CACHE.get(slot);
        if (cached != null && cached.itemHash == itemHash && cached.stackSize == stackSize) {
            return cached.fluid == null ? actual : cached.fluid;
        }
        final ItemStack stack = item.getItemStack();
        final IAEFluidStack fluid = FluidSubstitutionHelper.getFluidSubstitute(stack);
        CACHE.put(slot, new CachedView(itemHash, stackSize, fluid));
        return fluid != null ? fluid : actual;
    }

    private record CachedView(int itemHash, long stackSize, IAEFluidStack fluid) {}
}
