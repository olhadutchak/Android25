package com.example.monitorapp;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import java.util.ArrayList;

public class QueriesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etPrice, etManufacturer;
    private Button btnByPrice, btnByManufacturer, btnStats;
    private ListView listResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queries);

        dbHelper = new DatabaseHelper(this);
        etPrice = findViewById(R.id.etPrice);
        etManufacturer = findViewById(R.id.etManufacturer);
        btnByPrice = findViewById(R.id.btnByPrice);
        btnByManufacturer = findViewById(R.id.btnByManufacturer);
        btnStats = findViewById(R.id.btnStats);
        listResult = findViewById(R.id.listResult);

        // Кнопка 1 — монітори дешевші за введену ціну
        btnByPrice.setOnClickListener(v -> showMonitorsByPrice());

        // Кнопка 2 — монітори певної фірми
        btnByManufacturer.setOnClickListener(v -> showMonitorsByManufacturer());

        // Кнопка 3 — статистика по розмірах
        btnStats.setOnClickListener(v -> showStats());
    }

    private void showMonitorsByPrice() {
        String priceStr = etPrice.getText().toString().trim();
        if (priceStr.isEmpty()) {
            Toast.makeText(this, "Введіть максимальну ціну", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT m.model, m.price, f.name " +
                        "FROM Monitors m JOIN Manufacturers f ON m.manufacturer_id = f.id " +
                        "WHERE m.price <= ?",
                new String[]{String.valueOf(price)}
        );

        ArrayList<String> data = new ArrayList<>();
        while (cursor.moveToNext()) {
            data.add(cursor.getString(0) + " — " + cursor.getDouble(1) + " грн (" + cursor.getString(2) + ")");
        }
        cursor.close();

        listResult.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data));
    }

    private void showMonitorsByManufacturer() {
        String manufacturer = etManufacturer.getText().toString().trim();
        if (manufacturer.isEmpty()) {
            Toast.makeText(this, "Введіть назву фірми", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT m.model, m.size, m.price " +
                        "FROM Monitors m JOIN Manufacturers f ON m.manufacturer_id = f.id " +
                        "WHERE LOWER(f.name) = LOWER(?)",
                new String[]{manufacturer}
        );

        ArrayList<String> data = new ArrayList<>();
        while (cursor.moveToNext()) {
            data.add(cursor.getString(0) + " — " + cursor.getInt(1) + "\" — " + cursor.getDouble(2) + " грн");
        }
        cursor.close();

        listResult.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data));
    }

    private void showStats() {
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT size, COUNT(*), ROUND(AVG(price), 2) " +
                        "FROM Monitors GROUP BY size ORDER BY size", null);

        ArrayList<String> data = new ArrayList<>();
        data.add("Розмір | Кількість | Середня ціна");

        while (cursor.moveToNext()) {
            data.add(cursor.getInt(0) + "\" — " + cursor.getInt(1) + " шт — " + cursor.getDouble(2) + " грн");
        }
        cursor.close();

        listResult.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data));
    }
}
