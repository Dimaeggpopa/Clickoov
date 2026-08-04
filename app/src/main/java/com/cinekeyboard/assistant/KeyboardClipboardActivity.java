package com.cinekeyboard.assistant;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import java.util.List;

public class KeyboardClipboardActivity extends AppCompatActivity {

    private RecyclerView recyclerList;
    private TextView txtEmpty;
    private EditText editNewClip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_keyboard_clipboard);

        recyclerList = findViewById(R.id.recyclerList);
        txtEmpty = findViewById(R.id.txtEmpty);
        editNewClip = findViewById(R.id.editNewClip);
        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnClear = findViewById(R.id.btnClear);
        ImageButton btnAddClip = findViewById(R.id.btnAddClip);

        recyclerList.setLayoutManager(new LinearLayoutManager(this));

        btnBack.setOnClickListener(v -> finish());
        btnClear.setOnClickListener(v -> {
            KeyboardClipboard.clearAll(this);
            refresh();
        });
        btnAddClip.setOnClickListener(v -> {
            String text = editNewClip.getText().toString().trim();
            if (!TextUtils.isEmpty(text)) {
                KeyboardClipboard.addClip(this, text);
                editNewClip.setText("");
                refresh();
            }
        });

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<KeyboardClipboard.Clip> clips = KeyboardClipboard.getClips(this);
        KeyboardClipAdapter adapter = new KeyboardClipAdapter(this, clips, text -> {
            KeyboardClipboard.removeClip(this, text);
            refresh();
        });
        recyclerList.setAdapter(adapter);
        txtEmpty.setVisibility(clips.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
