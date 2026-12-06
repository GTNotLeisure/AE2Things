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

    private static final Pattern NAME_CIRCUITS = Pattern.compile("(?:^|\\s)(\\d+(?:\\s*,\\s*\\d+)+)\\s*$");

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
        return CircuitMask.merge(parse(serializedSuffix), parseNameCircuits(name));
    }

    public static int parseNameCircuits(String name) {
        if (name == null || name.isEmpty()) return 0;

        final Matcher matcher = NAME_CIRCUITS.matcher(name);
        if (!matcher.find()) return 0;

        int mask = 0;
        for (String value : matcher.group(1)
            .split("\\s*,\\s*")) {
            final int circuit;
            try {
                circuit = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return 0;
            }
            if (circuit < 0 || circuit > CircuitMask.MAX_CIRCUIT) return 0;
            mask |= CircuitMask.of(circuit);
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
