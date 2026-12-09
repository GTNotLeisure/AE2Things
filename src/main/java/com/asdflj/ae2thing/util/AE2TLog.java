package com.asdflj.ae2thing.util;

import org.apache.logging.log4j.Level;
import org.jetbrains.annotations.NotNull;

import appeng.core.AELog;

/**
 * Utility class for easier logging.
 * <br>
 * minimal copy of {@link AELog}
 */
public final class AE2TLog {

    private static final String PREFIX = "[AE2Thing]";

    private static final String DEFAULT_EXCEPTION_MESSAGE = "Exception: ";

    public static void log(@NotNull final Level level, @NotNull final String message, final Object... params) {
        AELog.log(level, PREFIX + message, params);
    }

    public static void log(@NotNull final Level level, @NotNull final Throwable exception, @NotNull String message,
        final Object... params) {
        AELog.log(level, exception, PREFIX + message, params);
    }

    public static void debug(@NotNull final String format, final Object... params) {
        log(Level.DEBUG, format, params);
    }

    public static void warn(@NotNull final String format, final Object... params) {
        log(Level.WARN, format, params);
    }

    public static void error(@NotNull final String format, final Object... params) {
        log(Level.ERROR, format, params);
    }

    public static void error(@NotNull final Throwable exception) {
        log(Level.ERROR, exception, DEFAULT_EXCEPTION_MESSAGE);
    }

    public static void error(@NotNull final Throwable exception, @NotNull final String format, final Object... params) {
        log(Level.ERROR, exception, format, params);
    }
}
