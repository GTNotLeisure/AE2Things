package com.asdflj.ae2thing.util.enhancedsearch;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.util.GTUtil;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.util.IInterfaceViewable;
import appeng.helpers.IInterfaceHost;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.recipe.RecipeMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public final class GTRecipeServerUtil {

    private GTRecipeServerUtil() {}

    public static String activeMapId(IInterfaceViewable host, boolean forceRefresh) {
        if (host == null || Compat.hasNotGTRecipeMapWorkable()) return null;
        try {
            return Backend.resolve(host, forceRefresh);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class Backend {

        private static final int NO_TARGET_RETRY_TICKS = 80;
        private static final Long2ObjectMap<ChunkCoordinates> CONTROLLERS = new Long2ObjectOpenHashMap<>();
        // Misses are specific to an interface (different parts can share a tile) and must not retain unloaded hosts.
        private static final Map<IInterfaceViewable, Long> LAST_MISS = new WeakHashMap<>();
        private static Field ownerField;

        private static String resolve(IInterfaceViewable host, boolean forceRefresh) {
            final TileEntity tile = host.getTileEntity();
            if (tile == null || tile.getWorldObj() == null) return null;
            final World world = tile.getWorldObj();
            final long now = world.getTotalWorldTime();
            final Long lastMiss = LAST_MISS.get(host);
            if (!forceRefresh && lastMiss != null && now >= lastMiss && now - lastMiss < NO_TARGET_RETRY_TICKS) {
                return null;
            }
            if (lastMiss != null) LAST_MISS.remove(host);

            final int dim = world.provider == null ? 0 : world.provider.dimensionId;
            final long key = ((long) (dim & 0x3F) << 56) | ((long) (tile.xCoord & 0xFFFFFF) << 32)
                | ((long) (tile.zCoord & 0xFFFFFF) << 8)
                | (tile.yCoord & 0xFF);
            final ChunkCoordinates cached = CONTROLLERS.get(key);
            if (cached != null) {
                final TileEntity cachedTile = world.getTileEntity(cached.posX, cached.posY, cached.posZ);
                if (cachedTile instanceof IGregTechTileEntity gregTechTile) {
                    final String cachedMapId = mapIdOf(gregTechTile.getMetaTileEntity());
                    if (cachedMapId != null) {
                        return cachedMapId;
                    }
                }
                CONTROLLERS.remove(key);
            }
            final ChunkCoordinates[] found = new ChunkCoordinates[1];
            String mapId = null;
            if (!(host instanceof IInterfaceHost interfaceHost)) {
                mapId = fromTile(world, tile, found);
            } else {
                final IGridNode node = interfaceHost.getGridNode(ForgeDirection.UNKNOWN);
                final IGrid grid = node == null ? null : node.getGrid();
                for (ForgeDirection direction : interfaceHost.getTargets()) {
                    final TileEntity target = world.getTileEntity(
                        tile.xCoord + direction.offsetX,
                        tile.yCoord + direction.offsetY,
                        tile.zCoord + direction.offsetZ);
                    if (target == null || target == tile) continue;
                    if (target instanceof IInterfaceHost other && grid != null) {
                        final IGridNode otherNode = other.getGridNode(ForgeDirection.UNKNOWN);
                        if (otherNode != null && otherNode.getGrid() == grid) continue;
                    }
                    mapId = fromTile(world, target, found);
                    if (mapId != null) break;
                }
            }
            if (mapId != null && found[0] != null) {
                CONTROLLERS.put(key, found[0]);
            } else if (found[0] == null) {
                // A found machine with no active map is still checked on the normal polling cadence.
                LAST_MISS.put(host, now);
            }
            return mapId;
        }

        private static String fromTile(World world, TileEntity tile, ChunkCoordinates[] found) {
            if (!(tile instanceof IGregTechTileEntity gregTechTile)) return null;

            final IMetaTileEntity machine = gregTechTile.getMetaTileEntity();
            final String directMapId = mapIdOf(machine);
            if (directMapId != null) {
                found[0] = new ChunkCoordinates(tile.xCoord, tile.yCoord, tile.zCoord);
                return directMapId;
            }

            if (!(machine instanceof MTEHatch hatch)) return null;

            final ChunkCoordinates owner;
            try {
                Field field = ownerField;
                if (field == null) {
                    field = MTEHatch.class.getDeclaredField("ae2CraftingIconOwner");
                    field.setAccessible(true);
                    ownerField = field;
                }
                owner = (ChunkCoordinates) field.get(hatch);
            } catch (Throwable ignored) {
                return null;
            }
            if (owner == null) return null;

            final TileEntity controllerTile = world.getTileEntity(owner.posX, owner.posY, owner.posZ);
            if (!(controllerTile instanceof IGregTechTileEntity gregTechController)) return null;

            final String ownerMapId = mapIdOf(gregTechController.getMetaTileEntity());
            if (ownerMapId == null) return null;

            found[0] = owner;
            return ownerMapId;
        }

        private static String mapIdOf(IMetaTileEntity machine) {
            final RecipeMap<?> active = GTUtil.getRecipeMap(machine);
            return active == null || active.unlocalizedName.isEmpty() ? null : active.unlocalizedName;
        }
    }
}
