package com.example.monitorapp;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Button btnMonitors, btnManufacturers, btnQueries, btnCharts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnMonitors = findViewById(R.id.btnMonitors);
        btnManufacturers = findViewById(R.id.btnManufacturers);
        btnQueries = findViewById(R.id.btnQueries);
        btnCharts = findViewById(R.id.btnCharts);

        btnMonitors.setOnClickListener(v ->
                startActivity(new Intent(this, MonitorsActivity.class)));

        btnManufacturers.setOnClickListener(v ->
                startActivity(new Intent(this, ManufacturersActivity.class)));

        btnQueries.setOnClickListener(v ->
                startActivity(new Intent(this, QueriesActivity.class)));

        btnCharts.setOnClickListener(v ->
                startActivity(new Intent(this, ChartActivity.class)));
    }

    public static class DatabaseHelper {
    }
}
