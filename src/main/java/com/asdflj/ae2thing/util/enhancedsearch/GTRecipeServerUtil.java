package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.util.Util;

import appeng.api.networking.IGrid;
import appeng.api.util.IInterfaceViewable;
import appeng.helpers.IInterfaceHost;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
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
                    final String cachedMapId = ResolvedTarget.mapIdOf(gregTechTile.getMetaTileEntity());
                    if (cachedMapId != null) {
                        return cachedMapId;
                    }
                }
                CONTROLLERS.remove(key);
            }
            final ChunkCoordinates[] found = new ChunkCoordinates[1];
            String mapId = null;
            if (!(host instanceof IInterfaceHost interfaceHost)) {
                final ResolvedTarget resolved = ResolvedTarget.resolveTarget(world, tile);
                if (resolved != null) {
                    found[0] = resolved.controller();
                    mapId = resolved.mapId();
                }
            } else {
                final IGrid grid = Util.gridOf(interfaceHost);
                IInterfaceHost subnetDestination = null;
                boolean subnetAmbiguous = false;
                for (ForgeDirection direction : interfaceHost.getTargets()) {
                    final TileEntity target = world.getTileEntity(
                        tile.xCoord + direction.offsetX,
                        tile.yCoord + direction.offsetY,
                        tile.zCoord + direction.offsetZ);
                    if (target == null || target == tile) continue;
                    final IInterfaceHost adjacent = Util.adjacentInterface(target, direction);
                    if (adjacent != null) {
                        if (grid == null) continue;
                        final IGrid otherGrid = Util.gridOf(adjacent);
                        if (otherGrid == null || otherGrid == grid) continue;
                        if (subnetDestination == null) {
                            subnetDestination = adjacent;
                        } else if (subnetDestination != adjacent) {
                            subnetAmbiguous = true;
                        }
                        continue;
                    }
                    final ResolvedTarget resolved = ResolvedTarget.resolveTarget(world, target);
                    if (resolved != null) {
                        found[0] = resolved.controller();
                        mapId = resolved.mapId();
                        break;
                    }
                }
                if (mapId == null && subnetDestination != null && !subnetAmbiguous) {
                    final ResolvedTarget subnetTarget = SubnetTargetResolver.resolve(world, subnetDestination, grid);
                    if (subnetTarget != null) {
                        found[0] = subnetTarget.controller();
                        mapId = subnetTarget.mapId();
                    }
                }
            }
            if (mapId != null && found[0] != null) {
                CONTROLLERS.put(key, found[0]);
            } else if (mapId == null && found[0] == null) {
                // A found machine with no active map is still checked on the normal polling cadence.
                LAST_MISS.put(host, now);
            }
            return mapId;
        }

    }
}
