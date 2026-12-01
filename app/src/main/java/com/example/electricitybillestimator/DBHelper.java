package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context context) {
        super(context, "bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, units INTEGER, total REAL, rebate REAL, finalCost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    public void insert(String month, int units, double total, double rebate, double finalCost) {
        ContentValues v = new ContentValues();
        v.put("month", month);
        v.put("units", units);
        v.put("total", total);
        v.put("rebate", rebate);
        v.put("finalCost", finalCost);
        getWritableDatabase().insert("bills", null, v);
    }

    public Cursor getAll() {
        return getReadableDatabase().rawQuery("SELECT * FROM bills ORDER BY id DESC", null);
    }

    public Cursor getById(int id) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM bills WHERE id=?", new String[]{String.valueOf(id)});
    }

    public void update(int id, String month, int units, double total, double rebate, double finalCost) {
        ContentValues v = new ContentValues();
        v.put("month", month);
        v.put("units", units);
        v.put("total", total);
        v.put("rebate", rebate);
        v.put("finalCost", finalCost);
        getWritableDatabase().update("bills", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void delete(int id) {
        getWritableDatabase().delete("bills", "id=?", new String[]{String.valueOf(id)});
    }
}