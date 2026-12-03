package com.spark.sportsacademy;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "onboarding_pref";
    private static final String KEY_COMPLETED = "completed";
    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        ProgressBar progressBar = findViewById(R.id.progressBar);

        // Optionally, you can animate the progress bar (not mandatory)
        // Here, using a simple handler delay
        new Handler().postDelayed(() -> checkOnboardingStatus(), SPLASH_DELAY);
    }

    private void checkOnboardingStatus() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        boolean isCompleted = prefs.getBoolean(KEY_COMPLETED, false);

        if (isCompleted) {

            startActivity(new Intent(MainActivity.this, HomeActivity.class));
        } else {
            // First time user → show onboarding screens
            startActivity(new Intent(MainActivity.this, OnboardActivity1.class));
        }

        finish(); // Close MainActivity
    }
}
