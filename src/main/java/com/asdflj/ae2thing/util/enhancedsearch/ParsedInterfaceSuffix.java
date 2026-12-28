package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;

import com.asdflj.ae2thing.integration.Compat;

import gregtech.crossmod.ae2.ChatComponentGhostCircuitSuffix;
import gregtech.crossmod.ae2.ChatComponentNonConsumedItemsSuffix;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public record ParsedInterfaceSuffix(String serialized, String text, int circuitMask, List<ItemStack> nonConsumedItems) {

    public static final ParsedInterfaceSuffix EMPTY = new ParsedInterfaceSuffix("", "", CircuitMask.ZERO, List.of());

    public static ParsedInterfaceSuffix parse(String serialized) {
        if (serialized == null || serialized.isEmpty()) return EMPTY;
        final List<ItemStack> items = new ObjectArrayList<>();
        final IChatComponent component;
        int circuits;
        try {
            component = IChatComponent.Serializer.func_150699_a(serialized);
            circuits = collect(component, items);
        } catch (RuntimeException | LinkageError ignored) {
            return new ParsedInterfaceSuffix(serialized, serialized, CircuitMask.UNKNOWN, List.of());
        }
        String text = serialized;
        try {
            if (component != null) text = component.getUnformattedText();
        } catch (RuntimeException | LinkageError ignored) {}
        return new ParsedInterfaceSuffix(
            serialized,
            text,
            circuits == 0 ? CircuitMask.UNKNOWN : circuits,
            items.isEmpty() ? List.of() : items);
    }

    public int maskForName(String name) {
        final int named = CircuitSuffixParser.parseNameCircuits(name);
        if (named != 0 && serialized.isBlank()) return named;
        return CircuitMask.merge(circuitMask, named);
    }

    private static int collect(IChatComponent component, List<ItemStack> items) {
        if (component == null) return 0;
        int mask = 0;
        if (Compat.gtGhostCircuitSuffix.isPresent() && component instanceof ChatComponentGhostCircuitSuffix ghost
            && ghost.circuitNumbers != null) {
            for (int number : ghost.circuitNumbers) mask |= CircuitMask.of(number);
        }
        if (Compat.gtNonConsumedItemsSuffix.isPresent() && component instanceof ChatComponentNonConsumedItemsSuffix nc
            && nc.items != null) {
            for (ItemStack item : nc.items) {
                if (item != null && item.getItem() != null) items.add(item);
            }
        }
        for (IChatComponent sibling : component.getSiblings()) mask |= collect(sibling, items);
        return mask;
    }
}
