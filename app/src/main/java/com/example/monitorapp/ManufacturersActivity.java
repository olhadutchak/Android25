package com.example.monitorapp;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import java.util.ArrayList;

public class ManufacturersActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manufacturers);

        ListView listView = findViewById(R.id.listManufacturers);
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT name, website FROM Manufacturers", null);
        ArrayList<String> manufacturers = new ArrayList<>();

        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            String site = cursor.getString(1);
            manufacturers.add(name + " — " + site);
        }
        cursor.close();

        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, manufacturers));
    }
}
