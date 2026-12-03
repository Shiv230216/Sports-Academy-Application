package com.spark.sportsacademy;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.onesignal.OneSignal;

public class Dashboard extends AppCompatActivity {

    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Force light mode to prevent theme change crashes
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Sync Status Bar color with Toolbar
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // OneSignal Tagging for Admin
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

        // Setup Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Home"); // Default title
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            String title = "";

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selected = new HomeFragment();
                title = "Home";
                toolbar.setVisibility(android.view.View.GONE);
            } else if (id == R.id.nav_players) {
                selected = new PlayerFragment();
                title = "Players";
                toolbar.setVisibility(android.view.View.GONE);
            } else if (id == R.id.nav_attendance) {
                selected = new AttendanceFragment();
                title = "Attendance";
                toolbar.setVisibility(android.view.View.GONE);
            } else if (id == R.id.nav_trainers) {
                selected = new TrainerFragment();
                title = "Trainers";
                toolbar.setVisibility(android.view.View.GONE);
            } else if (id == R.id.nav_profile) {
                selected = new profileFragment();
                title = "Profile";
                toolbar.setVisibility(android.view.View.GONE);
            }

            if (selected != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, selected)
                        .commit();

                // 🔹 Update toolbar title
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(title);
                }
            }

            return true;
        });

        // Default fragment
        toolbar.setVisibility(android.view.View.GONE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new HomeFragment())
                .commit();
    }
}