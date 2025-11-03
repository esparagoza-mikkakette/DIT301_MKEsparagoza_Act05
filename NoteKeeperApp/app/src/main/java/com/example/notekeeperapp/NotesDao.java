package com.example.notekeeperapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class NotesDao {
    private final NotesDbHelper helper;

    public NotesDao(Context context) {
        helper = new NotesDbHelper(context.getApplicationContext());
    }

    public long insert(String title, String content) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(NotesDbHelper.COL_TITLE, title);
        cv.put(NotesDbHelper.COL_CONTENT, content);
        cv.put(NotesDbHelper.COL_CREATED_AT, System.currentTimeMillis());
        return db.insert(NotesDbHelper.TABLE_NOTES, null, cv);
    }

    public int update(long id, String title, String content) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(NotesDbHelper.COL_TITLE, title);
        cv.put(NotesDbHelper.COL_CONTENT, content);
        return db.update(NotesDbHelper.TABLE_NOTES, cv, NotesDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(NotesDbHelper.TABLE_NOTES, NotesDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public Note get(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(NotesDbHelper.TABLE_NOTES, null, NotesDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (c.moveToFirst()) {
                return fromCursor(c);
            }
            return null;
        } finally {
            c.close();
        }
    }

    public List<Note> getAll() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(NotesDbHelper.TABLE_NOTES, null, null, null, null, null, NotesDbHelper.COL_CREATED_AT + " DESC");
        List<Note> list = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    private static Note fromCursor(Cursor c) {
        long id = c.getLong(c.getColumnIndexOrThrow(NotesDbHelper.COL_ID));
        String title = c.getString(c.getColumnIndexOrThrow(NotesDbHelper.COL_TITLE));
        String content = c.getString(c.getColumnIndexOrThrow(NotesDbHelper.COL_CONTENT));
        long createdAt = c.getLong(c.getColumnIndexOrThrow(NotesDbHelper.COL_CREATED_AT));
        return new Note(id, title, content, createdAt);
    }
}
