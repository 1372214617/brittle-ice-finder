package com.brittleice.xray;

public final class BrittleIceConfigureContext {
    private static BrittleIceMode pendingMode;

    private BrittleIceConfigureContext() {
    }

    public static void setPendingMode(BrittleIceMode mode) {
        pendingMode = mode;
    }

    public static BrittleIceMode consumePendingMode() {
        BrittleIceMode mode = pendingMode;
        pendingMode = null;
        return mode;
    }
}
