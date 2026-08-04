package com.cinekeyboard.assistant;

import android.content.Context;
import android.content.SharedPreferences;

public class KeyboardPrefs {

    private static final String PREFS_NAME = "cinekeyboard_prefs";

    private static final String KEY_LANG = "kb_lang"; // "ru" or "en"
    private static final String KEY_BG_COLOR = "kb_bg_color";
    private static final String KEY_KEY_COLOR = "kb_key_color";
    private static final String KEY_ACCENT_COLOR = "kb_accent_color";
    private static final String KEY_AI_MODE = "kb_ai_mode"; // grammar / professional / casual / short / expand
    private static final String KEY_INCOGNITO = "kb_incognito";

    // Soft, eye-friendly defaults (muted lavender-grey, not a bright color scheme)
    public static final int DEFAULT_BG = 0xFF2B2A38;
    public static final int DEFAULT_KEY = 0xFF3A3947;
    public static final int DEFAULT_ACCENT = 0xFF8E7CF2;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getLanguage(Context c) {
        return prefs(c).getString(KEY_LANG, "ru");
    }

    public static void setLanguage(Context c, String lang) {
        prefs(c).edit().putString(KEY_LANG, lang).apply();
    }

    public static int getBgColor(Context c) {
        return prefs(c).getInt(KEY_BG_COLOR, DEFAULT_BG);
    }

    public static int getKeyColor(Context c) {
        return prefs(c).getInt(KEY_KEY_COLOR, DEFAULT_KEY);
    }

    public static int getAccentColor(Context c) {
        return prefs(c).getInt(KEY_ACCENT_COLOR, DEFAULT_ACCENT);
    }

    public static void setTheme(Context c, int bg, int key, int accent) {
        prefs(c).edit()
                .putInt(KEY_BG_COLOR, bg)
                .putInt(KEY_KEY_COLOR, key)
                .putInt(KEY_ACCENT_COLOR, accent)
                .apply();
    }

    public static void resetTheme(Context c) {
        setTheme(c, DEFAULT_BG, DEFAULT_KEY, DEFAULT_ACCENT);
    }

    public static String getAiMode(Context c) {
        return prefs(c).getString(KEY_AI_MODE, "off");
    }

    public static void setAiMode(Context c, String mode) {
        prefs(c).edit().putString(KEY_AI_MODE, mode).apply();
    }

    public static boolean isIncognito(Context c) {
        return prefs(c).getBoolean(KEY_INCOGNITO, false);
    }

    public static void setIncognito(Context c, boolean value) {
        prefs(c).edit().putBoolean(KEY_INCOGNITO, value).apply();
    }

    /** Serializes current theme+language+AI mode for sharing with a friend. */
    public static String exportConfig(Context c) {
        return "CINEAI_KB_CONFIG|" + getLanguage(c) + "|" + getBgColor(c) + "|"
                + getKeyColor(c) + "|" + getAccentColor(c) + "|" + getAiMode(c);
    }

    /** Returns true if the string was a valid config and was applied. */
    public static boolean importConfig(Context c, String config) {
        if (config == null) return false;
        String[] parts = config.trim().split("\\|");
        if (parts.length != 6 || !parts[0].equals("CINEAI_KB_CONFIG")) return false;
        try {
            setLanguage(c, parts[1]);
            setTheme(c, Integer.parseInt(parts[2]), Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
            setAiMode(c, parts[5]);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
