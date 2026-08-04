package com.cinekeyboard.assistant;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Map;

public class EmojiPanelBuilder {

    public interface Listener {
        void onEmojiPicked(String emoji);
        void onBackToKeys();
    }

    public static View build(Context ctx, int bgColor, int keyColor, int accentColor, Listener listener) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgColor);
        int pad = dp(ctx, 6);
        root.setPadding(pad, pad, pad, pad);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 260)));

        Map<String, String[]> categories = EmojiData.getCategories();

        ScrollView scrollBody = new ScrollView(ctx);
        scrollBody.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        GridLayout grid = new GridLayout(ctx);
        grid.setColumnCount(8);
        scrollBody.addView(grid);

        // Category tab bar
        HorizontalScrollView tabScroll = new HorizontalScrollView(ctx);
        tabScroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 38)));
        LinearLayout tabRow = new LinearLayout(ctx);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabScroll.addView(tabRow);

        for (Map.Entry<String, String[]> entry : categories.entrySet()) {
            TextView tab = new TextView(ctx);
            tab.setText(entry.getKey());
            tab.setTextSize(20);
            tab.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 42), dp(ctx, 38));
            tab.setLayoutParams(lp);
            tab.setOnClickListener(v -> populateGrid(ctx, grid, entry.getValue(), listener));
            tabRow.addView(tab);
        }

        root.addView(tabScroll);
        root.addView(scrollBody);

        TextView backBtn = new TextView(ctx);
        backBtn.setText("ABC ⌨");
        backBtn.setTextColor(Color.WHITE);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setTextSize(14);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 40));
        backLp.topMargin = dp(ctx, 4);
        backBtn.setLayoutParams(backLp);
        backBtn.setBackgroundColor(keyColor);
        backBtn.setOnClickListener(v -> listener.onBackToKeys());
        root.addView(backBtn);

        // Populate first category by default
        String firstKey = categories.keySet().iterator().next();
        populateGrid(ctx, grid, categories.get(firstKey), listener);

        return root;
    }

    private static void populateGrid(Context ctx, GridLayout grid, String[] emoji, Listener listener) {
        grid.removeAllViews();
        for (String e : emoji) {
            TextView tv = new TextView(ctx);
            tv.setText(e);
            tv.setTextSize(22);
            tv.setGravity(Gravity.CENTER);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = dp(ctx, 40);
            lp.height = dp(ctx, 40);
            tv.setLayoutParams(lp);
            tv.setOnClickListener(v -> listener.onEmojiPicked(e));
            grid.addView(tv);
        }
    }

    private static int dp(Context ctx, int value) {
        return (int) (value * ctx.getResources().getDisplayMetrics().density);
    }
}
