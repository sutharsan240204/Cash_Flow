package com.example.cashflow;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalysisFragment extends Fragment {

    private PieChart pieChart;
    private LinearLayout progressLayout;
    private List<Record> records;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "cashflow_prefs";
    private static final String RECORDS_KEY = "records";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analysis, container, false);
        pieChart = view.findViewById(R.id.pieChart);
        progressLayout = view.findViewById(R.id.progressLayout);

        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadRecords();

        if (records != null && !records.isEmpty()) {
            setupPieChart();
        }

        return view;
    }

    private void loadRecords() {
        Gson gson = new Gson();
        String json = sharedPreferences.getString(RECORDS_KEY, null);
        if (json != null) {
            records = gson.fromJson(json, new TypeToken<List<Record>>() {}.getType());
        } else {
            records = new ArrayList<>();
        }
    }

    private void setupPieChart() {
        Map<String, Float> categoryAmounts = new HashMap<>();
        for (Record record : records) {
            String category = record.getCategory2();
            float amount = (float) record.getAmount();
            categoryAmounts.put(category, categoryAmounts.getOrDefault(category, 0f) + amount);
        }

        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        for (Map.Entry<String, Float> entry : categoryAmounts.entrySet()) {
            pieEntries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(pieEntries, "");
        ArrayList<Integer> colors = new ArrayList<>();
        for (int color : ColorTemplate.COLORFUL_COLORS) {
            colors.add(color);
        }
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);

        PieData pieData = new PieData(dataSet);

        pieChart.setData(pieData);
        pieChart.setEntryLabelColor(Color.TRANSPARENT);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(60f);
        pieChart.animateY(1000);
        pieChart.animateX(1000);
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setTextSize(14f);
        pieChart.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        pieChart.getLegend().setVerticalAlignment(Legend.LegendVerticalAlignment.CENTER);
        pieChart.getLegend().setOrientation(Legend.LegendOrientation.VERTICAL);
        pieChart.getLegend().setWordWrapEnabled(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.invalidate();

        setupProgressBars(categoryAmounts);
    }

    private void setupProgressBars(Map<String, Float> categoryAmounts) {
        progressLayout.removeAllViews();

        float totalAmount = 0f;
        for (float amount : categoryAmounts.values()) {
            totalAmount += amount;
        }

        for (Map.Entry<String, Float> entry : categoryAmounts.entrySet()) {
            String category = entry.getKey();
            float amount = entry.getValue();


            ProgressBar progressBar = new ProgressBar(requireContext(), null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,90
            ));
            progressBar.setProgress((int) ((amount / totalAmount) * 100));
            progressBar.setMax(100);
            progressBar.setPadding(0, 8, 0, 8);


            TextView label = new TextView(requireContext());
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            label.setText(String.format(Locale.getDefault(), "%s: %.2f%%", category, (amount / totalAmount) * 100));
            label.setTextColor(Color.BLACK);
            label.setTextSize(20f);


            progressLayout.addView(label);
            progressLayout.addView(progressBar);
        }
    }
}
