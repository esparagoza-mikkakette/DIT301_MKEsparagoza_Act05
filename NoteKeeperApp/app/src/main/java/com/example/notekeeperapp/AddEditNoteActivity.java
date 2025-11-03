package com.example.notekeeperapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AddEditNoteActivity extends AppCompatActivity {
    private EditText etTitle, etContent;
    private NotesDao dao;
    private long noteId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);

        dao = new NotesDao(this);
        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        Button btnSave = findViewById(R.id.btnSave);

        if (getIntent() != null && getIntent().hasExtra(MainActivity.EXTRA_NOTE_ID)) {
            noteId = getIntent().getLongExtra(MainActivity.EXTRA_NOTE_ID, -1);
            if (noteId != -1) {
                Note n = dao.get(noteId);
                if (n != null) {
                    etTitle.setText(n.getTitle());
                    etContent.setText(n.getContent());
                }
            }
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
            return;
        }
        if (noteId == -1) {
            dao.insert(title, content);
        } else {
            dao.update(noteId, title, content);
        }
        finish();
    }
}
