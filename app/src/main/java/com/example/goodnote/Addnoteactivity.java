package com.example.goodnote;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Addnoteactivity extends AppCompatActivity {

    private EditText desc, heading;
    private FirebaseHelper firebaseHelper;
    private String currentCategory;
    private Note noteToEdit;
    private boolean isEditMode = false;
    
    private final Handler autoSaveHandler = new Handler();
    private final Runnable autoSaveRunnable = this::saveNote;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_addnoteactivity);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseHelper = new FirebaseHelper();
        desc = findViewById(R.id.description);
        heading = findViewById(R.id.titleedittext);
        MaterialButton Save = findViewById(R.id.save);
        TextView pageTitle = findViewById(R.id.pageTitle);

        noteToEdit = (Note) getIntent().getSerializableExtra("note_to_edit");
        if (noteToEdit != null) {
            isEditMode = true;
            currentCategory = noteToEdit.getCategory();
            heading.setText(noteToEdit.getTitle());
            desc.setText(noteToEdit.getDescription());
            Save.setText(R.string.save_note);
            if (pageTitle != null) pageTitle.setText(R.string.edit_note);
        } else {
            currentCategory = getIntent().getStringExtra("category");
            if (currentCategory == null) currentCategory = "General";
        }

        setupAutoSave();

        // Apply Entrance Animations
        AnimationHelper.slideInFromBottom(pageTitle, 100);
        AnimationHelper.slideInFromBottom(heading, 200);
        AnimationHelper.slideInFromBottom(desc, 300);
        AnimationHelper.slideInFromBottom(Save, 400);

        // Apply Tactile Touch Animation
        AnimationHelper.addPressEffect(Save);

        Save.setOnClickListener(view -> {
            saveNote();
            finish();
        });
    }

    private void setupAutoSave() {
        TextWatcher autoSaveWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                autoSaveHandler.removeCallbacks(autoSaveRunnable);
                autoSaveHandler.postDelayed(autoSaveRunnable, 1500); // Save after 1.5s of no typing
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        heading.addTextChangedListener(autoSaveWatcher);
        desc.addTextChangedListener(autoSaveWatcher);
    }

    private void saveNote() {
        String title = heading.getText().toString().trim();
        String descriptionText = desc.getText().toString().trim();

        if (title.isEmpty() && descriptionText.isEmpty()) return;

        if (isEditMode && noteToEdit != null) {
            noteToEdit.setTitle(title);
            noteToEdit.setDescription(descriptionText);
            noteToEdit.setTimestamp(System.currentTimeMillis());
            firebaseHelper.updateNote(noteToEdit);
        } else if (!isEditMode && !title.isEmpty()) {
            // Create new note
            noteToEdit = new Note(title, descriptionText, currentCategory);
            isEditMode = true; // Set this early to prevent duplicate additions
            firebaseHelper.addNote(noteToEdit, id -> {
                if (noteToEdit != null) noteToEdit.setDocumentId(id);
            });
            Toast.makeText(this, "Note started...", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        autoSaveHandler.removeCallbacks(autoSaveRunnable);
        saveNote(); // Final save when leaving
    }
}