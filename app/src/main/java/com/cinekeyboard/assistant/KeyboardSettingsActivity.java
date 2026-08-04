package com.cinekeyboard.assistant;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KeyboardSettingsActivity extends AppCompatActivity {

    private RadioGroup radioGroupAiMode;
    private EditText editMood, editImportConfig;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_keyboard_settings);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnEnableKeyboard).setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));

        findViewById(R.id.btnChooseKeyboard).setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });

        Button btnLangRu = findViewById(R.id.btnLangRu);
        Button btnLangEn = findViewById(R.id.btnLangEn);
        btnLangRu.setOnClickListener(v -> {
            KeyboardPrefs.setLanguage(this, "ru");
            Toast.makeText(this, "Язык по умолчанию: русский", Toast.LENGTH_SHORT).show();
        });
        btnLangEn.setOnClickListener(v -> {
            KeyboardPrefs.setLanguage(this, "en");
            Toast.makeText(this, "Default language: English", Toast.LENGTH_SHORT).show();
        });

        radioGroupAiMode = findViewById(R.id.radioGroupAiMode);
        setupAiModeRadios();

        findViewById(R.id.btnThemeDefault).setOnClickListener(v ->
                applyTheme(0xFF2B2A38, 0xFF3A3947, 0xFF8E7CF2));
        findViewById(R.id.btnThemeBlue).setOnClickListener(v ->
                applyTheme(0xFF16213E, 0xFF1F2E4E, 0xFF4FA3E3));
        findViewById(R.id.btnThemeWarm).setOnClickListener(v ->
                applyTheme(0xFF3E2723, 0xFF4E362F, 0xFFE0A458));

        editMood = findViewById(R.id.editMood);
        findViewById(R.id.btnAiTheme).setOnClickListener(v -> requestAiTheme());

        findViewById(R.id.btnShareConfig).setOnClickListener(v -> shareConfig());

        editImportConfig = findViewById(R.id.editImportConfig);
        findViewById(R.id.btnImportConfig).setOnClickListener(v -> importConfig());
    }

    private void setupAiModeRadios() {
        String mode = KeyboardPrefs.getAiMode(this);
        int checkedId = R.id.radioOff;
        switch (mode) {
            case "grammar": checkedId = R.id.radioGrammar; break;
            case "professional": checkedId = R.id.radioProfessional; break;
            case "casual": checkedId = R.id.radioCasual; break;
            case "shorten": checkedId = R.id.radioShorten; break;
            case "expand": checkedId = R.id.radioExpand; break;
        }
        radioGroupAiMode.check(checkedId);

        radioGroupAiMode.setOnCheckedChangeListener((group, checkedId1) -> {
            String newMode = "off";
            if (checkedId1 == R.id.radioGrammar) newMode = "grammar";
            else if (checkedId1 == R.id.radioProfessional) newMode = "professional";
            else if (checkedId1 == R.id.radioCasual) newMode = "casual";
            else if (checkedId1 == R.id.radioShorten) newMode = "shorten";
            else if (checkedId1 == R.id.radioExpand) newMode = "expand";
            KeyboardPrefs.setAiMode(this, newMode);
        });
    }

    private void applyTheme(int bg, int key, int accent) {
        KeyboardPrefs.setTheme(this, bg, key, accent);
        Toast.makeText(this, "Тема применена", Toast.LENGTH_SHORT).show();
    }

    private void requestAiTheme() {
        String mood = editMood.getText().toString().trim();
        if (mood.isEmpty()) {
            Toast.makeText(this, "Опишите настроение сначала", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Подбираю палитру...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                KeyboardAiClient.ThemeSuggestion suggestion =
                        KeyboardAiClient.suggestTheme(WorkerConfig.WORKER_URL, mood);
                mainHandler.post(() -> applyTheme(suggestion.bgColor, suggestion.keyColor, suggestion.accentColor));
            } catch (Exception e) {
                mainHandler.post(() ->
                        Toast.makeText(this, "Не удалось подобрать тему. Проверьте интернет", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void shareConfig() {
        String config = KeyboardPrefs.exportConfig(this);
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, config);
        startActivity(Intent.createChooser(shareIntent, "Поделиться конфигом клавиатуры"));
    }

    private void importConfig() {
        String config = editImportConfig.getText().toString();
        if (KeyboardPrefs.importConfig(this, config)) {
            Toast.makeText(this, "Конфиг применён!", Toast.LENGTH_SHORT).show();
            recreate();
        } else {
            Toast.makeText(this, "Неверный формат конфига", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
