package com.cinekeyboard.assistant;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public class KeyboardOptionsMenu {

    public interface MenuListener {
        void onOpenSettings();
        void onOpenClipboard();
        void onPasteClip(String text);
        void onToggleIncognito();
    }

    public static void show(Context ctx, View anchor, MenuListener listener) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF1E1B3A);
        int pad = dp(ctx, 10);
        root.setPadding(pad, pad, pad, pad);

        PopupWindow popup = new PopupWindow(root,
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);

        root.addView(menuItem(ctx, "⚙️  Настройки клавиатуры", v -> {
            popup.dismiss();
            listener.onOpenSettings();
        }));

        root.addView(menuItem(ctx, "📋  Буфер обмена", v -> {
            popup.dismiss();
            listener.onOpenClipboard();
        }));

        boolean incognito = KeyboardPrefs.isIncognito(ctx);
        root.addView(menuItem(ctx, incognito ? "🕶️  Инкогнито: включено" : "🕶️  Инкогнито: выключено", v -> {
            listener.onToggleIncognito();
            popup.dismiss();
        }));

        // Quick-paste: last saved clips, tap to insert immediately
        List<KeyboardClipboard.Clip> clips = KeyboardClipboard.getClips(ctx);
        if (!clips.isEmpty()) {
            TextView label = new TextView(ctx);
            label.setText("Быстрая вставка:");
            label.setTextColor(0xFFC2BCE8);
            label.setTextSize(12);
            label.setPadding(0, dp(ctx, 8), 0, dp(ctx, 4));
            root.addView(label);

            ScrollView scroll = new ScrollView(ctx);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 120)));
            LinearLayout clipList = new LinearLayout(ctx);
            clipList.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(clipList);

            int count = 0;
            for (KeyboardClipboard.Clip clip : clips) {
                if (count++ >= 5) break;
                String preview = clip.text.length() > 40 ? clip.text.substring(0, 40) + "…" : clip.text;
                clipList.addView(menuItem(ctx, "📎 " + preview, v -> {
                    listener.onPasteClip(clip.text);
                    popup.dismiss();
                }));
            }
            root.addView(scroll);
        }

        popup.showAtLocation(anchor, Gravity.BOTTOM, 0, 0);
    }

    private static TextView menuItem(Context ctx, String text, View.OnClickListener onClick) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(14);
        tv.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        tv.setOnClickListener(onClick);
        return tv;
    }

    private static int dp(Context ctx, int value) {
        return (int) (value * ctx.getResources().getDisplayMetrics().density);
    }
}
