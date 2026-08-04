package com.cinekeyboard.assistant;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class KeyboardLayoutBuilder {

    public enum Mode { LETTERS, SYMBOLS }

    public interface Listener {
        void onKeyText(String text);
        void onBackspace();
        void onShiftToggle();
        void onLangSwitch();
        void onSymbolsToggle();
        void onSpace();
        void onEnter();
        void onEmojiToggle();
        void onMenuOpen();
        void onMicPress();
        void onAiFix();
    }

    private static final String EN_ROW1 = "qwertyuiop";
    private static final String EN_ROW2 = "asdfghjkl";
    private static final String EN_ROW3 = "zxcvbnm";

    private static final String RU_ROW1 = "йцукенгшщзхъ";
    private static final String RU_ROW2 = "фывапролджэ";
    private static final String RU_ROW3 = "ячсмитьбю";

    private static final String SYM_ROW1 = "1234567890";
    private static final String SYM_ROW2 = "-/:;()₽&@\"";
    private static final String SYM_ROW3 = ".,?!'";

    public static View build(Context ctx, String lang, Mode mode, boolean shift,
                              int bgColor, int keyColor, int accentColor, Listener listener) {

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgColor);
        int pad = dp(ctx, 6);
        root.setPadding(pad, pad, pad, pad);

        // --- Toolbar row ---
        root.addView(buildToolbar(ctx, keyColor, accentColor, listener));

        String row1, row2, row3;
        if (mode == Mode.SYMBOLS) {
            row1 = SYM_ROW1;
            row2 = SYM_ROW2;
            row3 = SYM_ROW3;
        } else if (lang.equals("ru")) {
            row1 = RU_ROW1;
            row2 = RU_ROW2;
            row3 = RU_ROW3;
        } else {
            row1 = EN_ROW1;
            row2 = EN_ROW2;
            row3 = EN_ROW3;
        }

        boolean upper = mode == Mode.LETTERS && shift;

        root.addView(buildCharRow(ctx, row1, upper, keyColor, listener));
        root.addView(buildInsetRow(ctx, row2, upper, keyColor, listener, 0.5f));

        // Row 3 with shift/backspace on the ends (letters mode only)
        LinearLayout row3Layout = new LinearLayout(ctx);
        row3Layout.setOrientation(LinearLayout.HORIZONTAL);
        row3Layout.setLayoutParams(rowParams());

        if (mode == Mode.LETTERS) {
            Button shiftBtn = makeSpecialKey(ctx, shift ? "⇧" : "⇧", keyColor, 1.3f);
            if (shift) shiftBtn.setTextColor(accentColor);
            shiftBtn.setOnClickListener(v -> listener.onShiftToggle());
            row3Layout.addView(shiftBtn);
        } else {
            Button placeholder = makeSpecialKey(ctx, "#+=", keyColor, 1.3f);
            placeholder.setOnClickListener(v -> {}); // symbols page 2 - reserved for future
            row3Layout.addView(placeholder);
        }

        for (char c : row3.toCharArray()) {
            String s = String.valueOf(upper ? Character.toUpperCase(c) : c);
            row3Layout.addView(makeCharKey(ctx, s, keyColor, 1f, listener));
        }

        Button backspaceBtn = makeSpecialKey(ctx, "⌫", keyColor, 1.3f);
        backspaceBtn.setOnClickListener(v -> listener.onBackspace());
        row3Layout.addView(backspaceBtn);

        root.addView(row3Layout);

        // --- Bottom row: mode switch, lang/emoji, space, enter ---
        LinearLayout bottomRow = new LinearLayout(ctx);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setLayoutParams(rowParams());

        Button modeBtn = makeSpecialKey(ctx, mode == Mode.SYMBOLS ? "ABC" : "123", keyColor, 1.3f);
        modeBtn.setOnClickListener(v -> listener.onSymbolsToggle());
        bottomRow.addView(modeBtn);

        Button emojiBtn = makeSpecialKey(ctx, "☺", keyColor, 1f);
        emojiBtn.setOnClickListener(v -> listener.onEmojiToggle());
        bottomRow.addView(emojiBtn);

        Button langBtn = makeSpecialKey(ctx, lang.equals("ru") ? "EN" : "RU", keyColor, 1f);
        langBtn.setOnClickListener(v -> listener.onLangSwitch());
        bottomRow.addView(langBtn);

        Button spaceBtn = makeSpecialKey(ctx, lang.equals("ru") ? "пробел" : "space", keyColor, 4f);
        spaceBtn.setOnClickListener(v -> listener.onSpace());
        bottomRow.addView(spaceBtn);

        Button enterBtn = makeSpecialKey(ctx, "⏎", accentColor, 1.4f);
        enterBtn.setTextColor(Color.WHITE);
        enterBtn.setOnClickListener(v -> listener.onEnter());
        bottomRow.addView(enterBtn);

        root.addView(bottomRow);

        return root;
    }

    private static View buildToolbar(Context ctx, int keyColor, int accentColor, Listener listener) {
        LinearLayout toolbar = new LinearLayout(ctx);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 34));
        lp.bottomMargin = dp(ctx, 4);
        toolbar.setLayoutParams(lp);

        TextView menuBtn = makeToolbarIcon(ctx, "⋯", keyColor);
        menuBtn.setOnClickListener(v -> listener.onMenuOpen());
        toolbar.addView(menuBtn);

        TextView micBtn = makeToolbarIcon(ctx, "🎤", keyColor);
        micBtn.setOnClickListener(v -> listener.onMicPress());
        toolbar.addView(micBtn);

        TextView aiBtn = makeToolbarIcon(ctx, "✨ ИИ", keyColor);
        aiBtn.setTextColor(accentColor);
        aiBtn.setOnClickListener(v -> listener.onAiFix());
        toolbar.addView(aiBtn);

        return toolbar;
    }

    private static TextView makeToolbarIcon(Context ctx, String label, int bgColor) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(14);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        lp.setMarginEnd(dp(ctx, 4));
        tv.setLayoutParams(lp);
        tv.setBackground(roundedDrawable(bgColor, dp(ctx, 8)));
        return tv;
    }

    private static View buildCharRow(Context ctx, String chars, boolean upper, int keyColor, Listener listener) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(rowParams());
        for (char c : chars.toCharArray()) {
            String s = String.valueOf(upper ? Character.toUpperCase(c) : c);
            row.addView(makeCharKey(ctx, s, keyColor, 1f, listener));
        }
        return row;
    }

    private static View buildInsetRow(Context ctx, String chars, boolean upper, int keyColor,
                                       Listener listener, float sideInset) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(rowParams());

        View leftSpacer = new View(ctx);
        leftSpacer.setLayoutParams(new LinearLayout.LayoutParams(0, 0, sideInset));
        row.addView(leftSpacer);

        for (char c : chars.toCharArray()) {
            String s = String.valueOf(upper ? Character.toUpperCase(c) : c);
            row.addView(makeCharKey(ctx, s, keyColor, 1f, listener));
        }

        View rightSpacer = new View(ctx);
        rightSpacer.setLayoutParams(new LinearLayout.LayoutParams(0, 0, sideInset));
        row.addView(rightSpacer);
        return row;
    }

    private static LinearLayout.LayoutParams rowParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        return lp;
    }

    private static Button makeCharKey(Context ctx, String text, int keyColor, float weight, Listener listener) {
        Button b = new Button(ctx);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(17);
        b.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(ctx, 44), weight);
        lp.setMargins(dp(ctx, 2), dp(ctx, 3), dp(ctx, 2), dp(ctx, 3));
        b.setLayoutParams(lp);
        b.setBackground(roundedDrawable(keyColor, dp(ctx, 8)));
        b.setStateListAnimator(null);
        // A plain click = exactly one commit per tap. Holding the button does
        // NOT repeat since no long-press/auto-repeat logic is attached here.
        b.setOnClickListener(v -> listener.onKeyText(text));
        return b;
    }

    private static Button makeSpecialKey(Context ctx, String text, int color, float weight) {
        Button b = new Button(ctx);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(ctx, 44), weight);
        lp.setMargins(dp(ctx, 2), dp(ctx, 3), dp(ctx, 2), dp(ctx, 3));
        b.setLayoutParams(lp);
        b.setBackground(roundedDrawable(color, dp(ctx, 8)));
        b.setStateListAnimator(null);
        return b;
    }

    private static GradientDrawable roundedDrawable(int color, int radius) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radius);
        return gd;
    }

    private static int dp(Context ctx, int value) {
        return (int) (value * ctx.getResources().getDisplayMetrics().density);
    }
}
