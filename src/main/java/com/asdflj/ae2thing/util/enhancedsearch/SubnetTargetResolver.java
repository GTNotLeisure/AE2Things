package com.asdflj.ae2thing.util.enhancedsearch;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.util.Util;
import com.asdflj.ae2thing.util.target.LoadedTiles;

import appeng.api.crafting.ICraftingIconProvider;
import appeng.api.interfaces.IInterfaceNameProvider;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.parts.IStorageBus;
import appeng.api.util.IInterfaceViewable;
import appeng.helpers.IInterfaceHost;
import appeng.parts.AEBasePart;
import appeng.util.Platform;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

public final class SubnetTargetResolver {

    private static final long CACHE_TICKS = 40;
    private static final Map<IGrid, Snapshot> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private SubnetTargetResolver() {}

    public static void clearCache() {
        // A single subnet can span multiple worlds through a quantum bridge.
        CACHE.clear();
    }

    public static IChatComponent resolveSuffix(World world, IInterfaceHost host, IGrid mainGrid) {
        final Snapshot snapshot = inspect(world, host, mainGrid);
        return snapshot == null ? null : snapshot.suffix;
    }

    public static ItemStack resolveIcon(World world, IInterfaceHost host, IGrid mainGrid) {
        final Snapshot snapshot = inspect(world, host, mainGrid);
        return snapshot == null || snapshot.icon == null ? null : snapshot.icon.copy();
    }

    private static Snapshot inspect(World world, IInterfaceHost host, IGrid mainGrid) {
        if (world == null || !Util.isInterfaceActive(host)) return null;
        final IGrid grid = Util.gridOf(host);
        if (grid == null || grid == mainGrid) return null;

        return inspect(world, mainGrid, grid, false);
    }

    private static Snapshot inspect(World world, IGrid mainGrid, IGrid grid, boolean forceRefresh) {
        final long now = world.getTotalWorldTime();
        final Snapshot cached = CACHE.get(grid);
        if (!forceRefresh && cached != null && cached.matches(world, mainGrid, grid, now)) return cached;

        final Accumulator accumulator = new Accumulator();
        final Set<IGrid> visited = new ReferenceOpenHashSet<>();
        if (mainGrid != null) visited.add(mainGrid);
        walkGrid(grid, visited, accumulator);
        final Snapshot snapshot = new Snapshot(
            new WeakReference<>(world),
            new WeakReference<>(mainGrid),
            new WeakReference<>(grid),
            now,
            accumulator.unknown || accumulator.ambiguous ? null : accumulator.target,
            accumulator.unknown || accumulator.ambiguous ? null : accumulator.suffixes.build(),
            accumulator.unknown || accumulator.iconAmbiguous ? null : accumulator.icon);
        CACHE.put(grid, snapshot);
        return snapshot;
    }

    private static void walkGrid(IGrid grid, Set<IGrid> visited, Accumulator accumulator) {
        if (grid == null || !visited.add(grid)) return;
        for (IGridNode node : grid.getNodes()) {
            final IGridHost machine = node.getMachine();
            if (machine instanceof IStorageBus && machine instanceof AEBasePart part) {
                if (node.isActive()) inspectStorageBus(part, visited, accumulator);
                continue;
            }
            if (machine instanceof IPartHost partHost) {
                for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                    final IPart part = partHost.getPart(side);
                    if (part instanceof IStorageBus && part instanceof AEBasePart storageBus) {
                        final IGridNode busNode = storageBus.getGridNode(side);
                        if (busNode != null && busNode.isActive()) inspectStorageBus(storageBus, visited, accumulator);
                    }
                }
            }
            if (!node.isActive() || machine instanceof IInterfaceHost) continue;
            if (machine instanceof TileEntity tile) {
                accumulator.inspectTile(tile);
            } else {
                accumulator.inspectMachine(machine, accumulator.hasGT ? GTMachineResolver.baseTile(machine) : null);
            }
        }
    }

    private static void inspectStorageBus(AEBasePart part, Set<IGrid> visited, Accumulator accumulator) {
        final TileEntity hostTile = part.getTile();
        final ForgeDirection side = part.getSide();
        if (hostTile == null || side == null || side == ForgeDirection.UNKNOWN) return;
        final World world = hostTile.getWorldObj();
        final int targetX = hostTile.xCoord + side.offsetX;
        final int targetY = hostTile.yCoord + side.offsetY;
        final int targetZ = hostTile.zCoord + side.offsetZ;
        final TileEntity target = LoadedTiles.getLoadedTileEntity(world, targetX, targetY, targetZ);
        if (target == null) {
            if (LoadedTiles.getLoadedChunk(world, targetX, targetZ) == null) accumulator.unknown = true;
            return;
        }

        if (accumulator.inspectTile(target)) return;

        final ForgeDirection targetSide = side.getOpposite();
        final IPart targetPart = Platform.getPartFromTE(target, targetSide);
        IGridNode node = gridNode(targetPart, targetSide);
        if (node == null) node = gridNode(target, targetSide);
        if (node != null) walkGrid(node.getGrid(), visited, accumulator);
    }

    private static IGridNode gridNode(Object target, ForgeDirection side) {
        if (!(target instanceof IGridHost host)) return null;
        final IGridNode node = host.getGridNode(side);
        return node != null ? node : host.getGridNode(ForgeDirection.UNKNOWN);
    }

    static final class Scan {

        private final Map<IGrid, Map<IGrid, Snapshot>> networks = new Reference2ObjectOpenHashMap<>();
        private final boolean forceRefresh;

        Scan(boolean forceRefresh) {
            this.forceRefresh = forceRefresh;
        }

        Snapshot inspect(World world, IInterfaceHost host, IGrid mainGrid, IGrid grid) {
            if (grid == null || grid == mainGrid || !Util.isInterfaceActive(host)) return null;
            final Map<IGrid, Snapshot> subnets = networks
                .computeIfAbsent(mainGrid, ignored -> new Reference2ObjectOpenHashMap<>());
            Snapshot snapshot = subnets.get(grid);
            if (snapshot == null || !snapshot.matches(world, mainGrid, grid, world.getTotalWorldTime())) {
                snapshot = SubnetTargetResolver.inspect(world, mainGrid, grid, forceRefresh);
                subnets.put(grid, snapshot);
            }
            return snapshot;
        }
    }

    record Snapshot(WeakReference<World> world, WeakReference<IGrid> mainGrid, WeakReference<IGrid> grid, long tick,
        ResolvedTarget target, IChatComponent suffix, ItemStack icon) {

        boolean matches(World currentWorld, IGrid main, IGrid subnet, long now) {
            return now >= tick && now - tick < CACHE_TICKS
                && world.get() == currentWorld
                && mainGrid.get() == main
                && grid.get() == subnet;
        }
    }

    private static final class Accumulator {

        private final boolean hasGT = !Compat.hasNotGTRecipeMapWorkable();
        private final InterfaceSuffixCollector suffixes = new InterfaceSuffixCollector();
        private ResolvedTarget target;
        private boolean ambiguous;
        private boolean unknown;
        private ItemStack icon;
        private boolean iconAmbiguous;

        private boolean inspectTile(TileEntity tile) {
            return inspectMachine(hasGT ? GTMachineResolver.machine(tile) : tile, tile);
        }

        private boolean inspectMachine(Object machine, TileEntity tile) {
            // Calling getNameSuffix on an interface would start another traversal with a fresh visited set.
            final IInterfaceViewable viewable = machine instanceof IInterfaceViewable v
                && !(machine instanceof IInterfaceHost) ? v : null;
            IChatComponent suffix = null;
            ItemStack candidate = null;
            try {
                if (viewable != null) suffix = viewable.getNameSuffix();
                if (suffix == null && tile instanceof IInterfaceNameProvider provider) {
                    suffix = provider.getInterfaceNameSuffix();
                }
            } catch (RuntimeException | LinkageError ignored) {}
            suffixes.add(suffix);
            if (hasGT) suffixes.addInputBus(machine);
            try {
                if (machine instanceof ICraftingIconProvider provider) candidate = provider.getMachineCraftingIcon();
                if (candidate == null && tile != machine && tile instanceof ICraftingIconProvider provider) {
                    candidate = provider.getMachineCraftingIcon();
                }
                if (candidate == null && viewable != null) candidate = viewable.getSelfRep();
            } catch (RuntimeException | LinkageError ignored) {}
            addIcon(candidate);

            if (!hasGT || tile == null) return false;
            final ResolvedTarget direct = GTMachineResolver.resolveTarget(tile);
            if (direct == null) return false;
            if (target == null) target = direct;
            else if (!target.equals(direct)) ambiguous = true;
            return true;
        }

        private void addIcon(ItemStack candidate) {
            if (candidate == null) return;
            final ItemStack normalized = candidate.copy();
            normalized.stackSize = 1;
            if (this.icon == null) {
                this.icon = normalized;
            } else if (!ItemStack.areItemStacksEqual(this.icon, normalized)) {
                this.iconAmbiguous = true;
            }
        }
    }
}
