package com.example.monitorapp;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

import java.util.Random;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "monitors.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_MANUFACTURERS = "Manufacturers";
    public static final String TABLE_MONITORS = "Monitors";
    public static final String TABLE_STATS = "MonitorStats";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_MANUFACTURERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "website TEXT)");


        db.execSQL("CREATE TABLE " + TABLE_MONITORS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "model TEXT NOT NULL," +
                "size INTEGER," +
                "price REAL," +
                "manufacturer_id INTEGER," +
                "FOREIGN KEY(manufacturer_id) REFERENCES " + TABLE_MANUFACTURERS + "(id))");


        db.execSQL("CREATE TABLE " + TABLE_STATS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "size INTEGER NOT NULL," +
                "count INTEGER NOT NULL," +
                "avg_price REAL NOT NULL," +
                "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")");


        seedData(db);
    }

    private void seedData(SQLiteDatabase db) {

        String[][] manufacturers = {
                {"Samsung", "https://www.samsung.com"},
                {"LG", "https://www.lg.com"},
                {"Dell", "https://www.dell.com"},
                {"Asus", "https://www.asus.com"},
                {"Acer", "https://www.acer.com"},
                {"HP", "https://www.hp.com"}
        };

        for (String[] m : manufacturers) {
            ContentValues cv = new ContentValues();
            cv.put("name", m[0]);
            cv.put("website", m[1]);
            db.insert(TABLE_MANUFACTURERS, null, cv);
        }


        Random random = new Random();
        int[] sizes = {14, 15, 17, 19, 21, 24, 27};
        for (int i = 1; i <= 50; i++) {
            ContentValues cv = new ContentValues();
            cv.put("model", "Model_" + i);
            cv.put("size", sizes[random.nextInt(sizes.length)]);
            cv.put("price", 2500 + random.nextInt(5000)); // 2500–7500 грн
            cv.put("manufacturer_id", (i % manufacturers.length) + 1);
            db.insert(TABLE_MONITORS, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MONITORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MANUFACTURERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATS);
        onCreate(db);
    }


    public void saveMonitorStats() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_STATS);

        Cursor cursor = db.rawQuery(
                "SELECT size, COUNT(*) AS monitor_count, AVG(price) AS avg_price FROM " + TABLE_MONITORS + " GROUP BY size",
                null
        );

        while (cursor.moveToNext()) {
            int idxSize = cursor.getColumnIndex("size");
            int idxCount = cursor.getColumnIndex("monitor_count");
            int idxAvg = cursor.getColumnIndex("avg_price");

            if (idxSize != -1 && idxCount != -1 && idxAvg != -1) {
                ContentValues cv = new ContentValues();
                cv.put("size", cursor.getInt(idxSize));
                cv.put("count", cursor.getInt(idxCount));
                cv.put("avg_price", cursor.getDouble(idxAvg));
                db.insert(TABLE_STATS, null, cv);
            }
        }
        cursor.close();
    }

    public Cursor getMonitorStats() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_STATS, null);
    }
}
