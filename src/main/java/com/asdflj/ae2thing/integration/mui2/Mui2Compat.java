package com.asdflj.ae2thing.integration.mui2;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.asdflj.ae2thing.client.gui.container.AE2ThingPrimaryGui;
import com.cleanroommc.modularui.api.UIFactory;
import com.cleanroommc.modularui.factory.GuiData;
import com.cleanroommc.modularui.factory.GuiManager;
import com.cleanroommc.modularui.factory.ItemStackGuiData;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularContainer;

import appeng.container.PrimaryGui;
import it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;

public final class Mui2Compat {

    private static final Map<UUID, ObjectObjectImmutablePair<UIFactory<?>, GuiData>> ENTRIES = new ConcurrentHashMap<>();

    private Mui2Compat() {}

    public static void capture(EntityPlayerMP player, UIFactory<?> factory, GuiData data) {
        if (player == null || factory == null || data == null) return;
        ENTRIES.put(player.getUniqueID(), new ObjectObjectImmutablePair<>(factory, data));
    }

    public static void clear(EntityPlayerMP player) {
        if (player != null) ENTRIES.remove(player.getUniqueID());
    }

    public static PrimaryGui createPrimary(EntityPlayerMP player) {
        final ObjectObjectImmutablePair<UIFactory<?>, GuiData> entry = ENTRIES.get(player.getUniqueID());
        if (entry == null) return null;
        if (!(player.openContainer instanceof ModularContainer container)) return null;
        if (container.getGuiData() != entry.right()) return null;
        try {
            if (!canInteract(entry, player)) return null;
            return AE2ThingPrimaryGui.custom(icon(entry.right()), _ -> open(entry, player));
        } catch (Exception e) {
            return null;
        }
    }

    private static ItemStack icon(GuiData data) {
        return switch(data) {
            case PosGuiData pos -> {
                final World world = pos.getPlayer().worldObj;
                final int x = pos.getX();
                final int y = pos.getY();
                final int z = pos.getZ();
                final Block block = world.getBlock(x, y, z);
                if (block != null && block != Blocks.air) {
                    try {
                        final ItemStack picked = block.getPickBlock(
                            new MovingObjectPosition(x, y, z, 0, Vec3.createVectorHelper(x + 0.5, y + 0.5, z + 0.5)),
                            world,
                            x,
                            y,
                            z,
                            pos.getPlayer());
                        if (picked != null) {
                            yield picked.copy();
                        }
                    } catch (Exception ignored) {}

                    yield new ItemStack(block, 1, world.getBlockMetadata(x, y, z));
                }
                yield null;
            }
            case ItemStackGuiData item -> item.getItemStack().copy();
            case null, default -> null;
        };
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static boolean canInteract(ObjectObjectImmutablePair<UIFactory<?>, GuiData> entry, EntityPlayer player) {
        return ((UIFactory) entry.left()).canInteractWith(player, entry.right());
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void open(ObjectObjectImmutablePair<UIFactory<?>, GuiData> entry, EntityPlayerMP player) {
        GuiManager.open((UIFactory) entry.left(), entry.right(), player);
    }
}
