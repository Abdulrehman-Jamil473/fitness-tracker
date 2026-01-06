package com.example.fitnesstracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etAge, etWeight, etHeightFeet, etHeightInches, etPhone, etAddress;
    private Button btnSave;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etWeight = findViewById(R.id.etWeight);
        etHeightFeet = findViewById(R.id.etHeightFeet);
        etHeightInches = findViewById(R.id.etHeightInches);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnBack = findViewById(R.id.btnBack);

        // Load saved data
        loadProfileData();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileData();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to previous activity
            }
        });
    }

    private void saveProfileData() {
        String name = etName.getText().toString();
        String age = etAge.getText().toString();
        String weight = etWeight.getText().toString();
        String heightFeet = etHeightFeet.getText().toString();
        String heightInches = etHeightInches.getText().toString();
        String phone = etPhone.getText().toString();
        String address = etAddress.getText().toString();

        SharedPreferences prefs = getSharedPreferences("FitnessTrackerPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("name", name);
        editor.putString("age", age);
        editor.putString("weight", weight);
        editor.putString("height_feet", heightFeet);
        editor.putString("height_inches", heightInches);
        editor.putString("phone", phone);
        editor.putString("address", address);

        editor.apply();

        Toast.makeText(this, "Profile Saved!", Toast.LENGTH_SHORT).show();
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences("FitnessTrackerPrefs", MODE_PRIVATE);
        String name = prefs.getString("name", "");
        String age = prefs.getString("age", "");
        String weight = prefs.getString("weight", "");
        String heightFeet = prefs.getString("height_feet", "");
        String heightInches = prefs.getString("height_inches", "");
        String phone = prefs.getString("phone", "");
        String address = prefs.getString("address", "");

        etName.setText(name);
        etAge.setText(age);
        etWeight.setText(weight);
        etHeightFeet.setText(heightFeet);
        etHeightInches.setText(heightInches);
        etPhone.setText(phone);
        etAddress.setText(address);
    }
}