package com.example.monitorapp;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;

public class MonitorsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitors);


        listView = findViewById(R.id.listMonitors);

        dbHelper = new DatabaseHelper(this);

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT m.model, m.size, m.price, f.name " +
                        "FROM Monitors m JOIN Manufacturers f " +
                        "ON m.manufacturer_id = f.id", null
        );

        ArrayList<String> data = new ArrayList<>();

        while (cursor.moveToNext()) {
            String model = cursor.getString(0);
            int size = cursor.getInt(1);
            double price = cursor.getDouble(2);
            String manufacturer = cursor.getString(3);

            data.add(model + " | " + size + "\"" + " | " + price + " грн | " + manufacturer);
        }
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, data
        );
        listView.setAdapter(adapter);
    }
}
