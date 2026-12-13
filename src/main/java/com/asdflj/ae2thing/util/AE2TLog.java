package com.asdflj.ae2thing.util;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import com.asdflj.ae2thing.common.AE2ThingConfig;

import appeng.util.Platform;

/**
 * Utility class for easier logging.
 * <br>
 * minimal copy of {@link appeng.core.AELog}
 */
public final class AE2TLog {

    private static final String PREFIX = "AE2T:";
    private static final String SERVER_SUFFIX = "S";
    private static final String CLIENT_SUFFIX = "C";

    private static final String DEFAULT_EXCEPTION_MESSAGE = "Exception: ";

    private static Logger getLogger() {
        final String loggerName = PREFIX + (Platform.isServer() ? SERVER_SUFFIX : CLIENT_SUFFIX);

        return LogManager.getLogger(loggerName);
    }

    public static boolean isLogEnabled() {
        return AE2ThingConfig.enableDebugLog;
    }

    public static void log(@NotNull final Level level, @NotNull final String message, final Object... params) {
        if (AE2TLog.isLogEnabled()) {
            final String formattedMessage = String.format(message, params);
            final Logger logger = getLogger();

            logger.log(level, formattedMessage);
        }
    }

    public static void log(@NotNull final Level level, @NotNull final Throwable exception, @NotNull String message,
        final Object... params) {
        if (AE2TLog.isLogEnabled()) {
            final String formattedMessage = String.format(message, params);
            final Logger logger = getLogger();

            logger.log(level, formattedMessage, exception);
        }
    }

    public static void debug(@NotNull final String format, final Object... params) {
        log(Level.DEBUG, format, params);
    }

    public static void info(@NotNull final String format, final Object... params) {
        log(Level.INFO, format, params);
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
