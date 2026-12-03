// File: app/src/main/java/com/spark/academyapp/Coach/PerformanceeditActivity.java
package com.spark.sportsacademy.Coach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.spark.sportsacademy.R;

import java.util.HashMap;

public class PerformanceeditActivity extends AppCompatActivity {

    private static final String TAG = "PerformanceEdit";

    // Cricket
    private SeekBar progBatting, progBowling, progFielding, progFitness, progDiscipline;
    private TextView txtBatting, txtBowling, txtFielding, txtFitness, txtDiscipline;
    
    // Football
    private SeekBar progDefense, progStamina, progShooting, progPassing, progDrilling;
    private TextView txtDefense, txtStamina, txtShooting, txtPassing, txtDrilling;

    private Button btnSave;

    private DatabaseReference performanceRef;
    private String playerId;           // Phone number (cleaned)
    private String academyId;          // From SharedPreferences
    private String sportType = "Cricket"; // Default
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performanceedit);

        // === 1. GET ACADEMY ID ===
        sharedPreferences = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sharedPreferences.getString("academyId", null);
        if (academyId == null) {
            Toast.makeText(this, "Academy not logged in!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // === 2. GET PLAYER ID (phone) & SPORT ===
        playerId = getIntent().getStringExtra("playerId");
        if (getIntent().hasExtra("sport_type")) {
            sportType = getIntent().getStringExtra("sport_type");
        }
        
        if (playerId == null || playerId.isEmpty()) {
            playerId = sharedPreferences.getString("phone", null);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
        });

        
        Log.d(TAG, "Player ID: " + playerId + " | Academy ID: " + academyId + " | Sport: " + sportType);
        if (playerId == null || playerId.isEmpty()) {
            Toast.makeText(this, "Player ID not found!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // === 3. INITIALIZE UI ===
        // Cricket Views
        txtBatting = findViewById(R.id.txtBatting);
        txtBowling = findViewById(R.id.txtBowling);
        txtFielding = findViewById(R.id.txtFielding);
        txtFitness = findViewById(R.id.txtFitness);
        txtDiscipline = findViewById(R.id.txtDiscipline);

        progBatting = findViewById(R.id.progBatting);
        progBowling = findViewById(R.id.progBowling);
        progFielding = findViewById(R.id.progFielding);
        progFitness = findViewById(R.id.progFitness);
        progDiscipline = findViewById(R.id.progDiscipline);
        
        // Football Views
        txtDefense = findViewById(R.id.txtDefense);
        txtStamina = findViewById(R.id.txtStamina);
        txtShooting = findViewById(R.id.txtShooting);
        txtPassing = findViewById(R.id.txtPassing);
        txtDrilling = findViewById(R.id.txtDrilling);

        progDefense = findViewById(R.id.progDefense);
        progStamina = findViewById(R.id.progStamina);
        progShooting = findViewById(R.id.progShooting);
        progPassing = findViewById(R.id.progPassing);
        progDrilling = findViewById(R.id.progDrilling);

        btnSave = findViewById(R.id.btnSave);
        
        // Cards
        androidx.cardview.widget.CardView cardCricket = findViewById(R.id.cardCricket);
        androidx.cardview.widget.CardView cardFootball = findViewById(R.id.cardFootball);

        // Toggle Visibility
        if (sportType != null && sportType.equalsIgnoreCase("Football")) {
            cardCricket.setVisibility(android.view.View.GONE);
            cardFootball.setVisibility(android.view.View.VISIBLE);
        } else {
            cardCricket.setVisibility(android.view.View.VISIBLE);
            cardFootball.setVisibility(android.view.View.GONE);
        }

        // === 4. LOAD INITIAL VALUES FROM INTENT ===
        loadInitialValues();

        // === 5. SETUP SEEKBARS ===
        if (sportType != null && sportType.equalsIgnoreCase("Football")) {
            setupSeekBar(progDefense, txtDefense);
            setupSeekBar(progStamina, txtStamina);
            setupSeekBar(progShooting, txtShooting);
            setupSeekBar(progPassing, txtPassing);
            setupSeekBar(progDrilling, txtDrilling);
        } else {
            setupSeekBar(progBatting, txtBatting);
            setupSeekBar(progBowling, txtBowling);
            setupSeekBar(progFielding, txtFielding);
            setupSeekBar(progFitness, txtFitness);
            setupSeekBar(progDiscipline, txtDiscipline);
        }

        // === 6. FIREBASE REFERENCE ===
        performanceRef = FirebaseDatabase.getInstance()
                .getReference("Players")
                .child(playerId)
                .child("performance");

        Log.d(TAG, "Firebase Path: players/" + playerId + "/performance");

        // === 7. SAVE BUTTON ===
        btnSave.setOnClickListener(v -> savePerformance());
    }

    private void loadInitialValues() {
        Intent intent = getIntent();
        if (intent != null) {
            if (sportType != null && sportType.equalsIgnoreCase("Football")) {
                setTextIfNotNull(txtDefense, intent.getStringExtra("defense"), "0%");
                setTextIfNotNull(txtStamina, intent.getStringExtra("stamina"), "0%");
                setTextIfNotNull(txtShooting, intent.getStringExtra("shooting"), "0%");
                setTextIfNotNull(txtPassing, intent.getStringExtra("passing"), "0%");
                setTextIfNotNull(txtDrilling, intent.getStringExtra("drilling"), "0%");
            } else {
                setTextIfNotNull(txtBatting, intent.getStringExtra("batting"), "0%");
                setTextIfNotNull(txtBowling, intent.getStringExtra("bowling"), "0%");
                setTextIfNotNull(txtFielding, intent.getStringExtra("fielding"), "0%");
                setTextIfNotNull(txtFitness, intent.getStringExtra("fitness"), "0%");
                setTextIfNotNull(txtDiscipline, intent.getStringExtra("discipline"), "0%");
            }
        }
    }

    private void setTextIfNotNull(TextView tv, String value, String fallback) {
        tv.setText(value != null ? value : fallback);
    }

    private void setupSeekBar(SeekBar seekBar, TextView textView) {
        int progress = getPercentage(textView.getText().toString());
        seekBar.setProgress(progress);
        updateSeekBarColor(seekBar, textView, progress);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textView.setText(progress + "%");
                updateSeekBarColor(seekBar, textView, progress);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void updateSeekBarColor(SeekBar seekBar, TextView textView, int progress) {
        int color;
        if (progress >= 80) {
            color = 0xFF4CAF50; // Green
        } else if (progress >= 50) {
            color = 0xFFFF9800; // Orange
        } else {
            color = 0xFFF44336; // Red
        }

        textView.setTextColor(color);
        
        // Tint the custom thumb
        if (seekBar.getThumb() != null) {
            seekBar.getThumb().setTint(color);
        }
        
        // Tint only the progress layer of the custom drawable
        android.graphics.drawable.Drawable drawable = seekBar.getProgressDrawable();
        if (drawable instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable layerDrawable = (android.graphics.drawable.LayerDrawable) drawable;
            android.graphics.drawable.Drawable progressDrawable = layerDrawable.findDrawableByLayerId(android.R.id.progress);
            if (progressDrawable != null) {
                progressDrawable.setTint(color);
            }
        } else {
            // Fallback for standard drawables
            drawable.setTint(color);
        }
    }

    private int getPercentage(String text) {
        try {
            return Integer.parseInt(text.replace("%", "").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // === SAVE TO FIREBASE ===
    private void savePerformance() {
        if (playerId == null || academyId == null) {
            Toast.makeText(this, "Missing player or academy ID", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> data = new HashMap<>();
        Intent resultIntent = new Intent();
        
        if (sportType != null && sportType.equalsIgnoreCase("Football")) {
            data.put("defense", txtDefense.getText().toString());
            data.put("stamina", txtStamina.getText().toString());
            data.put("shooting", txtShooting.getText().toString());
            data.put("passing", txtPassing.getText().toString());
            data.put("drilling", txtDrilling.getText().toString());
            
            resultIntent.putExtra("defense", txtDefense.getText().toString());
            resultIntent.putExtra("stamina", txtStamina.getText().toString());
            resultIntent.putExtra("shooting", txtShooting.getText().toString());
            resultIntent.putExtra("passing", txtPassing.getText().toString());
            resultIntent.putExtra("drilling", txtDrilling.getText().toString());
            
        } else {
            data.put("batting", txtBatting.getText().toString());
            data.put("bowling", txtBowling.getText().toString());
            data.put("fielding", txtFielding.getText().toString());
            data.put("fitness", txtFitness.getText().toString());
            data.put("discipline", txtDiscipline.getText().toString());
            
            resultIntent.putExtra("batting", txtBatting.getText().toString());
            resultIntent.putExtra("bowling", txtBowling.getText().toString());
            resultIntent.putExtra("fielding", txtFielding.getText().toString());
            resultIntent.putExtra("fitness", txtFitness.getText().toString());
            resultIntent.putExtra("discipline", txtDiscipline.getText().toString());
        }

        Log.d(TAG, "Saving performance: " + data);

        performanceRef.updateChildren(data) // Use updateChildren to keep other fields if any
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Performance saved for player: " + playerId);
                    Toast.makeText(this, "Performance saved!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Save failed: " + e.getMessage());
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}