package com.company.platform.watchdog.util;

import java.util.Collection;

public final class SafeLogUtils {

    private SafeLogUtils() {
    }

    public static String nullSafe(String value) {
        return value == null ? "<null>" : value;
    }

    public static String nullSafeCollection(Collection<?> values) {
        return values == null ? "[]" : values.toString();
    }
}
