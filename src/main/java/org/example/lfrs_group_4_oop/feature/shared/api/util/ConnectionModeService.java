package org.example.lfrs_group_4_oop.feature.shared.api.util;

import java.util.prefs.Preferences;

/**
 * Persists and applies the desktop client's backend connection mode.
 */
public final class ConnectionModeService {

    private static final String PREF_KEY_ONLINE_MODE = "onlineMode";
    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(ConnectionModeService.class);

    private ConnectionModeService() {
        // Utility class
    }

    public static void applySavedMode() {
        applyMode(isOnlineMode());
    }

    public static boolean isOnlineMode() {
        return PREFERENCES.getBoolean(PREF_KEY_ONLINE_MODE, true);
    }

    public static boolean isOfflineMode() {
        return !isOnlineMode();
    }

    public static void setOnlineMode(boolean onlineMode) {
        PREFERENCES.putBoolean(PREF_KEY_ONLINE_MODE, onlineMode);
        applyMode(onlineMode);
    }

    public static String getModeLabel() {
        return isOnlineMode() ? "Uses cloud server and Gemini 3.5" : "Uses this device and local LLM";
    }

    private static void applyMode(boolean onlineMode) {
        System.setProperty("LFRS_CLIENT_MODE", Boolean.toString(onlineMode));
    }
}
