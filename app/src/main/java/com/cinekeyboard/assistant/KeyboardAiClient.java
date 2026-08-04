package com.cinekeyboard.assistant;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Calls the same Cloudflare Worker as the rest of the app, in two new modes:
 * "correct" (fix/rewrite text in a chosen style) and "theme_suggest" (turn a
 * mood word into a keyboard color palette). See /cloudflare-worker.js.
 */
public class KeyboardAiClient {

    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 20000;

    public static class ThemeSuggestion {
        public final int bgColor, keyColor, accentColor;

        public ThemeSuggestion(int bgColor, int keyColor, int accentColor) {
            this.bgColor = bgColor;
            this.keyColor = keyColor;
            this.accentColor = accentColor;
        }
    }

    /** mode: "grammar" | "professional" | "casual" | "shorten" | "expand" */
    public static String correctText(String workerUrl, String text, String mode) throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("mode", "correct");
            body.put("style", mode);
            body.put("text", text);
        } catch (Exception e) {
            throw new IOException("Failed to build request", e);
        }
        JSONObject response = post(workerUrl, body);
        String result = response.optString("result", "");
        if (result.isEmpty()) throw new IOException("Empty correction result");
        return result;
    }

    public static ThemeSuggestion suggestTheme(String workerUrl, String moodText) throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("mode", "theme_suggest");
            body.put("text", moodText);
        } catch (Exception e) {
            throw new IOException("Failed to build request", e);
        }
        JSONObject response = post(workerUrl, body);
        try {
            int bg = android.graphics.Color.parseColor(response.getString("bg"));
            int key = android.graphics.Color.parseColor(response.getString("key"));
            int accent = android.graphics.Color.parseColor(response.getString("accent"));
            return new ThemeSuggestion(bg, key, accent);
        } catch (Exception e) {
            throw new IOException("Invalid theme response", e);
        }
    }

    private static JSONObject post(String workerUrl, JSONObject body) throws IOException {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(workerUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String responseText = readStream(is);

            if (code < 200 || code >= 300) {
                throw new IOException("Server error " + code + ": " + responseText);
            }
            return new JSONObject(responseText);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Request failed", e);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String readStream(InputStream is) throws IOException {
        if (is == null) return "";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = is.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        return baos.toString("UTF-8");
    }
}
