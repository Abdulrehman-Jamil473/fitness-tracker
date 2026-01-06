package com.example.fitnesstracker;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout historyContainer;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyContainer = findViewById(R.id.historyContainer);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back
            }
        });

        loadHistory();
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("FitnessHistory", MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();

        if (allEntries.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("No history available yet.");
            emptyView.setTextSize(18);
            emptyView.setPadding(16, 16, 16, 16);
            emptyView.setTextColor(ContextCompat.getColor(this, R.color.primaryTextColor)); 
            historyContainer.addView(emptyView);
        } else {
            for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
                if (entry.getKey().startsWith("history_")) {
                    String value = entry.getValue().toString();
                    addHistoryCard(value);
                }
            }
        }
    }

    private void addHistoryCard(String text) {
        TextView card = new TextView(this);
        card.setText(text);
        card.setTextSize(16);
        card.setTextColor(ContextCompat.getColor(this, R.color.primaryTextColor));
        card.setPadding(24, 24, 24, 24);
        card.setBackgroundResource(R.drawable.bg_card);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);

        historyContainer.addView(card);
    }
}