package com.asdflj.ae2thing.util.enhancedsearch;

public final class CircuitMask {

    public static final int MAX_CIRCUIT = 24;
    public static final int ZERO = 1;
    public static final int ANY = (1 << (MAX_CIRCUIT + 1)) - 1;
    public static final int UNKNOWN = 1 << (MAX_CIRCUIT + 1);
    public static final int NONE_SPECIFIED = ZERO | UNKNOWN;
    public static final String PREFIX = "c:";
    public static final String ANY_SUFFIX = "*";
    public static final String ANY_TOKEN = PREFIX + ANY_SUFFIX;

    private CircuitMask() {}

    public static int of(int circuit) {
        if (circuit < 0 || circuit > MAX_CIRCUIT) return 0;
        return circuit == 0 ? ZERO : 1 << circuit;
    }

    public static Integer parse(String token) {
        if (token == null || !token.startsWith(PREFIX)) return null;

        final String body = token.substring(PREFIX.length());
        if (body.isEmpty()) return null;
        if (ANY_SUFFIX.equals(body)) return ANY;
        if (body.indexOf(',') >= 0) return null;

        final int circuit;
        try {
            circuit = Integer.parseInt(body);
        } catch (NumberFormatException e) {
            return null;
        }
        if (circuit < 0 || circuit > MAX_CIRCUIT) return null;
        return of(circuit);
    }

    public static boolean matches(int machineMask, int filter) {
        if (filter == ANY) return true;
        return (machineMask & filter) != 0;
    }

    public static int merge(int suffixMask, int nameMask) {
        final int named = nameMask & ANY;
        if (named != 0) return (suffixMask & ANY) | named;
        return suffixMask;
    }
}
