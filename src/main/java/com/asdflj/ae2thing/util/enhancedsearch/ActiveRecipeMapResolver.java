package com.asdflj.ae2thing.util.enhancedsearch;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.util.Util;
import com.asdflj.ae2thing.util.target.LoadedTiles;

import appeng.api.interfaces.IInterfaceNameProvider;
import appeng.api.networking.IGrid;
import appeng.api.util.IInterfaceViewable;
import appeng.helpers.IInterfaceHost;

public final class ActiveRecipeMapResolver {

    private static final Metadata EMPTY = new Metadata(null, null);
    private final boolean readRecipeMaps;
    private final boolean forceRefresh;
    private SubnetTargetResolver.Scan subnets;

    public ActiveRecipeMapResolver(boolean readRecipeMaps, boolean forceRefresh) {
        this.readRecipeMaps = readRecipeMaps && !Compat.hasNotGTRecipeMapWorkable();
        this.forceRefresh = forceRefresh;
    }

    public Metadata resolve(IInterfaceViewable host, boolean readSuffix) {
        if (host == null) return EMPTY;
        if (!readRecipeMaps && (!readSuffix || !(host instanceof IInterfaceHost))) return EMPTY;
        try {
            final TileEntity tile = host.getTileEntity();
            if (tile == null || tile.getWorldObj() == null) return EMPTY;
            if (host instanceof IInterfaceHost source) return inspectNeighbors(source, tile, readSuffix);
            return metadata(null, GTMachineResolver.resolveTarget(tile));
        } catch (RuntimeException | LinkageError ignored) {
            return EMPTY;
        }
    }

    private Metadata inspectNeighbors(IInterfaceHost source, TileEntity tile, boolean readSuffix) {
        final World world = tile.getWorldObj();
        final IGrid mainGrid = Util.gridOf(source);
        IChatComponent suffix = null;
        ResolvedTarget machine = null;
        IInterfaceHost subnet = null;
        IGrid subnetGrid = null;
        boolean ambiguous = false;
        for (ForgeDirection direction : source.getTargets()) {
            final TileEntity target = LoadedTiles.getLoadedTileEntity(
                world,
                tile.xCoord + direction.offsetX,
                tile.yCoord + direction.offsetY,
                tile.zCoord + direction.offsetZ);
            if (target == null || target == tile) continue;
            final IInterfaceHost adjacent = Util.adjacentInterface(target, direction);
            final IGrid grid = adjacent == null ? null : Util.gridOf(adjacent);
            if (adjacent != null && grid == mainGrid) continue;

            if (readSuffix && suffix == null) {
                if (target instanceof IInterfaceNameProvider provider) {
                    try {
                        suffix = InterfaceSuffixCollector.forDirectTarget(provider, provider.getInterfaceNameSuffix());
                    } catch (RuntimeException | LinkageError ignored) {}
                }
                if (suffix == null && adjacent != null) {
                    final var snapshot = inspectSubnet(world, adjacent, mainGrid, grid);
                    if (snapshot != null) suffix = snapshot.suffix();
                }
            }
            if (readRecipeMaps && machine == null) {
                if (adjacent == null) {
                    try {
                        machine = GTMachineResolver.resolveTarget(target);
                    } catch (RuntimeException | LinkageError ignored) {}
                } else if (mainGrid != null && grid != null) {
                    if (subnet != null && subnet != adjacent) ambiguous = true;
                    subnet = adjacent;
                    subnetGrid = grid;
                }
            }
            if ((!readRecipeMaps || machine != null) && (!readSuffix || suffix != null)) break;
        }
        if (machine == null && subnet != null && !ambiguous) {
            final var snapshot = inspectSubnet(world, subnet, mainGrid, subnetGrid);
            if (snapshot != null) machine = snapshot.target();
        }
        return metadata(suffix, machine);
    }

    private SubnetTargetResolver.Snapshot inspectSubnet(World world, IInterfaceHost host, IGrid main, IGrid subnet) {
        if (subnets == null) subnets = new SubnetTargetResolver.Scan(forceRefresh);
        try {
            return subnets.inspect(world, host, main, subnet);
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static Metadata metadata(IChatComponent suffix, ResolvedTarget machine) {
        if (suffix == null && machine == null) return EMPTY;
        return new Metadata(suffix, machine == null ? null : machine.mapId());
    }

    public record Metadata(IChatComponent suffix, String recipeMapId) {}
}
