package com.asdflj.ae2thing.client.gui;

import java.util.BitSet;
import java.util.Map;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEStack;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

final class PatternCheckIndex {

    private final Long2ObjectMap<BitSet> highlights = new Long2ObjectOpenHashMap<>();

    boolean hasIssues(long entryId) {
        return this.highlights.containsKey(entryId);
    }

    boolean isHighlighted(long entryId, int slot) {
        final BitSet slots = this.highlights.get(entryId);
        return slots != null && slots.get(slot);
    }

    private void highlight(long entryId, int slot) {
        this.highlights.computeIfAbsent(entryId, ignored -> new BitSet())
            .set(slot);
    }

    static final class Builder {

        private final PatternCheckIndex index = new PatternCheckIndex();
        // AE stack equality compares resource identity (including NBT), not the output amount.
        private final Map<IAEStack<?>, PatternSlot> firstSlots = new Object2ObjectOpenHashMap<>();

        void add(long entryId, int slot, ICraftingPatternDetails details) {
            if (details == null) return;
            final IAEStack<?>[] outputs = details.getCondensedAEOutputs();
            if (outputs == null || outputs.length == 0) return;

            if (!details.isCraftable()) {
                int outputCount = 0;
                for (IAEStack<?> output : outputs) {
                    if (output != null && output.getStackSize() > 0 && ++outputCount == 2) {
                        this.index.highlight(entryId, slot);
                        break;
                    }
                }
            }

            final IAEStack<?> primary = outputs[0];
            if (primary == null || primary.getStackSize() <= 0) return;
            final PatternSlot first = this.firstSlots.putIfAbsent(primary, new PatternSlot(entryId, slot));
            if (first != null) {
                this.index.highlight(first.entryId(), first.slot());
                this.index.highlight(entryId, slot);
            }
        }

        PatternCheckIndex build() {
            return this.index;
        }
    }

    private record PatternSlot(long entryId, int slot) {}
}
