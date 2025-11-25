package com.example.monitorapp;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.components.XAxis;

import java.util.ArrayList;

public class ChartActivity extends AppCompatActivity {

    private BarChart barChart;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        barChart = findViewById(R.id.barChart);
        dbHelper = new DatabaseHelper(this);
        dbHelper.saveMonitorStats();
        Cursor cursor = dbHelper.getMonitorStats();
        showBarChart(cursor);

        cursor.close();
    }

    private void showBarChart(Cursor cursor) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        float index = 0f;

        while (cursor.moveToNext()) {
            int idxSize = cursor.getColumnIndex("size");
            int idxCount = cursor.getColumnIndex("count");

            if (idxSize != -1 && idxCount != -1) {
                int size = cursor.getInt(idxSize);
                int count = cursor.getInt(idxCount);

                entries.add(new BarEntry(index, count));
                labels.add(size + "\"");
                index += 1f;
            }
        }

        BarDataSet dataSet = new BarDataSet(entries, "Кількість моніторів по розміру");
        dataSet.setColor(getResources().getColor(android.R.color.holo_blue_light));

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.9f);

        barChart.setData(barData);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new SizeValueFormatter(labels.toArray(new String[0])));
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);

        barChart.setFitBars(true);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}
