package com.example.fitnesstracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private Button btnResetData;
    private SwitchMaterial switchDarkMode;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        btnResetData = findViewById(R.id.btnResetData);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        btnBack = findViewById(R.id.btnBack);

        // Load saved settings state
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        boolean isDarkModeEnabled = prefs.getBoolean("dark_mode_enabled", false);

        switchDarkMode.setChecked(isDarkModeEnabled);

        // Initialize Dark Mode State
        if (isDarkModeEnabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }

        // Back Button Listener
        btnBack.setOnClickListener(v -> finish());

        // Dark Mode Listener
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode_enabled", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnResetData.setOnClickListener(v -> {
            // Clear all data
            getSharedPreferences("FitnessTrackerPrefs", Context.MODE_PRIVATE).edit().clear().apply();
            getSharedPreferences("FitnessHistory", Context.MODE_PRIVATE).edit().clear().apply();
            getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE).edit().clear().apply();

            Toast.makeText(this, "All data has been reset.", Toast.LENGTH_SHORT).show();
            
            // Reset UI elements on this screen
            switchDarkMode.setChecked(false);
        });
    }
}