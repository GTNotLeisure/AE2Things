package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.util.IChatComponent;

import com.asdflj.ae2thing.integration.Compat;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.crossmod.ae2.ChatComponentGhostCircuitSuffix;

@SideOnly(Side.CLIENT)
public final class InterfaceCircuitSuffix {

    private static final Pattern NAME_CIRCUIT_LIST = Pattern
        .compile("(?<!\\S)([0-9]+(?:\\s*[,，]\\s*[0-9]+)+)(?=\\s|$)");
    private static final Pattern NAME_SINGLE_CIRCUIT = Pattern.compile("(?<!\\S)([0-9]+)(?=\\s|$)");

    private InterfaceCircuitSuffix() {}

    public static int parse(String serializedSuffix) {
        if (serializedSuffix == null || serializedSuffix.isEmpty()) {
            return CircuitMask.ZERO;
        }
        try {
            final int result = collect(IChatComponent.Serializer.func_150699_a(serializedSuffix));
            return result == 0 ? CircuitMask.UNKNOWN : result;
        } catch (Throwable ignored) {
            return CircuitMask.UNKNOWN;
        }
    }

    public static int mask(String serializedSuffix, String name) {
        final int named = parseNameCircuits(name);
        // An empty suffix supplies the default zero only when there is no explicit declaration.
        if (named != 0 && (serializedSuffix == null || serializedSuffix.isBlank())) return named;
        return CircuitMask.merge(parse(serializedSuffix), named);
    }

    public static int parseNameCircuits(String name) {
        if (name == null || name.isBlank()) return 0;

        final int listMask = parseLastMatch(NAME_CIRCUIT_LIST, name);
        if (listMask != 0) return listMask;
        return parseLastMatch(NAME_SINGLE_CIRCUIT, name);
    }

    private static int parseLastMatch(Pattern pattern, String name) {
        final Matcher matcher = pattern.matcher(name);
        int result = 0;
        while (matcher.find()) {
            final int mask = parseCircuitGroup(matcher.group(1));
            if (mask != 0) result = mask;
        }
        return result;
    }

    private static int parseCircuitGroup(String group) {
        int mask = 0;
        for (String value : group.split("\\s*[,，]\\s*")) {
            try {
                final int bit = CircuitMask.of(Integer.parseInt(value));
                if (bit == 0) return 0;
                mask |= bit;
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return mask;
    }

    private static int collect(IChatComponent component) {
        if (component == null || !Compat.gtGhostCircuitSuffix.isPresent()) return 0;
        if (component instanceof ChatComponentGhostCircuitSuffix suffix && suffix.circuitNumbers != null) {
            int mask = 0;
            for (final int number : suffix.circuitNumbers) {
                if (number > 0 && number <= CircuitMask.MAX_CIRCUIT) {
                    mask |= 1 << number;
                }
            }
            return mask;
        }

        final List<IChatComponent> siblings = component.getSiblings();
        if (siblings == null) return 0;
        int mask = 0;
        for (IChatComponent sibling : siblings) {
            mask |= collect(sibling);
        }
        return mask;
    }
}
