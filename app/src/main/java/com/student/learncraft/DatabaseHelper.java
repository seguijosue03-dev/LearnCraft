package com.student.learncraft;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

// ...
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "LearnCraftDB";


    // This forces the "onUpgrade" method to run, fixing your tables.
    private static final int DATABASE_VERSION = 4;

    // ... rest of your code ...
    private static final String TABLE_RESULTS = "quiz_results";

    // Column Names
    private static final String KEY_ID = "id";
    private static final String KEY_PPT_NAME = "ppt_name";
    private static final String KEY_TOTAL_Q = "total_questions";
    private static final String KEY_CORRECT = "correct_answers";
    private static final String KEY_WRONG = "wrong_answers";
    private static final String KEY_PERCENTAGE = "percentage";
    private static final String KEY_TIMESTAMP = "timestamp";
    private static final String KEY_DIFFICULTY = "difficulty";

    // 🔥 NEW COLUMN: Stores who took the quiz
    private static final String KEY_USER_EMAIL = "user_email";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_RESULTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_PPT_NAME + " TEXT,"
                + KEY_TOTAL_Q + " INTEGER,"
                + KEY_CORRECT + " INTEGER,"
                + KEY_WRONG + " INTEGER,"
                + KEY_PERCENTAGE + " REAL,"
                + KEY_TIMESTAMP + " INTEGER,"
                + KEY_DIFFICULTY + " TEXT,"
                + KEY_USER_EMAIL + " TEXT" + ")"; // Added Email column
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTS);
        onCreate(db);
    }

    // --- SAVE METHOD (Now requires Email) ---
    public void addResult(QuizResult result, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_PPT_NAME, result.getPptName());
        values.put(KEY_TOTAL_Q, result.getTotalQuestions());
        values.put(KEY_CORRECT, result.getCorrectAnswers());
        values.put(KEY_WRONG, result.getWrongAnswers());
        values.put(KEY_PERCENTAGE, result.getPercentage());
        values.put(KEY_TIMESTAMP, result.getTimestamp());
        values.put(KEY_DIFFICULTY, result.getDifficulty() != null ? result.getDifficulty() : "Normal");

        // Save the User's Email
        values.put(KEY_USER_EMAIL, userEmail);

        db.insert(TABLE_RESULTS, null, values);
        db.close();
    }

    // Clear all data
    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_RESULTS);
        db.close();
    }

    // --- LOAD ALL (For Global Stats) ---
    public List<QuizResult> getAllResults() {
        return getResultsByQuery("SELECT * FROM " + TABLE_RESULTS + " ORDER BY " + KEY_ID + " DESC", null);
    }

    // --- LOAD SPECIFIC USER (For Admin View) ---
    public List<QuizResult> getResultsByUser(String email) {
        // Query specifically for this email
        return getResultsByQuery("SELECT * FROM " + TABLE_RESULTS + " WHERE " + KEY_USER_EMAIL + "=? ORDER BY " + KEY_ID + " DESC", new String[]{email});
    }

    // Helper method to avoid code duplication
    private List<QuizResult> getResultsByQuery(String query, String[] args) {
        List<QuizResult> resultList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, args);

        if (cursor.moveToFirst()) {
            do {
                QuizResult result = new QuizResult();
                result.setPptName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_PPT_NAME)));
                result.setTotalQuestions(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TOTAL_Q)));
                result.setCorrectAnswers(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_CORRECT)));
                result.setWrongAnswers(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_WRONG)));
                result.setPercentage(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_PERCENTAGE)));
                result.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TIMESTAMP)));
                result.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DIFFICULTY)));

                resultList.add(result);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return resultList;
    }
}