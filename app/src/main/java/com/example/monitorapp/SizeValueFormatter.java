package com.example.monitorapp;

import com.github.mikephil.charting.formatter.ValueFormatter;

public class SizeValueFormatter extends ValueFormatter {

    private final String[] labels;

    public SizeValueFormatter(String[] labels) {
        this.labels = labels;
    }

    @Override
    public String getFormattedValue(float value) {
        int index = (int) value;
        if (index >= 0 && index < labels.length) {
            return labels[index];
        }
        return "";
    }
}