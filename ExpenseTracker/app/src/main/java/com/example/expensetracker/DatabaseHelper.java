package com.example.expensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "expenses.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TRANSACTIONS = "transactions";

    private final android.content.SharedPreferences legacy;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        legacy = context.getSharedPreferences("MainActivity", 0);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "amount_kopecks INTEGER NOT NULL, " +
                "type TEXT NOT NULL, " +
                "created_at INTEGER NOT NULL)";
        db.execSQL(sql);
        // Перенос записей ЛР 2 при первом создании базы. Даты в старой версии не было.
        try {
            org.json.JSONArray rows = new org.json.JSONArray(legacy.getString("history", "[]"));
            for (int i = 0; i < rows.length(); i++) {
                org.json.JSONArray row = rows.getJSONArray(i);
                db.execSQL("INSERT INTO transactions VALUES (?, ?, ?, ?, ?)",
                    new Object[]{row.getLong(0), row.getString(1), row.getLong(2),
                        row.getBoolean(3) ? "INCOME" : "EXPENSE", 0L});
            }
        } catch (org.json.JSONException e) {
            throw new IllegalStateException("Ошибка чтения прежней истории", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // При изменении структуры БД
        // необходимо реализовать миграцию.
    }

    public long insertTransaction(Transaction transaction) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("title", transaction.getTitle());
        values.put("amount_kopecks",
                transaction.getAmountKopecks());
        values.put("type", transaction.getType());
        values.put("created_at", transaction.getCreatedAt());

        return db.insert(TABLE_TRANSACTIONS, null, values);
    }

    public List<Transaction> getAllTransactions(boolean oldest) {
        List<Transaction> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TRANSACTIONS,
                null,
                null,
                null,
                null,
                null,
                oldest ? "created_at ASC, id ASC" : "created_at DESC, id DESC"
        );

        try {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title"));
                long amount = cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                "amount_kopecks"));
                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type"));
                long createdAt = cursor.getLong(
                        cursor.getColumnIndexOrThrow("created_at"));

                result.add(new Transaction(
                        id, title, amount, type, createdAt));
            }
        } finally {
            cursor.close();
        }

        return result;
    }

    public int deleteTransaction(long id) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_TRANSACTIONS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public long total(String type) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount_kopecks),0) FROM transactions WHERE type=?",
                new String[]{type})) {
            c.moveToFirst();
            return c.getLong(0);
        }
    }
}
