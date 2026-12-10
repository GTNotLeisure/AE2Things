package com.asdflj.ae2thing.inventory.gui;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.asdflj.ae2thing.client.gui.container.AE2ThingPrimaryGui;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.mui2.Mui2Compat;
import com.asdflj.ae2thing.inventory.item.WirelessTerminal;

import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.api.parts.IPart;
import appeng.api.parts.PartItemStack;
import appeng.block.crafting.BlockCraftingUnit;
import appeng.container.AEBaseContainer;
import appeng.container.ContainerOpenContext;
import appeng.container.PrimaryGui;
import appeng.core.sync.GuiBridge;
import appeng.helpers.IPrimaryGuiIconProvider;

public final class GuiRestore {

    private GuiRestore() {}

    public static PrimaryGui capture(EntityPlayerMP player) {
        if (player == null) return null;

        final Container container = player.openContainer;
        PrimaryGui primary = switch (container) {
            case null -> AE2ThingPrimaryGui.close();
            case AEBaseContainer ae -> fromAEContainer(ae);
            case ContainerPlayer _ -> AE2ThingPrimaryGui.inventory(player);
            default -> resolveFallback(player, container);
        };

        return GuiRestoreState.wrap(player, primary);
    }

    public static PrimaryGui fromAEContainer(AEBaseContainer ae) {
        final ContainerOpenContext context = ae.getOpenContext();
        if (context == null) return AE2ThingPrimaryGui.close();

        if (ae.getTarget() instanceof WirelessTerminal terminal && terminal.getItemStack() != null) {
            return AE2ThingPrimaryGui.wireless(terminal.getItemStack());
        }

        final GuiBridge bridge = GuiBridge.getGuiByContainerClass(ae.getClass());
        if (bridge == null) return ae.createPrimaryGui();

        final ItemStack icon = iconForAE(ae, context);
        if (icon == null) return ae.createPrimaryGui();

        final PrimaryGui primary = new PrimaryGui(bridge, icon, context.getTile(), context.getSide());
        primary.setSlotIndex(ae.getTargetSlotIndex());
        return primary;
    }

    private static ItemStack iconForAE(AEBaseContainer ae, ContainerOpenContext context) {
        return switch(ae.getTarget()) {
            case IPrimaryGuiIconProvider provider when provider.getPrimaryGuiIcon() != null -> provider.getPrimaryGuiIcon();
            case IPart part when part.getItemStack(PartItemStack.Network) != null -> part.getItemStack(PartItemStack.Network);
            case IGuiItemObject item when item.getItemStack() != null -> item.getItemStack();
            case null, default -> {
                final TileEntity tile = context.getTile();
                if (tile != null) {
                    final Block block = tile.getBlockType();
                    if (block != null) {
                        int meta = tile.getBlockMetadata();
                        if (block instanceof BlockCraftingUnit) {
                            meta &= 3;
                        }
                        yield new ItemStack(block, 1, meta);
                    }
                }
                yield null;
            }
        };
    }

    private static PrimaryGui resolveFallback(EntityPlayerMP player, Container container) {
        PrimaryGui external = ExternalGuiSupport.create(player, container);
        if (external != null) return external;

        if (Mods.MODULAR_UI2.isModLoaded()) {
            PrimaryGui mui = Mui2Compat.createPrimary(player);
            if (mui != null) return mui;
        }

        PrimaryGui vanilla = VanillaGuiRestore.create(player, container, null);
        if (vanilla != null) return vanilla;

        return AE2ThingPrimaryGui.close();
    }
}
