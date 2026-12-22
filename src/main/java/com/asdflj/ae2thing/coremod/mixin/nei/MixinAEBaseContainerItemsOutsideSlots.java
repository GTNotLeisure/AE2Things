package com.asdflj.ae2thing.coremod.mixin.nei;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;

import com.asdflj.ae2thing.nei.terminal.TerminalCraftOverlay;
import com.asdflj.ae2thing.nei.terminal.TerminalStockCache;

import appeng.container.AEBaseContainer;
import codechicken.nei.ItemStackAmount;
import codechicken.nei.api.IItemsOutsideSlots;

@SuppressWarnings("UnusedMixin")
@Mixin(AEBaseContainer.class)
public abstract class MixinAEBaseContainerItemsOutsideSlots implements IItemsOutsideSlots {

    @Override
    public List<ItemStack> getItemsOutsideSlots() {
        // noinspection ConstantValue
        if (!(Minecraft.getMinecraft().currentScreen instanceof GuiContainer gui) || gui.inventorySlots != (Object) this
            || !TerminalCraftOverlay.isSupportedTerminal(gui)) {
            return Collections.emptyList();
        }

        final ItemStackAmount stock = TerminalStockCache.get(gui);
        return stock == null ? Collections.emptyList() : stock.values();
    }
}
