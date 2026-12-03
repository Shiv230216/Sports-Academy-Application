package com.spark.sportsacademy.Coach; // ← change to your actual package name

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.onesignal.OneSignal;
import com.spark.sportsacademy.R;

public class CoachDashboardActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Force light mode to prevent theme change crashes
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coach_dashboard); // your XML layout

        // Set Status Bar color to match design system
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        // Initialize Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // OneSignal Tagging for Coach
        try {
            SharedPreferences sp = getSharedPreferences("academy_session", MODE_PRIVATE);
            String userId = sp.getString("userId", null);
            if (userId != null) {
                OneSignal.login(userId);
                OneSignal.getUser().addTag("role", "staff");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize Bottom Navigation
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        
        // Set colors programmatically - Terracotta for selected, Gray for unselected
        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },  // checked
            new int[] { -android.R.attr.state_checked }  // unchecked
        };
        int[] colors = new int[] {
            0xFFC1440E,  // Terracotta for selected (matching design system)
            0xFF757575   // Gray for unselected
        };
        ColorStateList colorStateList = new ColorStateList(states, colors);
        bottomNavigationView.setItemIconTintList(colorStateList);
        bottomNavigationView.setItemTextColor(colorStateList);

        // Default fragment (Home)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new CoachHomeFragment())
                    .commit();
            getSupportActionBar().setTitle("Home");
        }

        // Handle navigation item selection
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String title = "";

            int itemId = item.getItemId();

            // if-else conditions to choose fragments
            if (itemId == R.id.nav_home) {
                selectedFragment = new CoachHomeFragment();
                title = "Home";
            } else if (itemId == R.id.nav_attendance) {
                selectedFragment = new CoachAttendanceFragment();
                title = "Attendance";
            } else if (itemId == R.id.nav_announcements) {
                selectedFragment = new CoachAnnouncementsFragment();
                title = "Notifications";
            } else if (itemId == R.id.nav_students) {
                selectedFragment = new CoachStudentsFragment();
                title = "Students";
            }

            // Load selected fragment
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                getSupportActionBar().setTitle(title);
            }

            return true;
        });
    }
}
