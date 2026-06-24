package com.example.goodnote;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class Note implements Serializable {
    @Exclude
    private int id; // SQLite ID
    @Exclude
    private String documentId; // Firestore uses String IDs
    private String title;
    private String description;
    private String category;
    private long timestamp;
    private boolean pinned;
    private String userId;

    // Required empty constructor for Firebase
    public Note() {}

    public Note(String title, String description, String category) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.timestamp = System.currentTimeMillis();
        this.pinned = false;
    }

    // Constructor for SQLite
    public Note(int id, String title, String description, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.timestamp = System.currentTimeMillis();
    }

    @Exclude
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @Exclude
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isPinned() { return pinned; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
