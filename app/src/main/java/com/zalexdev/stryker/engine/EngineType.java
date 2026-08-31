package com.zalexdev.stryker.engine;

import android.content.Context;
import android.os.Build;

import com.zalexdev.stryker.utils.Core;

public enum EngineType {
    CHROOT,
    ROOTLESS;

    public static final String PREF_KEY = "engine_type";

    public static EngineType active(Core core) {
        // Rootless (QEMU) is the default engine for all entry points. Only an
        // explicit, persisted CHROOT choice selects the legacy su path; absent
        // any preference we boot the VM.
        if (core == null) return ROOTLESS;
        String v = core.getString(PREF_KEY);
        if (v != null && v.equals(CHROOT.name())) return CHROOT;
        return ROOTLESS;
    }

    public static boolean isRootless(Core core) {
        return active(core) == ROOTLESS;
    }

    public static boolean isChosen(Core core) {
        if (core == null) return false;
        String v = core.getString(PREF_KEY);
        return v != null && !v.isEmpty();
    }

    public static void persist(Core core, EngineType type) {
        core.putString(PREF_KEY, type.name());
        try {
            java.io.File flag = RootlessPaths.activeFlag(core.context);
            if (type == ROOTLESS) {
                java.io.File dir = flag.getParentFile();
                if (dir != null && !dir.exists()) //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                try (java.io.FileWriter w = new java.io.FileWriter(flag, false)) { w.write("1"); }
            } else if (flag.exists()) {
                //noinspection ResultOfMethodCallIgnored
                flag.delete();
            }
        } catch (Exception ignored) {}
    }

    public static boolean rootlessSupported(Context context) {
        if (Build.SUPPORTED_ABIS == null) return false;
        for (String abi : Build.SUPPORTED_ABIS) {
            if ("arm64-v8a".equals(abi)) return true;
        }
        return false;
    }
}
