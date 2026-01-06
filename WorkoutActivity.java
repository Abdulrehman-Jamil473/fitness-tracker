package com.example.fitnesstracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class WorkoutActivity extends AppCompatActivity {

    private TextView tvTimer;
    private TextView tvRecommendations;
    private Button btnStart, btnStop, btnGetRecommendations;
    private Spinner spinnerDays;
    private ImageView btnBack;
    
    private CheckBox cbMonday, cbTuesday, cbWednesday, cbThursday, cbFriday, cbSaturday, cbSunday;
    
    private Handler handler;
    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private long timeSwapBuff = 0L;
    private long updateTime = 0L;
    private boolean isRunning = false;

    // --- Meal & Exercise Plans by Day and Category ---

    // Monday
    private final String[] MONDAY_BREAKFAST = {"Oatmeal with berries", "Scrambled eggs with spinach"};
    private final String[] MONDAY_LUNCH = {"Grilled chicken salad", "Quinoa bowl with black beans"};
    private final String[] MONDAY_DINNER = {"Baked salmon with asparagus", "Turkey meatballs with zucchini noodles"};
    private final String[] MONDAY_EXERCISES = {"30 mins Chest Press", "15 mins Tricep Dips", "20 mins Cardio"};

    // Tuesday
    private final String[] TUESDAY_BREAKFAST = {"Greek yogurt with honey and nuts", "Avocado toast on whole wheat"};
    private final String[] TUESDAY_LUNCH = {"Tuna salad wrap", "Lentil soup"};
    private final String[] TUESDAY_DINNER = {"Stir-fried tofu with broccoli", "Chicken and veggie skewers"};
    private final String[] TUESDAY_EXERCISES = {"30 mins Back Rows", "15 mins Bicep Curls", "20 mins HIIT"};

    // Wednesday
    private final String[] WEDNESDAY_BREAKFAST = {"Protein smoothie", "Whole grain pancakes"};
    private final String[] WEDNESDAY_LUNCH = {"Leftover stir-fry", "Chicken Caesar salad"};
    private final String[] WEDNESDAY_DINNER = {"Beef and broccoli stir-fry", "Black bean burgers"};
    private final String[] WEDNESDAY_EXERCISES = {"30 mins Squats", "15 mins Lunges", "20 mins Running"};

    // Thursday
    private final String[] THURSDAY_BREAKFAST = {"Cottage cheese with fruit", "Breakfast burrito"};
    private final String[] THURSDAY_LUNCH = {"Caprese salad", "Turkey and cheese sandwich"};
    private final String[] THURSDAY_DINNER = {"Sheet pan chicken and veggies", "Pasta with marinara sauce"};
    private final String[] THURSDAY_EXERCISES = {"30 mins Shoulder Press", "15 mins Lateral Raises", "20 mins Jump Rope"};

    // Friday
    private final String[] FRIDAY_BREAKFAST = {"Oatmeal with peanut butter", "Egg muffins"};
    private final String[] FRIDAY_LUNCH = {"Sushi rolls", "Greek salad with grilled chicken"};
    private final String[] FRIDAY_DINNER = {"Homemade pizza on whole wheat crust", "Fish tacos"};
    private final String[] FRIDAY_EXERCISES = {"30 mins Deadlifts", "15 mins Plank", "20 mins Cycling"};

    // Saturday
    private final String[] SATURDAY_BREAKFAST = {"French toast", "Yogurt parfait"};
    private final String[] SATURDAY_LUNCH = {"Leftover pizza", "BLT sandwich"};
    private final String[] SATURDAY_DINNER = {"Burger on a whole wheat bun", "Spaghetti and meatballs"};
    private final String[] SATURDAY_EXERCISES = {"45 mins Yoga", "30 mins Swimming", "Light Stretching"};

    // Sunday
    private final String[] SUNDAY_BREAKFAST = {"Pancakes with syrup", "Full English breakfast (lighter version)"};
    private final String[] SUNDAY_LUNCH = {"Roast chicken with vegetables", "Soup and a sandwich"};
    private final String[] SUNDAY_DINNER = {"Shepherd's pie with sweet potato topping", "Lasagna"};
    private final String[] SUNDAY_EXERCISES = {"Active Rest Day", "60 mins Nature Walk", "Meditation"};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStartWorkout);
        btnStop = findViewById(R.id.btnStopWorkout);
        btnBack = findViewById(R.id.btnBack);
        
        tvRecommendations = findViewById(R.id.tvRecommendations);
        btnGetRecommendations = findViewById(R.id.btnGetRecommendations);
        spinnerDays = findViewById(R.id.spinnerDays);
        
        cbMonday = findViewById(R.id.cbMonday);
        cbTuesday = findViewById(R.id.cbTuesday);
        cbWednesday = findViewById(R.id.cbWednesday);
        cbThursday = findViewById(R.id.cbThursday);
        cbFriday = findViewById(R.id.cbFriday);
        cbSaturday = findViewById(R.id.cbSaturday);
        cbSunday = findViewById(R.id.cbSunday);
        
        loadCheckboxStates();
        
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.days_of_week, R.layout.spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDays.setAdapter(adapter);
        
        handler = new Handler();

        btnStart.setOnClickListener(v -> {
            if (!isRunning) {
                startTime = SystemClock.uptimeMillis();
                handler.postDelayed(updateTimerThread, 0);
                isRunning = true;
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
            }
        });

        btnStop.setOnClickListener(v -> {
            if (isRunning) {
                timeSwapBuff += timeInMilliseconds;
                handler.removeCallbacks(updateTimerThread);
                isRunning = false;
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
            }
        });
        
        btnBack.setOnClickListener(v -> finish());
        
        btnGetRecommendations.setOnClickListener(v -> showDailyRecommendation());

        spinnerDays.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showDailyRecommendation();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        
        setupCheckboxListeners();
    }
    
    private void setupCheckboxListeners() {
        View.OnClickListener listener = v -> saveCheckboxStates();
        
        cbMonday.setOnClickListener(listener);
        cbTuesday.setOnClickListener(listener);
        cbWednesday.setOnClickListener(listener);
        cbThursday.setOnClickListener(listener);
        cbFriday.setOnClickListener(listener);
        cbSaturday.setOnClickListener(listener);
        cbSunday.setOnClickListener(listener);
    }
    
    private void saveCheckboxStates() {
        SharedPreferences prefs = getSharedPreferences("RoutineTrackerPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        editor.putBoolean("monday_checked", cbMonday.isChecked());
        editor.putBoolean("tuesday_checked", cbTuesday.isChecked());
        editor.putBoolean("wednesday_checked", cbWednesday.isChecked());
        editor.putBoolean("thursday_checked", cbThursday.isChecked());
        editor.putBoolean("friday_checked", cbFriday.isChecked());
        editor.putBoolean("saturday_checked", cbSaturday.isChecked());
        editor.putBoolean("sunday_checked", cbSunday.isChecked());
        
        editor.apply();
    }
    
    private void loadCheckboxStates() {
        SharedPreferences prefs = getSharedPreferences("RoutineTrackerPrefs", MODE_PRIVATE);
        
        cbMonday.setChecked(prefs.getBoolean("monday_checked", false));
        cbTuesday.setChecked(prefs.getBoolean("tuesday_checked", false));
        cbWednesday.setChecked(prefs.getBoolean("wednesday_checked", false));
        cbThursday.setChecked(prefs.getBoolean("thursday_checked", false));
        cbFriday.setChecked(prefs.getBoolean("friday_checked", false));
        cbSaturday.setChecked(prefs.getBoolean("saturday_checked", false));
        cbSunday.setChecked(prefs.getBoolean("sunday_checked", false));
    }

    private void showDailyRecommendation() {
        Object selectedItem = spinnerDays.getSelectedItem();
        if (selectedItem == null) return;

        String selectedDay = selectedItem.toString();
        String[] breakfasts, lunches, dinners, exercises;

        switch (selectedDay) {
            case "Monday":
                breakfasts = MONDAY_BREAKFAST;
                lunches = MONDAY_LUNCH;
                dinners = MONDAY_DINNER;
                exercises = MONDAY_EXERCISES;
                break;
            case "Tuesday":
                breakfasts = TUESDAY_BREAKFAST;
                lunches = TUESDAY_LUNCH;
                dinners = TUESDAY_DINNER;
                exercises = TUESDAY_EXERCISES;
                break;
            case "Wednesday":
                breakfasts = WEDNESDAY_BREAKFAST;
                lunches = WEDNESDAY_LUNCH;
                dinners = WEDNESDAY_DINNER;
                exercises = WEDNESDAY_EXERCISES;
                break;
            case "Thursday":
                breakfasts = THURSDAY_BREAKFAST;
                lunches = THURSDAY_LUNCH;
                dinners = THURSDAY_DINNER;
                exercises = THURSDAY_EXERCISES;
                break;
            case "Friday":
                breakfasts = FRIDAY_BREAKFAST;
                lunches = FRIDAY_LUNCH;
                dinners = FRIDAY_DINNER;
                exercises = FRIDAY_EXERCISES;
                break;
            case "Saturday":
                breakfasts = SATURDAY_BREAKFAST;
                lunches = SATURDAY_LUNCH;
                dinners = SATURDAY_DINNER;
                exercises = SATURDAY_EXERCISES;
                break;
            case "Sunday":
                breakfasts = SUNDAY_BREAKFAST;
                lunches = SUNDAY_LUNCH;
                dinners = SUNDAY_DINNER;
                exercises = SUNDAY_EXERCISES;
                break;
            default:
                breakfasts = MONDAY_BREAKFAST;
                lunches = MONDAY_LUNCH;
                dinners = MONDAY_DINNER;
                exercises = MONDAY_EXERCISES;
                break;
        }

        Random random = new Random();
        String selectedBreakfast = breakfasts[random.nextInt(breakfasts.length)];
        String selectedLunch = lunches[random.nextInt(lunches.length)];
        String selectedDinner = dinners[random.nextInt(dinners.length)];
        String selectedExercise = exercises[random.nextInt(exercises.length)];

        String recommendationText = "📅 Plan for " + selectedDay + ":\n\n" +
                                    "🍳 Breakfast: " + selectedBreakfast + "\n\n" +
                                    "🥗 Lunch: " + selectedLunch + "\n\n" +
                                    "🍲 Dinner: " + selectedDinner + "\n\n" +
                                    "💪 Exercise: " + selectedExercise;
        
        tvRecommendations.setText(recommendationText);
    }

    private Runnable updateTimerThread = new Runnable() {
        public void run() {
            timeInMilliseconds = SystemClock.uptimeMillis() - startTime;
            updateTime = timeSwapBuff + timeInMilliseconds;
            int secs = (int) (updateTime / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int milliseconds = (int) (updateTime % 1000);
            tvTimer.setText("" + mins + ":" + String.format("%02d", secs));
            handler.postDelayed(this, 0);
        }
    };
}