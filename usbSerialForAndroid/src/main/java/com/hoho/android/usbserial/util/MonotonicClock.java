package com.hoho.android.usbserial.util;

public final class MonotonicClock {

    private static final long NS_PER_MS = 1_000_000;

    private MonotonicClock() {
    }

    public static long millis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
