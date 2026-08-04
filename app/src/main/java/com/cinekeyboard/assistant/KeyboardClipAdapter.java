package com.cinekeyboard.assistant;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import java.util.List;

public class KeyboardClipAdapter extends RecyclerView.Adapter<KeyboardClipAdapter.Holder> {

    public interface OnRemoveListener {
        void onRemove(String text);
    }

    private final Context context;
    private final List<KeyboardClipboard.Clip> clips;
    private final OnRemoveListener listener;

    public KeyboardClipAdapter(Context context, List<KeyboardClipboard.Clip> clips, OnRemoveListener listener) {
        this.context = context;
        this.clips = clips;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_keyboard_clip, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        KeyboardClipboard.Clip clip = clips.get(position);
        holder.txtClipText.setText(clip.text);
        holder.btnRemoveClip.setOnClickListener(v -> listener.onRemove(clip.text));
    }

    @Override
    public int getItemCount() {
        return clips.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView txtClipText;
        android.widget.ImageButton btnRemoveClip;

        Holder(@NonNull View itemView) {
            super(itemView);
            txtClipText = itemView.findViewById(R.id.txtClipText);
            btnRemoveClip = itemView.findViewById(R.id.btnRemoveClip);
        }
    }
}
