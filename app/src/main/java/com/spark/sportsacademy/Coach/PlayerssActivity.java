package com.spark.sportsacademy.Coach;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.R;

import java.util.Calendar;

public class PlayerssActivity extends AppCompatActivity {

    private static final int REQUEST_EDIT_PERFORMANCE = 101;
    private static final String TAG = "PlayerssActivity";

    // UI
    private TextView txtName, txtAgeCategory, txtStatus;
    // Cricket Stats
    private TextView txtBatting, txtBowling, txtFielding, txtFitness, txtDiscipline;
    private android.widget.LinearLayout layoutCricketStats1, layoutCricketStats2;
    
    // Football Stats
    private TextView txtDefense, txtStamina, txtShooting, txtPassing, txtDrilling;
    private android.widget.LinearLayout layoutFootballStats1, layoutFootballStats2;

    private ImageView icEdit;
    private TextView txtAttendance;
    private ProgressBar progressAttendance;

    // Critical: Player's phone (Firebase key)
    private String playerPhone;
    private String playerSport = "Cricket"; // Default

    // Firebase reference
    private DatabaseReference playerRef;
    private DatabaseReference studentAttendanceRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playerss);

        // Set status bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        initViews();

        // 1️⃣ Extract player phone (Firebase key)
        if (!extractAndValidatePlayerPhone()) {
            finish();
            return;
        }

        
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            Intent intent = new Intent(PlayerssActivity.this, CoachStudentsFragment.class);
            finish();
        });

        // 2️⃣ Setup Firebase for direct "players" node
        playerRef = FirebaseDatabase.getInstance()
                .getReference("Players")
                .child(playerPhone);

        studentAttendanceRef = FirebaseDatabase.getInstance()
                .getReference("StudentAttendance");

        // 3️⃣ Load player data
        loadPlayerData();

        // 4️⃣ Calculate and display attendance percentage
        calculateAttendancePercentage();

        // 5️⃣ Edit button
        setupEditButton();
    }

    private void initViews() {
        txtName = findViewById(R.id.txtName);
        txtAgeCategory = findViewById(R.id.txtAgeCategory);
        txtStatus = findViewById(R.id.txtStatus);
        
        // Cricket Views
        txtBatting = findViewById(R.id.txtBatting);
        txtBowling = findViewById(R.id.txtBowling);
        txtFielding = findViewById(R.id.txtFielding);
        txtFitness = findViewById(R.id.txtFitness);
        txtDiscipline = findViewById(R.id.txtDiscipline);
        layoutCricketStats1 = findViewById(R.id.layoutCricketStats1);
        layoutCricketStats2 = findViewById(R.id.layoutCricketStats2);

        // Football Views
        txtDefense = findViewById(R.id.txtDefense);
        txtStamina = findViewById(R.id.txtStamina);
        txtShooting = findViewById(R.id.txtShooting);
        txtPassing = findViewById(R.id.txtPassing);
        txtDrilling = findViewById(R.id.txtDrilling);
        layoutFootballStats1 = findViewById(R.id.layoutFootballStats1);
        layoutFootballStats2 = findViewById(R.id.layoutFootballStats2);

        icEdit = findViewById(R.id.ic_edit);
        txtAttendance = findViewById(R.id.txtAttendance);
        progressAttendance = findViewById(R.id.progressAttendance);
    }

    private boolean extractAndValidatePlayerPhone() {
        Intent intent = getIntent();
        if (intent == null) {
            Toast.makeText(this, "Error: No data received", Toast.LENGTH_SHORT).show();
            return false;
        }

        playerPhone = intent.getStringExtra("playerPhone");

        if (playerPhone == null || playerPhone.trim().isEmpty()) {
            Toast.makeText(this, "Player ID missing!", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "playerPhone is null or empty");
            return false;
        }

        playerPhone = playerPhone.trim();
        Log.d(TAG, "Player phone key: " + playerPhone);
        return true;
    }

    private void loadPlayerData() {
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(PlayerssActivity.this, "Player not found in database", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                // Safely fetch all fields (string or numeric)
                String name = safeGetString(snapshot, "name");
                String sport = safeGetString(snapshot, "sport");
                String session = safeGetString(snapshot, "session");
                Boolean isActive = snapshot.child("active").getValue(Boolean.class);
                if (isActive == null) isActive = true;
                
                playerSport = sport;

                // Display Data
                txtName.setText(!name.isEmpty() ? name : "N/A");
                txtAgeCategory.setText(
                        (!sport.isEmpty() ? sport : "N/A") + " • " + (!session.isEmpty() ? session : "N/A")
                );
                
                if (isActive) {
                    txtStatus.setText("Active");
                    txtStatus.setTextColor(android.graphics.Color.parseColor("#00C853"));
                    icEdit.setVisibility(android.view.View.VISIBLE);
                } else {
                    txtStatus.setText("Inactive");
                    txtStatus.setTextColor(android.graphics.Color.RED);
                    icEdit.setVisibility(android.view.View.GONE);
                }

                // Check Sport and Show Relevant UI
                DataSnapshot perf = snapshot.child("performance");
                
                if (sport.equalsIgnoreCase("Football")) {
                    // Show Football, Hide Cricket
                    layoutCricketStats1.setVisibility(android.view.View.GONE);
                    layoutCricketStats2.setVisibility(android.view.View.GONE);
                    layoutFootballStats1.setVisibility(android.view.View.VISIBLE);
                    layoutFootballStats2.setVisibility(android.view.View.VISIBLE);
                    
                    txtDefense.setText(getPerf(perf, "defense"));
                    txtStamina.setText(getPerf(perf, "stamina"));
                    txtShooting.setText(getPerf(perf, "shooting"));
                    txtPassing.setText(getPerf(perf, "passing"));
                    txtDrilling.setText(getPerf(perf, "drilling"));
                    
                } else {
                    // Default to Cricket
                    layoutCricketStats1.setVisibility(android.view.View.VISIBLE);
                    layoutCricketStats2.setVisibility(android.view.View.VISIBLE);
                    layoutFootballStats1.setVisibility(android.view.View.GONE);
                    layoutFootballStats2.setVisibility(android.view.View.GONE);
                    
                    txtBatting.setText(getPerf(perf, "batting"));
                    txtBowling.setText(getPerf(perf, "bowling"));
                    txtFielding.setText(getPerf(perf, "fielding"));
                    txtFitness.setText(getPerf(perf, "fitness"));
                    txtDiscipline.setText(getPerf(perf, "discipline"));
                }

                Log.d(TAG, "Loaded player: " + name + " | Sport: " + sport);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Firebase error: " + error.getMessage());
                Toast.makeText(PlayerssActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void calculateAttendancePercentage() {
        // Get current year and month
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH); // 0-11

        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String monthMMM = monthAbbreviations[currentMonth];
        String year = String.valueOf(currentYear);

        // Reference to student's attendance for current month
        studentAttendanceRef.child(playerPhone)
                .child(year)
                .child(monthMMM)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalDays = 0;
                        int presentDays = 0;
                        int absentDays = 0;
                        int holidayDays = 0;

                        // Count attendance for each day
                        for (DataSnapshot daySnapshot : snapshot.getChildren()) {
                            String status = daySnapshot.getValue(String.class);
                            if (status != null) {
                                totalDays++;
                                if ("Present".equals(status)) {
                                    presentDays++;
                                } else if ("Absent".equals(status)) {
                                    absentDays++;
                                } else if ("Holiday".equals(status)) {
                                    holidayDays++;
                                }
                            }
                        }

                        // Calculate percentage (excluding holidays from total)
                        int workingDays = totalDays - holidayDays;
                        int attendancePercentage = 0;

                        if (workingDays > 0) {
                            attendancePercentage = (int) ((presentDays * 100.0) / workingDays);
                        }

                        // Update UI
                        txtAttendance.setText(attendancePercentage + "%");
                        progressAttendance.setProgress(attendancePercentage);

                        Log.d(TAG, "Attendance: Present=" + presentDays + ", Absent=" + absentDays +
                                ", Holiday=" + holidayDays + ", Percentage=" + attendancePercentage + "%");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to load attendance: " + error.getMessage());
                        txtAttendance.setText("0%");
                        progressAttendance.setProgress(0);
                    }
                });
    }

    private String safeGetString(DataSnapshot snapshot, String key) {
        Object value = snapshot.child(key).getValue();
        return value != null ? String.valueOf(value) : "";
    }

    private String getPerf(DataSnapshot perf, String key) {
        if (perf == null) return "0%";
        String val = perf.child(key).getValue(String.class);
        return (val != null && !val.isEmpty()) ? val : "0%";
    }

    private void setupEditButton() {
        icEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, PerformanceeditActivity.class);
            intent.putExtra("playerId", playerPhone);
            intent.putExtra("sport_type", playerSport);
            
            if (playerSport.equalsIgnoreCase("Football")) {
                intent.putExtra("defense", txtDefense.getText().toString());
                intent.putExtra("stamina", txtStamina.getText().toString());
                intent.putExtra("shooting", txtShooting.getText().toString());
                intent.putExtra("passing", txtPassing.getText().toString());
                intent.putExtra("drilling", txtDrilling.getText().toString());
            } else {
                intent.putExtra("batting", txtBatting.getText().toString());
                intent.putExtra("bowling", txtBowling.getText().toString());
                intent.putExtra("fielding", txtFielding.getText().toString());
                intent.putExtra("fitness", txtFitness.getText().toString());
                intent.putExtra("discipline", txtDiscipline.getText().toString());
            }
            
            startActivityForResult(intent, REQUEST_EDIT_PERFORMANCE);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT_PERFORMANCE && resultCode == RESULT_OK && data != null) {
            if (playerSport.equalsIgnoreCase("Football")) {
                txtDefense.setText(data.getStringExtra("defense"));
                txtStamina.setText(data.getStringExtra("stamina"));
                txtShooting.setText(data.getStringExtra("shooting"));
                txtPassing.setText(data.getStringExtra("passing"));
                txtDrilling.setText(data.getStringExtra("drilling"));
            } else {
                txtBatting.setText(data.getStringExtra("batting"));
                txtBowling.setText(data.getStringExtra("bowling"));
                txtFielding.setText(data.getStringExtra("fielding"));
                txtFitness.setText(data.getStringExtra("fitness"));
                txtDiscipline.setText(data.getStringExtra("discipline"));
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (playerPhone != null) {
            loadPlayerData();
            calculateAttendancePercentage(); // Refresh attendance on resume
        }
    }
}
