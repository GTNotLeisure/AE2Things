package com.asdflj.ae2thing.client.gui;

import java.util.BitSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongConsumer;

import net.minecraft.world.World;

import com.asdflj.ae2thing.client.gui.GuiBaseInterfaceWireless.InterfaceWirelessEntry;
import com.asdflj.ae2thing.integration.gtswn.GTSWNIntegration;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

final class PatternCheckIndex {

    private final Long2ObjectMap<Entry> entries = new Long2ObjectOpenHashMap<>();
    private final Map<IAEStack<?>, Set<PatternSlot>> producers = new Object2ObjectOpenHashMap<>();
    private final LongConsumer markDirty;

    PatternCheckIndex(LongConsumer markDirty) {
        this.markDirty = markDirty;
    }

    boolean hasIssues(long entryId) {
        final Entry entry = entries.get(entryId);
        return entry != null && (!entry.duplicates.isEmpty() || !entry.byproducts.isEmpty());
    }

    boolean isHighlighted(long entryId, int slot) {
        final Entry entry = entries.get(entryId);
        return entry != null && (entry.duplicates.get(slot) || entry.byproducts.get(slot));
    }

    void apply(long id, InterfaceWirelessEntry entry, BitSet changedSlots, World world) {
        if (changedSlots == null || entry == null) {
            remove(id);
            if (entry != null) indexEntry(entry, world);
            return;
        }
        if (isExcluded(entry)) return;
        for (int slot = changedSlots.nextSetBit(0); slot >= 0; slot = changedSlots.nextSetBit(slot + 1)) {
            replace(id, slot, entry.getPatternDetails(slot, world));
        }
    }

    void indexEntry(InterfaceWirelessEntry entry, World world) {
        if (isExcluded(entry)) return;
        for (int slot = 0; slot < entry.numSlots; slot++) {
            replace(entry.id, slot, entry.getPatternDetails(slot, world));
        }
    }

    private static boolean isExcluded(InterfaceWirelessEntry entry) {
        return entry.p2pOutput || GTSWNIntegration.isSharedMatrixAlias(entry.selfRep, entry.terminalVisible);
    }

    void remove(long id) {
        final Entry previous = entries.remove(id);
        if (previous == null) return;
        for (var output : previous.primaryOutputs.int2ObjectEntrySet()) {
            unlink(output.getValue(), id, output.getIntKey());
        }
    }

    void replace(long id, int slot, ICraftingPatternDetails details) {
        IAEStack<?> primary = null;
        boolean hasByproduct = false;
        if (details != null) {
            try {
                final IAEStack<?>[] outputs = details.getCondensedAEOutputs();
                if (outputs != null && outputs.length > 0) {
                    hasByproduct = !details.isCraftable() && hasMultipleOutputs(outputs);
                    if (outputs[0] != null && outputs[0].getStackSize() > 0) primary = outputs[0];
                }
            } catch (RuntimeException ignored) {
                hasByproduct = false;
            }
        }
        Entry entry = entries.get(id);
        if (entry == null) {
            if (primary == null && !hasByproduct) return;
            entry = new Entry();
            entries.put(id, entry);
        }
        entry.byproducts.set(slot, hasByproduct);
        final IAEStack<?> previous = entry.primaryOutputs.get(slot);
        if (Objects.equals(previous, primary)) return;
        if (previous != null) {
            entry.primaryOutputs.remove(slot);
            entry.duplicates.clear(slot);
            unlink(previous, id, slot);
        }
        if (primary == null) return;
        entry.primaryOutputs.put(slot, primary);
        final Set<PatternSlot> slots = producers.computeIfAbsent(primary, ignored -> new ObjectOpenHashSet<>(2));
        if (slots.size() == 1) updateOtherProducer(slots, true);
        if (!slots.isEmpty()) entry.duplicates.set(slot);
        slots.add(new PatternSlot(id, slot));
    }

    private static boolean hasMultipleOutputs(IAEStack<?>[] outputs) {
        int count = 0;
        for (IAEStack<?> output : outputs) {
            if (output != null && output.getStackSize() > 0 && ++count == 2) return true;
        }
        return false;
    }

    private void unlink(IAEStack<?> primary, long id, int slot) {
        final Set<PatternSlot> slots = producers.get(primary);
        slots.remove(new PatternSlot(id, slot));
        if (slots.isEmpty()) producers.remove(primary);
        else if (slots.size() == 1) updateOtherProducer(slots, false);
    }

    private void updateOtherProducer(Set<PatternSlot> slots, boolean duplicate) {
        final PatternSlot peer = slots.iterator()
            .next();
        final Entry entry = entries.get(peer.entryId);
        if (entry == null) return;
        entry.duplicates.set(peer.slot, duplicate);
        markDirty.accept(peer.entryId);
    }

    private static final class Entry {

        private final Int2ObjectMap<IAEStack<?>> primaryOutputs = new Int2ObjectOpenHashMap<>(4);
        private final BitSet duplicates = new BitSet();
        private final BitSet byproducts = new BitSet();
    }

    private record PatternSlot(long entryId, int slot) {}
}
