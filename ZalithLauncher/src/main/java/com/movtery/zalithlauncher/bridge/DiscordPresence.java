package com.movtery.zalithlauncher.bridge;

public final class DiscordPresence {
    static {
        NativeLibraryLoader.loadDiscordLib();
        NativeLibraryLoader.loadDoctorCraftDiscordLib();
    }

    private DiscordPresence() {}

    public static native void nativeStart(String version);
    public static native void nativeStop();

    public static void start(String version) {
        nativeStart(version);
    }

    public static void stop() {
        nativeStop();
    }
}
