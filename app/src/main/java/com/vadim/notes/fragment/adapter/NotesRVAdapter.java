package com.vadim.notes.fragment.adapter;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vadim.notes.R;
import com.vadim.notes.model.Note;
import com.vadim.notes.model.NoteTag;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NotesRVAdapter extends RecyclerView.Adapter<NotesRVAdapter.NoteViewHolder> {

    public interface OnNoteActionListener {
        void onNoteClick(Note note);
        void onNoteDelete(Note note);
    }

    private List<Note> notes = new ArrayList<>();
    private final OnNoteActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public NotesRVAdapter(OnNoteActionListener listener) {
        this.listener = listener;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.tvTitle.setText(note.getTitle());
        holder.tvContent.setText(note.getContent());
        holder.tvDate.setText(dateFormat.format(note.getCreatedAt()));

        NoteTag tag = note.getTag();
        holder.tvTag.setText(tag.getDisplayName());
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(16f);
        bg.setColor(tag.getColor());
        holder.tvTag.setBackground(bg);
        holder.viewStripe.setBackgroundColor(tag.getColor());
        bg.setCornerRadius(24f);

        holder.itemView.setOnClickListener(v -> listener.onNoteClick(note));
        holder.btnDelete.setOnClickListener(v -> listener.onNoteDelete(note));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvTag, tvDate;
        ImageButton btnDelete;

        View viewStripe;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
            tvTag = itemView.findViewById(R.id.tvNoteTag);
            tvDate = itemView.findViewById(R.id.tvNoteDate);
            btnDelete = itemView.findViewById(R.id.btnDeleteNote);
            viewStripe = itemView.findViewById(R.id.viewTagStripe);
        }
    }
}