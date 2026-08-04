package com.cinekeyboard.assistant;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Persistent clipboard history for the keyboard. Entries stay saved until the
 * user deletes them (not cleared automatically). Local storage for now -
 * cross-device cloud sync via Cloudflare is planned as a follow-up.
 */
public class KeyboardClipboard {

    private static final String PREFS_NAME = "cinekeyboard_prefs";
    private static final String KEY_CLIPS = "kb_clips_json";
    private static final int LIMIT = 200;

    public static class Clip {
        public final String text;
        public final long timestamp;

        public Clip(String text, long timestamp) {
            this.text = text;
            this.timestamp = timestamp;
        }
    }

    public static void addClip(Context context, String text) {
        if (text == null || text.trim().isEmpty()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_CLIPS, "[]"));

            // Avoid exact duplicates piling up - move existing one to the top instead.
            JSONArray updated = new JSONArray();
            JSONObject entry = new JSONObject();
            entry.put("text", text);
            entry.put("timestamp", System.currentTimeMillis());
            updated.put(entry);

            for (int i = 0; i < arr.length() && updated.length() < LIMIT; i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!o.optString("text", "").equals(text)) {
                    updated.put(o);
                }
            }
            prefs.edit().putString(KEY_CLIPS, updated.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static List<Clip> getClips(Context context) {
        List<Clip> result = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_CLIPS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                result.add(new Clip(o.optString("text", ""), o.optLong("timestamp", 0)));
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    public static void removeClip(Context context, String text) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_CLIPS, "[]"));
            JSONArray updated = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!o.optString("text", "").equals(text)) {
                    updated.put(o);
                }
            }
            prefs.edit().putString(KEY_CLIPS, updated.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static void clearAll(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().remove(KEY_CLIPS).apply();
    }
}
