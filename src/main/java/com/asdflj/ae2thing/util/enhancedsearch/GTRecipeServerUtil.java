package com.asdflj.ae2thing.util.enhancedsearch;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.util.Util;
import com.asdflj.ae2thing.util.target.LoadedTiles;

import appeng.api.networking.IGrid;
import appeng.api.util.IInterfaceViewable;
import appeng.helpers.IInterfaceHost;

public final class GTRecipeServerUtil {

    private GTRecipeServerUtil() {}

    public static String activeMapId(IInterfaceViewable host, boolean forceRefresh) {
        if (host == null || Compat.hasNotGTRecipeMapWorkable()) return null;
        try {
            final ResolvedTarget target = resolve(host, forceRefresh);
            return target == null ? null : target.mapId();
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static ResolvedTarget resolve(IInterfaceViewable host, boolean forceRefresh) {
        final TileEntity tile = host.getTileEntity();
        if (tile == null || tile.getWorldObj() == null) return null;
        if (!(host instanceof IInterfaceHost interfaceHost)) return GTInterfaceTarget.resolveTarget(tile);

        // Recheck the interface face on every poll. The previous controller may still exist after a rewire.
        final World world = tile.getWorldObj();
        final IGrid grid = Util.gridOf(interfaceHost);
        IInterfaceHost subnet = null;
        boolean ambiguous = false;
        for (ForgeDirection direction : interfaceHost.getTargets()) {
            final TileEntity target = LoadedTiles.getLoadedTileEntity(
                world,
                tile.xCoord + direction.offsetX,
                tile.yCoord + direction.offsetY,
                tile.zCoord + direction.offsetZ);
            if (target == null || target == tile) continue;
            final IInterfaceHost adjacent = Util.adjacentInterface(target, direction);
            if (adjacent == null) {
                final ResolvedTarget direct = GTInterfaceTarget.resolveTarget(target);
                if (direct != null) return direct;
                continue;
            }
            if (grid == null) continue;
            final IGrid otherGrid = Util.gridOf(adjacent);
            if (otherGrid == null || otherGrid == grid) continue;
            if (subnet == null) subnet = adjacent;
            else if (subnet != adjacent) ambiguous = true;
        }
        return subnet == null || ambiguous ? null : SubnetTargetResolver.resolve(world, subnet, grid, forceRefresh);
    }
}
