package com.example.goodnote;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FirebaseHelper {
    private FirebaseFirestore db;
    private CollectionReference notesRef;

    public FirebaseHelper() {
        try {
            db = FirebaseFirestore.getInstance();
            notesRef = db.collection("notes");
        } catch (IllegalStateException e) {
            // If not initialized, try to initialize it using the default options if available
            // This is a fallback, but MyApplication should handle this.
            e.printStackTrace();
        }
    }

    private CollectionReference getNotesRef() {
        if (notesRef == null) {
            db = FirebaseFirestore.getInstance();
            notesRef = db.collection("notes");
        }
        return notesRef;
    }

    public interface FirestoreCallback {
        void onCallback(List<Note> notes);
    }

    private String getCurrentUserId() {
        return FirebaseAuth.getInstance().getCurrentUser() != null ? 
                FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
    }

    public void addNote(Note note, OnNoteAddedListener listener) {
        note.setUserId(getCurrentUserId());
        getNotesRef().add(note).addOnSuccessListener(documentReference -> {
            note.setDocumentId(documentReference.getId());
            if (listener != null) listener.onAdded(documentReference.getId());
        });
    }

    public interface OnNoteAddedListener {
        void onAdded(String id);
    }

    public void updateNote(Note note) {
        if (note.getDocumentId() != null) {
            note.setUserId(getCurrentUserId());
            getNotesRef().document(note.getDocumentId()).set(note);
        }
    }

    public void getNotesByCategory(String category, FirestoreCallback callback) {
        getNotesRef().whereEqualTo("userId", getCurrentUserId())
                .whereEqualTo("category", category)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Note> noteList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Note note = document.toObject(Note.class);
                            note.setDocumentId(document.getId());
                            noteList.add(note);
                        }
                        callback.onCallback(noteList);
                    } else {
                        // Log failure
                        if (task.getException() != null) {
                            task.getException().printStackTrace();
                        }
                        callback.onCallback(new ArrayList<>());
                    }
                });
    }

    public void deleteNote(String documentId) {
        getNotesRef().document(documentId).delete();
    }
}