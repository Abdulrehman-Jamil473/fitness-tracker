package com.example.fitnesstracker;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private TextView tvStepsValue;
    private TextView tvDistanceValue;
    private TextView tvCaloriesValue;

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private boolean isSensorPresent;
    private boolean isTracking = false;

    private int initialStepCount = -1;
    private int manualSteps = 0;
    private int lastSensorSteps = 0;
    private int startSteps = 0; // Steps at the start of the tracking session

    private Button btnStartStop;
    private Button btnReset;
    private View menuDots;

    private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 100;
    private static final String TAG = "FitnessTracker";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Views
        tvStepsValue = findViewById(R.id.tvStepsValue);
        tvDistanceValue = findViewById(R.id.tvDistanceValue);
        tvCaloriesValue = findViewById(R.id.tvCaloriesValue);

        btnStartStop = findViewById(R.id.btnStartStop);
        btnReset = findViewById(R.id.btnReset);
        menuDots = findViewById(R.id.menuDots);

        // Navigation Buttons
        Button btnProfile = findViewById(R.id.btnProfile);
        Button btnWorkout = findViewById(R.id.btnWorkout);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnSettings = findViewById(R.id.btnSettings);

        // Initialize Sensor Manager
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null && sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            isSensorPresent = true;
        } else {
            isSensorPresent = false;
            if (tvStepsValue != null) tvStepsValue.setText("0");
            Toast.makeText(this, "Step Counter Sensor not present. Please walk to test.", Toast.LENGTH_LONG).show();
        }

        // Check Permissions
        checkPermissions();

        // Start/Stop Button
        if (btnStartStop != null) {
            btnStartStop.setOnClickListener(v -> {
                if (isTracking) {
                    stopTracking();
                } else {
                    startTracking();
                }
            });
        }

        // Reset Button logic
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                if (isTracking) {
                    Toast.makeText(this, "Stop tracking before resetting!", Toast.LENGTH_SHORT).show();
                } else {
                    initialStepCount = -1;
                    lastSensorSteps = 0;
                    updateUI(0);
                    Toast.makeText(this, "Steps Reset", Toast.LENGTH_SHORT).show();
                }
            });
        }
        
        // 3-Dots Menu Logic
        if(menuDots != null) {
            menuDots.setOnClickListener(v -> showPopupMenu(v));
        }

        // Set Navigation Listeners
        if (btnProfile != null) btnProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
        if (btnWorkout != null) btnWorkout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WorkoutActivity.class)));
        if (btnHistory != null) btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        if (btnSettings != null) btnSettings.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
    }
    
    private void showPopupMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());

        // Check if dark mode is active and set text color accordingly
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isDarkMode = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        int textColor = isDarkMode ? Color.WHITE : Color.BLACK;

        for (int i = 0; i < popup.getMenu().size(); i++) {
            MenuItem menuItem = popup.getMenu().getItem(i);
            SpannableString s = new SpannableString(menuItem.getTitle());
            s.setSpan(new ForegroundColorSpan(textColor), 0, s.length(), 0);
            menuItem.setTitle(s);
        }
        
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_support) {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Contact Support")
                        .setMessage("For assistance, contact us at:\n\nEmail: support@fitnesstracker.com\nPhone: +92 300 1234567")
                        .setPositiveButton("OK", null)
                        .show();
                return true;
            } else if (itemId == R.id.menu_help) {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Help Guide")
                        .setMessage("1. Tap 'Start Tracking' to begin.\n2. Walk to count steps.\n3. Tap 'Stop' to save session.\n4. 'Reset' clears current screen.")
                        .setPositiveButton("Got it", null)
                        .show();
                return true;
            }
            return false;
        });
        
        popup.show();
    }

    private void startTracking() {
        isTracking = true;
        if (btnStartStop != null) {
            btnStartStop.setText("Stop Tracking");
            btnStartStop.setBackgroundColor(getColor(android.R.color.holo_red_dark));
        }

        startSteps = manualSteps + lastSensorSteps;
        Toast.makeText(this, "Tracking Started", Toast.LENGTH_SHORT).show();
    }

    private void stopTracking() {
        isTracking = false;
        if (btnStartStop != null) {
            btnStartStop.setText("Start Tracking");
            btnStartStop.setBackgroundColor(getColor(android.R.color.holo_green_dark));
        }

        int currentTotalSteps = manualSteps + lastSensorSteps;
        int sessionSteps = currentTotalSteps - startSteps;
        double sessionDistance = sessionSteps * 0.000762;
        int sessionCalories = (int) (sessionSteps * 0.04);

        saveHistory(sessionSteps, sessionDistance, sessionCalories);
        Toast.makeText(this, "Tracking Stopped. History Saved.", Toast.LENGTH_SHORT).show();
    }

    private void saveHistory(int steps, double distance, int calories) {
        SharedPreferences prefs = getSharedPreferences("FitnessHistory", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String historyEntry = "Steps: " + steps + "\nDistance: " + String.format("%.2f", distance) + " km\nCalories: " + calories;

        editor.putString("history_" + System.currentTimeMillis(), "Date: " + timeStamp + "\n" + historyEntry);
        editor.apply();
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, PERMISSION_REQUEST_ACTIVITY_RECOGNITION);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Activity Recognition permission granted");
            } else {
                Toast.makeText(this, "Permission denied. Step counting will not work.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isSensorPresent) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isSensorPresent) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            if (initialStepCount == -1) {
                initialStepCount = (int) event.values[0];
            }
            int sensorSteps = (int) event.values[0] - initialStepCount;
            if (sensorSteps < 0) {
                initialStepCount = (int) event.values[0];
                sensorSteps = 0;
            }
            updateUI(sensorSteps);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed
    }

    private void updateUI(int sensorSteps) {
        lastSensorSteps = sensorSteps;
        int totalSteps = manualSteps + sensorSteps;

        double distance = totalSteps * 0.000762;
        int calories = (int) (totalSteps * 0.04);

        if (tvStepsValue != null) tvStepsValue.setText(String.valueOf(totalSteps));
        if (tvDistanceValue != null) tvDistanceValue.setText(String.format(Locale.getDefault(), "%.2f", distance));
        if (tvCaloriesValue != null) tvCaloriesValue.setText(String.valueOf(calories));
    }
}