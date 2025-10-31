package com.example.resumeapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ResumeDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "resume.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "resumes";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_EDUCATION = "education";
    private static final String COLUMN_SKILLS = "skills";
    private static final String COLUMN_EXPERIENCE = "experience";

    // Constructor
    public ResumeDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_EMAIL + " TEXT NOT NULL, " +
                COLUMN_PHONE + " TEXT NOT NULL, " +
                COLUMN_EDUCATION + " TEXT, " +
                COLUMN_SKILLS + " TEXT, " +
                COLUMN_EXPERIENCE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertOrUpdateResume(String name, String email, String phone, String education, String skills, String experience) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_EDUCATION, education);
        values.put(COLUMN_SKILLS, skills);
        values.put(COLUMN_EXPERIENCE, experience);

        // Check if a resume with this email already exists
        Cursor cursor = db.query(TABLE_NAME, new String[]{COLUMN_EMAIL}, COLUMN_EMAIL + " = ?",
                new String[]{email}, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();

        if (exists) {
            // Update existing resume
            int rowsAffected = db.update(TABLE_NAME, values, COLUMN_EMAIL + " = ?", new String[]{email});
            return rowsAffected > 0;
        } else {
            // Insert new resume
            long result = db.insert(TABLE_NAME, null, values);
            return result != -1;
        }
    }

    public Cursor getResume() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_NAME, null, null, null, null, null, null);
    }
}