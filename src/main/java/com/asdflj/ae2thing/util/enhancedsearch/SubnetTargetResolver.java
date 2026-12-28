package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.util.Util;
import com.asdflj.ae2thing.util.target.LoadedTiles;

import appeng.api.interfaces.IInterfaceNameProvider;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.parts.IStorageBus;
import appeng.helpers.IInterfaceHost;
import appeng.parts.AEBasePart;
import appeng.util.Platform;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public final class SubnetTargetResolver {

    private SubnetTargetResolver() {}

    static ResolvedTarget resolve(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        final Accumulator accumulator = walkSubnet(world, subnetInterface, mainGrid);
        return accumulator == null ? null : accumulator.singleTarget();
    }

    public static IChatComponent resolveSuffix(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        final Accumulator accumulator = walkSubnet(world, subnetInterface, mainGrid);
        return accumulator == null ? null : accumulator.singleSuffix();
    }

    private static Accumulator walkSubnet(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        if (world == null || subnetInterface == null) return null;
        try {
            if (!subnetInterface.getInterfaceDuality()
                .getProxy()
                .isActive()) {
                return null;
            }
        } catch (Throwable ignored) {
            return null;
        }

        final IGrid grid = Util.gridOf(subnetInterface);
        if (grid == null) return null;

        final Accumulator accumulator = new Accumulator(world);
        final Set<IGrid> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        if (mainGrid != null) visited.add(mainGrid);
        walkGrid(world, grid, visited, accumulator);
        return accumulator;
    }

    private static void walkGrid(World world, IGrid grid, Set<IGrid> visited, Accumulator accumulator) {
        if (grid == null || !visited.add(grid)) return;
        for (IGridNode node : grid.getNodes()) {
            final IGridHost machine = node.getMachine();
            if (machine instanceof IStorageBus && machine instanceof AEBasePart part) {
                if (node.isActive()) inspectStorageBus(world, part, visited, accumulator);
                continue;
            }
            if (machine instanceof IPartHost partHost) {
                final TileEntity hostTile = partHost.getTile();
                if (hostTile == null) continue;
                for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                    final IPart part = partHost.getPart(side);
                    if (part instanceof IStorageBus && part instanceof AEBasePart storageBus
                        && storageBus.getGridNode(side) != null
                        && storageBus.getGridNode(side)
                            .isActive()) {
                        inspectStorageBus(world, storageBus, visited, accumulator);
                    }
                }
            }
        }
    }

    private static void inspectStorageBus(World world, AEBasePart part, Set<IGrid> visited, Accumulator accumulator) {
        final TileEntity hostTile = part.getTile();
        final ForgeDirection side = part.getSide();
        if (hostTile == null || side == null || side == ForgeDirection.UNKNOWN) return;

        final int targetX = hostTile.xCoord + side.offsetX;
        final int targetY = hostTile.yCoord + side.offsetY;
        final int targetZ = hostTile.zCoord + side.offsetZ;
        final TileEntity target = LoadedTiles.getLoadedTileEntity(world, targetX, targetY, targetZ);
        if (target == null) {
            // A loaded but empty target is not ambiguous; only an unloaded chunk hides its contents.
            if (LoadedTiles.getLoadedChunk(world, targetX, targetZ) == null) {
                accumulator.unknown = true;
            }
            return;
        }

        accumulator.addSuffix(target);

        final ResolvedTarget direct = ResolvedTarget.resolveTarget(world, target);
        if (direct != null) {
            accumulator.add(direct);
            return;
        }

        final ForgeDirection targetSide = side.getOpposite();
        IGridNode node = null;
        try {
            final IPart targetPart = Platform.getPartFromTE(target, targetSide);
            if (targetPart instanceof IGridHost gridHost) {
                node = gridHost.getGridNode(targetSide);
                if (node == null) node = gridHost.getGridNode(ForgeDirection.UNKNOWN);
            }
        } catch (Throwable ignored) {}
        if (node == null && target instanceof IGridHost gridHost) {
            node = gridHost.getGridNode(targetSide);
            if (node == null) node = gridHost.getGridNode(ForgeDirection.UNKNOWN);
        }
        if (node == null) return;
        final IGrid nested = node.getGrid();
        if (nested != null) walkGrid(world, nested, visited, accumulator);
    }

    private static final class Accumulator {

        private final Long2ObjectMap<ResolvedTarget> targets = new Long2ObjectOpenHashMap<>();
        private final int dimension;
        private boolean unknown;
        private IChatComponent suffix;
        private String suffixSerialized;
        private boolean suffixAmbiguous;

        private Accumulator(World world) {
            this.dimension = world.provider == null ? 0 : world.provider.dimensionId;
        }

        private void add(ResolvedTarget target) {
            final ChunkCoordinates controller = target.controller();
            final long key = ((long) (this.dimension & 0x3F) << 56) | ((long) (controller.posX & 0xFFFFFF) << 32)
                | ((long) (controller.posZ & 0xFFFFFF) << 8)
                | (controller.posY & 0xFF);
            final ResolvedTarget previous = this.targets.get(key);
            if (previous == null) {
                this.targets.put(key, target);
            } else if (!previous.mapId()
                .equals(target.mapId())) {
                    this.unknown = true;
                }
        }

        private ResolvedTarget singleTarget() {
            if (this.unknown || this.targets.size() != 1) return null;
            return this.targets.values()
                .iterator()
                .next();
        }

        private void addSuffix(TileEntity target) {
            if (!(target instanceof IInterfaceNameProvider provider)) return;
            final IChatComponent candidate;
            try {
                candidate = provider.getInterfaceNameSuffix();
            } catch (Throwable ignored) {
                return;
            }
            if (candidate == null) return;
            final String serialized = IChatComponent.Serializer.func_150696_a(candidate);
            if (this.suffixSerialized == null) {
                this.suffix = candidate;
                this.suffixSerialized = serialized;
            } else if (!this.suffixSerialized.equals(serialized)) {
                this.suffixAmbiguous = true;
            }
        }

        private IChatComponent singleSuffix() {
            if (this.unknown || this.suffixAmbiguous) return null;
            return this.suffix;
        }
    }
}
