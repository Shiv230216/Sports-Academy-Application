package com.spark.sportsacademy.Student;

import android.content.res.ColorStateList;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.spark.sportsacademy.R;

public class StudentDashboardActivity extends AppCompatActivity {

    public BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Force light mode to prevent theme change crashes
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        bottomNavigationView = findViewById(R.id.student_bottom_nav);

        // Set colors programmatically to avoid resource loading issues
        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },  // checked
            new int[] { -android.R.attr.state_checked }  // unchecked
        };
        int[] colors = new int[] {
            0xFFC1440E,  // Terracotta orange for selected
            0xFF9E9E9E   // Light gray for unselected
        };
        ColorStateList colorStateList = new ColorStateList(states, colors);
        bottomNavigationView.setItemIconTintList(colorStateList);
        bottomNavigationView.setItemTextColor(colorStateList);

        // Subscribe to announcements topic
        com.spark.sportsacademy.service.ChannelSubscription.subscribeToTopic(this, "announcements");

        // Load default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.student_fragment_container, new StudentHomeFragment())
                    .commit();
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_student_home) {
                selectedFragment = new StudentHomeFragment();
            } else if (id == R.id.nav_student_progress) {
                selectedFragment = new StudentProgressFragment();
            } else if (id == R.id.nav_student_attendance) {
                selectedFragment = new StudentAttendanceFragment();
            } else if (id == R.id.nav_student_fees) {
                selectedFragment = new StudentFeesFragment();
            } else if (id == R.id.nav_student_activities) {
                selectedFragment = new StudentActivitiesFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.student_fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
    }
}
