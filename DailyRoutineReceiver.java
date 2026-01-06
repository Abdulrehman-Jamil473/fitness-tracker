package com.example.fitnesstracker;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.util.Calendar;
import java.util.Random;

public class DailyRoutineReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "fitness_tracker_notifications";

    // Copied from WorkoutActivity for standalone use
    private final String[] MONDAY_MEALS = {"Oatmeal with berries", "Grilled chicken breast", "Steamed veggies"};
    private final String[] MONDAY_EXERCISES = {"30 mins Chest Press", "15 mins Tricep Dips", "20 mins Cardio"};
    private final String[] TUESDAY_MEALS = {"Greek yogurt & honey", "Salmon & quinoa", "Green smoothie"};
    private final String[] TUESDAY_EXERCISES = {"30 mins Back Rows", "15 mins Bicep Curls", "20 mins HIIT"};
    private final String[] WEDNESDAY_MEALS = {"Scrambled eggs & toast", "Turkey wrap", "Fruit salad"};
    private final String[] WEDNESDAY_EXERCISES = {"30 mins Squats", "15 mins Lunges", "20 mins Running"};
    private final String[] THURSDAY_MEALS = {"Avocado toast", "Lean beef stir-fry", "Nuts & seeds"};
    private final String[] THURSDAY_EXERCISES = {"30 mins Shoulder Press", "15 mins Lateral Raises", "20 mins Jump Rope"};
    private final String[] FRIDAY_MEALS = {"Protein pancakes", "Tuna salad", "Cottage cheese"};
    private final String[] FRIDAY_EXERCISES = {"30 mins Deadlifts", "15 mins Plank", "20 mins Cycling"};
    private final String[] SATURDAY_MEALS = {"Smoothie bowl", "Pasta with tomato sauce", "Dark chocolate"};
    private final String[] SATURDAY_EXERCISES = {"45 mins Yoga", "30 mins Swimming", "Light Stretching"};
    private final String[] SUNDAY_MEALS = {"Waffles with syrup", "Roast chicken", "Ice cream treat"};
    private final String[] SUNDAY_EXERCISES = {"Active Rest Day", "60 mins Nature Walk", "Meditation"};

    @Override
    public void onReceive(Context context, Intent intent) {
        String meal = getDailyMeal();
        String exercise = getDailyExercise();
        String notificationText = "🍽️ Meal: " + meal + "\n💪 Exercise: " + exercise;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_fitness_man)
                .setContentTitle("Your Daily Routine")
                .setContentText("Here is your plan for today!")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(notificationText))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return; // Cannot show notification if permission is not granted
        }
        notificationManager.notify(1, builder.build());
    }

    private String getDailyMeal() {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        String[] meals;
        switch (day) {
            case Calendar.MONDAY: meals = MONDAY_MEALS; break;
            case Calendar.TUESDAY: meals = TUESDAY_MEALS; break;
            case Calendar.WEDNESDAY: meals = WEDNESDAY_MEALS; break;
            case Calendar.THURSDAY: meals = THURSDAY_MEALS; break;
            case Calendar.FRIDAY: meals = FRIDAY_MEALS; break;
            case Calendar.SATURDAY: meals = SATURDAY_MEALS; break;
            case Calendar.SUNDAY: meals = SUNDAY_MEALS; break;
            default: meals = MONDAY_MEALS; break;
        }
        return meals[new Random().nextInt(meals.length)];
    }

    private String getDailyExercise() {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        String[] exercises;
        switch (day) {
            case Calendar.MONDAY: exercises = MONDAY_EXERCISES; break;
            case Calendar.TUESDAY: exercises = TUESDAY_EXERCISES; break;
            case Calendar.WEDNESDAY: exercises = WEDNESDAY_EXERCISES; break;
            case Calendar.THURSDAY: exercises = THURSDAY_EXERCISES; break;
            case Calendar.FRIDAY: exercises = FRIDAY_EXERCISES; break;
            case Calendar.SATURDAY: exercises = SATURDAY_EXERCISES; break;
            case Calendar.SUNDAY: exercises = SUNDAY_EXERCISES; break;
            default: exercises = MONDAY_EXERCISES; break;
        }
        return exercises[new Random().nextInt(exercises.length)];
    }
}
