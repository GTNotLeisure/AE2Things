package com.asdflj.ae2thing.inventory.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import com.asdflj.ae2thing.client.gui.container.AE2ThingPrimaryGui;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.enderio.EIOGuiSupport;
import com.asdflj.ae2thing.integration.forestry.ForestryGuiSupport;
import com.asdflj.ae2thing.integration.thaumcraft.ThaumcraftGuiSupport;
import com.asdflj.ae2thing.integration.thaumicenergistics.ThaumicEnergisticsGuiSupport;
import com.asdflj.ae2thing.integration.tinkers.TinkersGuiSupport;

import appeng.container.PrimaryGui;

public final class ExternalGuiSupport {

    public interface Support {

        PrimaryGui create(EntityPlayerMP player, Container container);
    }

    private static final List<Entry> BUILDER = new ArrayList<>();
    private static volatile List<Entry> supports = Collections.emptyList();
    private static volatile boolean registered;

    private ExternalGuiSupport() {}

    public static void register(Class<? extends Container> type, Support support) {
        synchronized (BUILDER) {
            if (registered) throw new IllegalStateException("External GUI support is already sealed");
            BUILDER.add(new Entry(type, support));
        }
    }

    public static PrimaryGui create(EntityPlayerMP player, Container container) {
        ensureRegistered();
        for (Entry entry : supports) {
            if (!entry.type.isInstance(container)) continue;
            try {
                final PrimaryGui gui = entry.support.create(player, container);
                if (gui != null) return gui;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static PrimaryGui primary(TileEntity tile, EntityPlayerMP player, Consumer<EntityPlayerMP> opener) {
        if (tile == null || tile.getWorldObj() == null) return null;

        final ItemStack icon = icon(tile, player);
        if (icon == null) return null;

        return AE2ThingPrimaryGui
            .custom(icon, p -> { if (p instanceof EntityPlayerMP mp && !tile.isInvalid()) opener.accept(mp); });
    }

    private static ItemStack icon(TileEntity tile, EntityPlayer player) {
        final Block block = tile.getBlockType();
        if (block == null) return null;

        try {
            final ItemStack picked = block.getPickBlock(
                new MovingObjectPosition(
                    tile.xCoord,
                    tile.yCoord,
                    tile.zCoord,
                    0,
                    Vec3.createVectorHelper(tile.xCoord + 0.5, tile.yCoord + 0.5, tile.zCoord + 0.5)),
                tile.getWorldObj(),
                tile.xCoord,
                tile.yCoord,
                tile.zCoord,
                player);
            if (picked != null) return picked.copy();
        } catch (Throwable ignored) {}

        return new ItemStack(block, 1, tile.getBlockMetadata());
    }

    private static void ensureRegistered() {
        if (registered) return;

        synchronized (ExternalGuiSupport.class) {
            if (registered) return;

            if (Mods.ENDER_IO.isModLoaded()) EIOGuiSupport.register();
            if (Mods.FORESTRY.isModLoaded()) ForestryGuiSupport.register();
            if (Mods.THAUMCRAFT.isModLoaded()) ThaumcraftGuiSupport.register();
            if (Mods.THAUMIC_ENERGISTICS.isModLoaded()) ThaumicEnergisticsGuiSupport.register();
            if (Mods.TINKERS_CONSTRUCT.isModLoaded()) TinkersGuiSupport.register();

            supports = Collections.unmodifiableList(BUILDER);
            registered = true;
        }
    }

    private record Entry(Class<? extends Container> type, Support support) {}
}
