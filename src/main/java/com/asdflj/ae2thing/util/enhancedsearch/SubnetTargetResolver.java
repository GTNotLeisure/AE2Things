package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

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
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.util.GTUtility;
import gregtech.common.tileentities.machines.MTEHatchInputBusME;
import gregtech.crossmod.ae2.ChatComponentGhostCircuitSuffix;
import gregtech.crossmod.ae2.ChatComponentNonConsumedItemsSuffix;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public final class SubnetTargetResolver {

    private static final long SUFFIX_CACHE_TICKS = 40;
    private static final Map<IInterfaceHost, SuffixCache> SUFFIX_CACHE = Collections
        .synchronizedMap(new WeakHashMap<>());

    private SubnetTargetResolver() {}

    static ResolvedTarget resolve(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        final Accumulator accumulator = walkSubnet(world, subnetInterface, mainGrid);
        if (accumulator == null || accumulator.unknown || accumulator.targets.size() != 1) return null;
        return accumulator.targets.values()
            .iterator()
            .next();
    }

    public static IChatComponent resolveSuffix(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        final SuffixCache cache = resolveCache(world, subnetInterface, mainGrid);
        return cache == null ? null : cache.suffix;
    }

    public static ItemStack resolveIcon(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        final SuffixCache cache = resolveCache(world, subnetInterface, mainGrid);
        return cache == null || cache.icon == null ? null : cache.icon.copy();
    }

    private static SuffixCache resolveCache(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        if (world == null || !Util.isInterfaceActive(subnetInterface)) return null;
        final long now = world.getTotalWorldTime();
        synchronized (SUFFIX_CACHE) {
            final SuffixCache cached = SUFFIX_CACHE.get(subnetInterface);
            if (cached != null && cached.world == world
                && cached.mainGrid == mainGrid
                && now >= cached.tick
                && now - cached.tick < SUFFIX_CACHE_TICKS) {
                return cached;
            }
        }
        final Accumulator accumulator = walkSubnet(world, subnetInterface, mainGrid);
        final IChatComponent suffix = accumulator == null || accumulator.unknown || accumulator.targets.size() > 1
            ? null
            : accumulator.buildSuffix();
        final ItemStack icon = accumulator == null || accumulator.unknown
            || accumulator.iconAmbiguous
            || accumulator.icon == null ? null : accumulator.icon.copy();
        final SuffixCache cache = new SuffixCache(world, mainGrid, now, suffix, icon);
        SUFFIX_CACHE.put(subnetInterface, cache);
        return cache;
    }

    private static Accumulator walkSubnet(World world, IInterfaceHost subnetInterface, IGrid mainGrid) {
        if (world == null || subnetInterface == null) return null;
        if (!Util.isInterfaceActive(subnetInterface)) return null;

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
            if (node.isActive() && !(machine instanceof IInterfaceHost)) {
                IChatComponent suffix = null;
                if (machine instanceof IInterfaceViewable viewable) {
                    try {
                        suffix = viewable.getNameSuffix();
                    } catch (Throwable ignored) {}
                }
                if (suffix == null) {
                    final IGregTechTileEntity base;
                    if (machine instanceof IMetaTileEntity metaTileEntity) {
                        base = metaTileEntity.getBaseMetaTileEntity();
                    } else if (machine instanceof IGregTechTileEntity gregTechTile) {
                        base = gregTechTile;
                    } else {
                        base = null;
                    }
                    if (base instanceof IInterfaceNameProvider provider) {
                        try {
                            suffix = provider.getInterfaceNameSuffix();
                        } catch (Throwable ignored) {}
                    }
                }
                ItemStack icon = null;
                if (machine instanceof ICraftingIconProvider provider) {
                    try {
                        icon = provider.getMachineCraftingIcon();
                    } catch (Throwable ignored) {}
                }
                if (icon == null && machine instanceof IInterfaceViewable viewable) {
                    try {
                        icon = viewable.getSelfRep();
                    } catch (Throwable ignored) {}
                }
                accumulator.addIcon(icon);
                accumulator.addSuffix(suffix);
                if (machine instanceof TileEntity machineTile) {
                    final ResolvedTarget nodeTarget = ResolvedTarget.resolveTarget(world, machineTile);
                    if (nodeTarget != null) accumulator.add(nodeTarget);
                } else if (machine instanceof IMetaTileEntity metaTileEntity) {
                    final IGregTechTileEntity base = metaTileEntity.getBaseMetaTileEntity();
                    if (base instanceof TileEntity baseTile) {
                        final ResolvedTarget nodeTarget = ResolvedTarget.resolveTarget(world, baseTile);
                        if (nodeTarget != null) accumulator.add(nodeTarget);
                    }
                }
                final MTEHatchInputBusME inputBus = inputBusOf(machine);
                if (inputBus != null) accumulator.addManualInputSuffix(inputBus);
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

        if (target instanceof IInterfaceNameProvider provider) {
            IChatComponent candidate = null;
            try {
                candidate = provider.getInterfaceNameSuffix();
            } catch (Throwable ignored) {}
            accumulator.addSuffix(candidate);
        }
        ItemStack icon = null;
        if (target instanceof IGregTechTileEntity gregTechTile) {
            final IMetaTileEntity metaTileEntity = gregTechTile.getMetaTileEntity();
            if (metaTileEntity instanceof ICraftingIconProvider provider) {
                try {
                    icon = provider.getMachineCraftingIcon();
                } catch (Throwable ignored) {}
            }
        }
        if (icon == null && target instanceof ICraftingIconProvider provider) {
            try {
                icon = provider.getMachineCraftingIcon();
            } catch (Throwable ignored) {}
        }
        if (icon == null && target instanceof IInterfaceViewable viewable) {
            try {
                icon = viewable.getSelfRep();
            } catch (Throwable ignored) {}
        }
        accumulator.addIcon(icon);
        final MTEHatchInputBusME inputBus = inputBusOf(target);
        if (inputBus != null) accumulator.addManualInputSuffix(inputBus);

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

    private static MTEHatchInputBusME inputBusOf(Object machine) {
        if (machine instanceof MTEHatchInputBusME inputBus) return inputBus;
        if (machine instanceof IGregTechTileEntity gregTechTile
            && gregTechTile.getMetaTileEntity() instanceof MTEHatchInputBusME inputBus) {
            return inputBus;
        }
        return null;
    }

    private static final class Accumulator {

        private final Long2ObjectMap<ResolvedTarget> targets = new Long2ObjectOpenHashMap<>();
        private final int dimension;
        private boolean unknown;
        private final List<Integer> suffixCircuits = new ArrayList<>();
        private final List<ItemStack> suffixItems = new ArrayList<>();
        private final List<IChatComponent> otherSuffixes = new ArrayList<>();
        private final Set<String> otherSuffixSeen = new HashSet<>();
        private ItemStack icon;
        private boolean iconAmbiguous;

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

        private void addSuffix(IChatComponent candidate) {
            if (candidate == null) return;
            if (candidate instanceof ChatComponentGhostCircuitSuffix ghost) {
                if (ghost.circuitNumbers != null) {
                    for (int circuit : ghost.circuitNumbers) {
                        if (!this.suffixCircuits.contains(circuit)) this.suffixCircuits.add(circuit);
                    }
                }
            } else if (candidate instanceof ChatComponentNonConsumedItemsSuffix nonConsumed) {
                if (nonConsumed.items != null) {
                    for (ItemStack item : nonConsumed.items) {
                        if (item == null || item.getItem() == null) continue;
                        boolean duplicate = false;
                        for (ItemStack existing : this.suffixItems) {
                            if (existing.getItem() == item.getItem() && existing.getItemDamage() == item.getItemDamage()
                                && ItemStack.areItemStackTagsEqual(existing, item)) {
                                duplicate = true;
                                break;
                            }
                        }
                        if (!duplicate) this.suffixItems.add(item.copy());
                    }
                }
            } else if (candidate.getSiblings()
                .isEmpty()) {
                    final String serialized = IChatComponent.Serializer.func_150696_a(candidate);
                    if (this.otherSuffixSeen.add(serialized)) this.otherSuffixes.add(candidate.createCopy());
                }
            for (IChatComponent sibling : candidate.getSiblings()) {
                addSuffix(sibling);
            }
        }

        private void addManualInputSuffix(MTEHatchInputBusME inputBus) {
            final ItemStack manual = inputBus.getInventoryHandler()
                .getStackInSlot(inputBus.getManualSlot());
            if (manual == null || manual.getItem() == null) return;
            final int circuit = manual.getItemDamage();
            if (GTUtility.isAnyIntegratedCircuit(manual) && circuit > 0) {
                addSuffix(new ChatComponentGhostCircuitSuffix(Collections.singletonList(circuit)));
            } else {
                addSuffix(new ChatComponentNonConsumedItemsSuffix(Collections.singletonList(manual.copy())));
            }
        }

        private IChatComponent buildSuffix() {
            IChatComponent result = null;
            if (!this.suffixCircuits.isEmpty()) {
                result = new ChatComponentGhostCircuitSuffix(new ArrayList<>(this.suffixCircuits));
            }
            if (!this.suffixItems.isEmpty()) {
                final IChatComponent items = new ChatComponentNonConsumedItemsSuffix(new ArrayList<>(this.suffixItems));
                if (result == null) {
                    result = items;
                } else {
                    result.appendSibling(items);
                }
            }
            for (IChatComponent other : this.otherSuffixes) {
                if (result == null) {
                    result = other;
                } else {
                    result.appendSibling(other);
                }
            }
            return result;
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

    private record SuffixCache(World world, IGrid mainGrid, long tick, IChatComponent suffix, ItemStack icon) {}
}
