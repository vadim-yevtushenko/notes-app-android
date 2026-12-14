package com.vadim.notes.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.vadim.notes.model.Note;
import com.vadim.notes.model.NoteTag;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NoteDB extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NOTES = "notes";
    private static final String COL_ID = "_id";
    private static final String COL_TITLE = "title";
    private static final String COL_CONTENT = "content";
    private static final String COL_TAG = "tag";
    private static final String COL_CREATED_AT = "createdat";

    public NoteDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NOTES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_CONTENT + " TEXT, " +
                COL_TAG + " TEXT NOT NULL, " +
                COL_CREATED_AT + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    public long insertNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, note.getTitle());
        cv.put(COL_CONTENT, note.getContent());
        cv.put(COL_TAG, note.getTag().name());
        long timeInMillis = (note.getCreatedAt() != null)
                ? note.getCreatedAt().getTime()
                : System.currentTimeMillis();
        cv.put(COL_CREATED_AT, timeInMillis);

        return db.insert(TABLE_NOTES, null, cv);
    }

    public int updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, note.getTitle());
        cv.put(COL_CONTENT, note.getContent());
        cv.put(COL_TAG, note.getTag().name());
        long timeInMillis = (note.getCreatedAt() != null)
                ? note.getCreatedAt().getTime()
                : System.currentTimeMillis();
        cv.put(COL_CREATED_AT, timeInMillis);

        return db.update(TABLE_NOTES, cv, COL_ID + " = ?", new String[]{String.valueOf(note.getId())});
    }

    public void deleteNote(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public Note getNoteById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Note note = null;
        if (cursor != null && cursor.moveToFirst()) {
            note = cursorToNote(cursor);
            cursor.close();
        }
        return note;
    }

    public List<Note> searchNotes(String query, NoteTag filterTag) {
        List<Note> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder selection = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            selection.append(" AND (").append(COL_TITLE).append(" LIKE ? OR ").append(COL_CONTENT).append(" LIKE ?)");
            String pattern = "%" + query.trim() + "%";
            args.add(pattern);
            args.add(pattern);
        }

        if (filterTag != null) {
            selection.append(" AND ").append(COL_TAG).append(" = ?");
            args.add(filterTag.name());
        }

        Cursor cursor = db.query(
                TABLE_NOTES,
                null,
                selection.toString(),
                args.toArray(new String[0]),
                null,
                null,
                COL_CREATED_AT + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToNote(cursor));
            }
            cursor.close();
        }
        return list;
    }

    private Note cursorToNote(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE));
        String content = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT));
        String tagStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_TAG));
        long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CREATED_AT));
        Date createdAt = new Date(timestamp);

        return Note.builder()
                .id(id)
                .title(title)
                .content(content)
                .tag(NoteTag.valueOf(tagStr))
                .createdAt(createdAt)
                .build();
    }
}
