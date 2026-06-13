package com.example.gestionnarenotes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class NoteDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "notes";

    public NoteDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titre TEXT," +
                "contenu TEXT," +
                "couleur TEXT," +
                "favori INTEGER," +
                "date TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void ajouterNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titre", note.getTitre());
        values.put("contenu", note.getContenu());
        values.put("couleur", note.getCouleur());
        values.put("favori", note.isFavori() ? 1 : 0);
        values.put("date", note.getDate());
        db.insert(TABLE, null, values);
        db.close();
    }

    public void modifierNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titre", note.getTitre());
        values.put("contenu", note.getContenu());
        values.put("couleur", note.getCouleur());
        values.put("favori", note.isFavori() ? 1 : 0);
        db.update(TABLE, values, "id=?", new String[]{String.valueOf(note.getId())});
        db.close();
    }

    public List<Note> getToutesLesNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            notes.add(new Note(
                    cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getInt(4) == 1, cursor.getString(5)
            ));
        }
        cursor.close();
        return notes;
    }

    public List<Note> rechercherNotes(String query) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE titre LIKE ?",
                new String[]{"%" + query + "%"}
        );
        while (cursor.moveToNext()) {
            notes.add(new Note(
                    cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getInt(4) == 1, cursor.getString(5)
            ));
        }
        cursor.close();
        return notes;
    }

    public List<Note> getFavoris() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE favori=1", null
        );
        while (cursor.moveToNext()) {
            notes.add(new Note(
                    cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getInt(4) == 1, cursor.getString(5)
            ));
        }
        cursor.close();
        return notes;
    }
}