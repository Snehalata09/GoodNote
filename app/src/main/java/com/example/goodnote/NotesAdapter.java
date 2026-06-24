package com.example.goodnote;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private List<Note> notes;
    private List<Note> allNotes;
    private OnNoteListener onNoteListener;

    public interface OnNoteListener {
        void onEditClick(Note note);
        void onDeleteClick(Note note);
        void onPinClick(Note note);
    }

    public NotesAdapter(List<Note> notes, OnNoteListener onNoteListener) {
        this.allNotes = new ArrayList<>(notes);
        this.notes = notes;
        this.onNoteListener = onNoteListener;
        sortNotes();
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
        holder.title.setText(note.getTitle());
        holder.description.setText(note.getDescription());
        
        // Format Timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.timestamp.setText(sdf.format(new Date(note.getTimestamp())));

        // Pin Visibility & Icon
        holder.pinIndicator.setVisibility(note.isPinned() ? View.VISIBLE : View.GONE);
        holder.pinActionIcon.setAlpha(note.isPinned() ? 1.0f : 0.4f);

        holder.editIcon.setOnClickListener(v -> onNoteListener.onEditClick(note));
        holder.deleteIcon.setOnClickListener(v -> onNoteListener.onDeleteClick(note));
        holder.pinActionIcon.setOnClickListener(v -> onNoteListener.onPinClick(note));
        holder.itemView.setOnClickListener(v -> onNoteListener.onEditClick(note));

        // Stagger entrance delay for first few items for cascading visual effect
        long delay = position < 6 ? position * 80L : 0L;
        AnimationHelper.slideInFromBottom(holder.itemView, delay);

        // Tactile Press Animations
        AnimationHelper.addPressEffect(holder.itemView);
        AnimationHelper.addPressEffect(holder.editIcon);
        AnimationHelper.addPressEffect(holder.deleteIcon);
        AnimationHelper.addPressEffect(holder.pinActionIcon);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public void updateData(List<Note> newNotes) {
        this.allNotes = new ArrayList<>(newNotes);
        this.notes = newNotes;
        sortNotes();
        notifyDataSetChanged();
    }

    public void filter(String query) {
        List<Note> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(allNotes);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (Note note : allNotes) {
                if (note.getTitle().toLowerCase().contains(lowerCaseQuery) || 
                    note.getDescription().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(note);
                }
            }
        }
        this.notes = filteredList;
        sortNotes();
        notifyDataSetChanged();
    }

    private void sortNotes() {
        Collections.sort(notes, (n1, n2) -> {
            if (n1.isPinned() != n2.isPinned()) {
                return n1.isPinned() ? -1 : 1;
            }
            return Long.compare(n2.getTimestamp(), n1.getTimestamp());
        });
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, timestamp;
        ImageView editIcon, deleteIcon, pinIndicator, pinActionIcon;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.noteTitle);
            description = itemView.findViewById(R.id.noteDescription);
            timestamp = itemView.findViewById(R.id.noteTimestamp);
            editIcon = itemView.findViewById(R.id.editIcon);
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
            pinIndicator = itemView.findViewById(R.id.pinIcon);
            pinActionIcon = itemView.findViewById(R.id.pinActionIcon);
        }
    }
}