package com.example.notekeeperapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity implements NotesAdapter.Listener {
    private static final int REQ_ADD_EDIT = 1001;
    public static final String EXTRA_NOTE_ID = "extra_note_id";

    private NotesDao dao;
    private NotesAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dao = new NotesDao(this);
        adapter = new NotesAdapter(this);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditNoteActivity.class);
            startActivityForResult(i, REQ_ADD_EDIT);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        List<Note> list = dao.getAll();
        adapter.submitList(list);
    }

    @Override
    public void onClick(Note note) {
        Intent i = new Intent(this, AddEditNoteActivity.class);
        i.putExtra(EXTRA_NOTE_ID, note.getId());
        startActivityForResult(i, REQ_ADD_EDIT);
    }

    @Override
    public void onLongClick(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete note?")
                .setMessage(note.getTitle())
                .setPositiveButton("Delete", (d, w) -> { dao.delete(note.getId()); loadNotes(); })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEdit(Note note) {
        Intent i = new Intent(this, AddEditNoteActivity.class);
        i.putExtra(EXTRA_NOTE_ID, note.getId());
        startActivityForResult(i, REQ_ADD_EDIT);
    }

    @Override
    public void onDelete(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete note?")
                .setMessage(note.getTitle())
                .setPositiveButton("Delete", (d, w) -> { dao.delete(note.getId()); loadNotes(); })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
