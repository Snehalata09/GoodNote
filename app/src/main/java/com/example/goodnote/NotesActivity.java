package com.example.goodnote;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NotesActivity extends AppCompatActivity implements NotesAdapter.OnNoteListener {

    private TextView noNotesText;
    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private FirebaseHelper firebaseHelper;
    private String currentCategory;
    private EditText searchEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notes);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseHelper = new FirebaseHelper();
        TextView categoryTitle = findViewById(R.id.categoryTitle);
        noNotesText = findViewById(R.id.noNotesText);
        recyclerView = findViewById(R.id.notesRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        FloatingActionButton addButton = findViewById(R.id.addButton);

        currentCategory = getIntent().getStringExtra("category");
        if (currentCategory == null) currentCategory = "General";

        categoryTitle.setText(currentCategory + " " + getString(R.string.notes));

        setupRecyclerView();
        setupSearch();

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(NotesActivity.this, Addnoteactivity.class);
            intent.putExtra("category", currentCategory);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filter(s.toString());
                    
                    if (adapter.getItemCount() == 0) {
                        if (s.toString().isEmpty()) {
                            noNotesText.setText(R.string.no_notes_yet);
                        } else {
                            noNotesText.setText(R.string.note_not_found);
                        }
                        noNotesText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        noNotesText.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        firebaseHelper.getNotesByCategory(currentCategory, notes -> {
            if (notes.isEmpty()) {
                noNotesText.setText(R.string.no_notes_yet);
                noNotesText.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                noNotesText.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                adapter.updateData(notes);
            }
        });
    }

    @Override
    public void onEditClick(Note note) {
        Intent intent = new Intent(NotesActivity.this, Addnoteactivity.class);
        intent.putExtra("note_to_edit", note);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Note note) {
        if (note.getDocumentId() != null) {
            firebaseHelper.deleteNote(note.getDocumentId());
            loadNotes(); // Refresh list
        }
    }

    @Override
    public void onPinClick(Note note) {
        note.setPinned(!note.isPinned());
        firebaseHelper.updateNote(note);
        adapter.updateData(new ArrayList<>(adapter.getItemCount())); // Force re-sort and refresh
        loadNotes(); // Better to just reload to keep synced
    }
}