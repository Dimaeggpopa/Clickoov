package com.cinekeyboard.assistant;

import android.content.Intent;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CineKeyboardService extends InputMethodService
        implements KeyboardLayoutBuilder.Listener, EmojiPanelBuilder.Listener {

    /** Set while the voice-input trampoline activity is active, so it can hand text back. */
    public static VoiceResultCallback pendingVoiceCallback;

    public interface VoiceResultCallback {
        void onVoiceResult(String text);
    }

    private FrameLayout rootContainer;
    private boolean showingEmoji = false;
    private boolean shiftOn = false;
    private KeyboardLayoutBuilder.Mode mode = KeyboardLayoutBuilder.Mode.LETTERS;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Where to reach the same worker as the rest of the app.
    private static final String WORKER_URL = WorkerConfig.WORKER_URL;

    @Override
    public View onCreateInputView() {
        rootContainer = new FrameLayout(this);
        showingEmoji = false;
        rebuildView();
        return rootContainer;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        showingEmoji = false;
        shiftOn = false;
        mode = KeyboardLayoutBuilder.Mode.LETTERS;
        rebuildView();
    }

    private void rebuildView() {
        if (rootContainer == null) return;
        rootContainer.removeAllViews();

        String lang = KeyboardPrefs.getLanguage(this);
        int bg = KeyboardPrefs.getBgColor(this);
        int key = KeyboardPrefs.getKeyColor(this);
        int accent = KeyboardPrefs.getAccentColor(this);

        if (showingEmoji) {
            View emojiView = EmojiPanelBuilder.build(this, bg, key, accent, this);
            rootContainer.addView(emojiView);
        } else {
            View kbView = KeyboardLayoutBuilder.build(this, lang, mode, shiftOn, bg, key, accent, this);
            rootContainer.addView(kbView);
        }
    }

    // -----------------------------------------------------------------
    // KeyboardLayoutBuilder.Listener
    // -----------------------------------------------------------------

    @Override
    public void onKeyText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.commitText(text, 1);
        if (shiftOn) {
            shiftOn = false;
            rebuildView();
        }
    }

    @Override
    public void onBackspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence selected = ic.getSelectedText(0);
        if (selected != null && selected.length() > 0) {
            ic.commitText("", 1);
        } else {
            ic.deleteSurroundingText(1, 0);
        }
    }

    @Override
    public void onShiftToggle() {
        shiftOn = !shiftOn;
        rebuildView();
    }

    @Override
    public void onLangSwitch() {
        String current = KeyboardPrefs.getLanguage(this);
        KeyboardPrefs.setLanguage(this, current.equals("ru") ? "en" : "ru");
        rebuildView();
    }

    @Override
    public void onSymbolsToggle() {
        mode = (mode == KeyboardLayoutBuilder.Mode.LETTERS)
                ? KeyboardLayoutBuilder.Mode.SYMBOLS
                : KeyboardLayoutBuilder.Mode.LETTERS;
        rebuildView();
    }

    @Override
    public void onSpace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.commitText(" ", 1);
    }

    @Override
    public void onEnter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        EditorInfo info = getCurrentInputEditorInfo();
        int action = info != null ? (info.imeOptions & EditorInfo.IME_MASK_ACTION) : EditorInfo.IME_ACTION_NONE;

        boolean hasNoEnterFlag = info != null && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;

        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED && !hasNoEnterFlag) {
            ic.performEditorAction(action);
        } else {
            ic.commitText("\n", 1);
        }
    }

    @Override
    public void onEmojiToggle() {
        showingEmoji = !showingEmoji;
        rebuildView();
    }

    @Override
    public void onMenuOpen() {
        KeyboardOptionsMenu.show(this, rootContainer, new KeyboardOptionsMenu.MenuListener() {
            @Override
            public void onOpenSettings() {
                Intent i = new Intent(CineKeyboardService.this, KeyboardSettingsActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }

            @Override
            public void onOpenClipboard() {
                Intent i = new Intent(CineKeyboardService.this, KeyboardClipboardActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }

            @Override
            public void onPasteClip(String text) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) ic.commitText(text, 1);
            }

            @Override
            public void onToggleIncognito() {
                boolean now = !KeyboardPrefs.isIncognito(CineKeyboardService.this);
                KeyboardPrefs.setIncognito(CineKeyboardService.this, now);
                Toast.makeText(CineKeyboardService.this,
                        now ? "Инкогнито включено" : "Инкогнито выключено", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMicPress() {
        pendingVoiceCallback = text -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null && text != null) ic.commitText(text, 1);
        };
        Intent i = new Intent(this, VoiceInputTrampolineActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    @Override
    public void onAiFix() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        CharSequence before = ic.getTextBeforeCursor(2000, 0);
        String text = before != null ? before.toString() : "";
        if (text.trim().isEmpty()) {
            Toast.makeText(this, "Сначала напишите текст", Toast.LENGTH_SHORT).show();
            return;
        }

        String mode = KeyboardPrefs.getAiMode(this);
        if (mode.equals("off")) {
            Toast.makeText(this, "Включите режим ИИ в настройках клавиатуры", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "ИИ обрабатывает текст...", Toast.LENGTH_SHORT).show();
        final int textLen = text.length();

        executor.execute(() -> {
            try {
                String corrected = KeyboardAiClient.correctText(WORKER_URL, text, mode);
                mainHandler.post(() -> {
                    InputConnection ic2 = getCurrentInputConnection();
                    if (ic2 == null) return;
                    ic2.deleteSurroundingText(textLen, 0);
                    ic2.commitText(corrected, 1);
                });
            } catch (Exception e) {
                mainHandler.post(() ->
                        Toast.makeText(CineKeyboardService.this, "Не удалось: проверьте интернет", Toast.LENGTH_SHORT).show());
            }
        });
    }

    // -----------------------------------------------------------------
    // EmojiPanelBuilder.Listener
    // -----------------------------------------------------------------

    @Override
    public void onEmojiPicked(String emoji) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(emoji, 1);
    }

    @Override
    public void onBackToKeys() {
        showingEmoji = false;
        rebuildView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
