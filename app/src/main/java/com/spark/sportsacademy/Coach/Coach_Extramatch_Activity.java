package com.spark.sportsacademy.Coach;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.R;

import java.util.Calendar;
import java.util.Locale;

public class Coach_Extramatch_Activity extends AppCompatActivity {

    private TextView txtDate;
    private Spinner spinnerType, spinnerMonth;
    private View btnSave;
    private ImageView btnBack;
    
    private TextView tvHalfCoach, tvFullCoach, tvHalfUmpire, tvFullUmpire, tvTotal;

    private DatabaseReference extraMatchRef;
    private String academyId, coachId;
    
    private final String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
            
    private final String[] types = {"Half Day Coach", "Full Day Coach", "Half Day Umpire", "Full Day Umpire"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coach_extramatch);

        // Set status bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        initViews();
        setupFirebase();
        setupSpinners();

        btnBack.setOnClickListener(v -> finish());
        txtDate.setOnClickListener(v -> pickDate());
        btnSave.setOnClickListener(v -> saveExtraMatch());
    }

    private void initViews() {
        txtDate = findViewById(R.id.txtDate);
        
        // Set default date to today
        Calendar calendar = Calendar.getInstance();
        String today = String.format(java.util.Locale.US, "%02d/%02d/%d", 
                calendar.get(Calendar.DAY_OF_MONTH), 
                calendar.get(Calendar.MONTH) + 1, 
                calendar.get(Calendar.YEAR));
        txtDate.setText(today);
        spinnerType = findViewById(R.id.spinnerType);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        
        tvHalfCoach = findViewById(R.id.tvHalfCoach);
        tvFullCoach = findViewById(R.id.tvFullCoach);
        tvHalfUmpire = findViewById(R.id.tvHalfUmpire);
        tvFullUmpire = findViewById(R.id.tvFullUmpire);
        tvTotal = findViewById(R.id.tvTotal);
    }

    private final String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    private void setupFirebase() {
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);
        String phone = sp.getString("phone", null);
        coachId = FirebaseAuth.getInstance().getUid();

        if (phone != null) {
            // Link to attendance/{phone}
            extraMatchRef = FirebaseDatabase.getInstance().getReference("attendance")
                    .child(phone);

            // Load initial stats
            Calendar calendar = Calendar.getInstance();
            fetchStats(calendar.get(Calendar.MONTH), calendar.get(Calendar.YEAR));
        } else {
            Toast.makeText(this, "Phone number not found in session. Please login again.", Toast.LENGTH_LONG).show();
        }
    }

    private void setupSpinners() {
        // Type Spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_black, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        // Month Spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_black, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Set current month
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
        spinnerMonth.setSelection(currentMonth);

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fetchStats(position, Calendar.getInstance().get(Calendar.YEAR));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void pickDate() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.US, "%02d/%02d/%d", dayOfMonth, month + 1, year);
                    txtDate.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        
        // Disable future dates
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void saveExtraMatch() {
        if (extraMatchRef == null) {
            Toast.makeText(this, "Initializing data... please wait", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = txtDate.getText().toString();
        if (date.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = spinnerType.getSelectedItem().toString();
        
        // Parse date to get year and month for storage
        String[] parts = date.split("/");
        if (parts.length != 3) return;
        
        String day = parts[0];
        int monthIndex = Integer.parseInt(parts[1]) - 1; // 0-11
        String year = parts[2];
        
        // Validate future date again just in case
        Calendar selectedCal = Calendar.getInstance();
        selectedCal.set(Integer.parseInt(year), monthIndex, Integer.parseInt(day));
        // Reset time for accurate comparison
        selectedCal.set(Calendar.HOUR_OF_DAY, 0);
        selectedCal.set(Calendar.MINUTE, 0);
        selectedCal.set(Calendar.SECOND, 0);
        selectedCal.set(Calendar.MILLISECOND, 0);

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        if (selectedCal.after(today)) {
            Toast.makeText(this, "Cannot add attendance for future dates", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (monthIndex < 0 || monthIndex > 11) return;
        String monthMMM = monthAbbreviations[monthIndex];

        // Store under attendance/{phone}/{year}/{MMM}/{day}/{pushId}
        extraMatchRef.child(year).child(monthMMM).child(day).push().setValue(type)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Saved Successfully!", Toast.LENGTH_SHORT).show();
                    txtDate.setText("");
                    // Refresh stats if current month is selected
                    if (spinnerMonth.getSelectedItemPosition() == monthIndex) {
                        fetchStats(monthIndex, Integer.parseInt(year));
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void fetchStats(int month, int year) {
        if (extraMatchRef == null) return;

        String monthMMM = monthAbbreviations[month];
        String yearStr = String.valueOf(year);

        // Fetch Extra Matches
        extraMatchRef.child(yearStr).child(monthMMM).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int halfCoach = 0, fullCoach = 0, halfUmpire = 0, fullUmpire = 0;

                for (DataSnapshot daySnap : snapshot.getChildren()) {
                     // Check if it's the new structure (list of matches)
                     if (daySnap.hasChildren()) {
                         for (DataSnapshot matchSnap : daySnap.getChildren()) {
                             String type = matchSnap.getValue(String.class);
                             if (type != null) {
                                 switch (type) {
                                     case "Half Day Coach": halfCoach++; break;
                                     case "Full Day Coach": fullCoach++; break;
                                     case "Half Day Umpire": halfUmpire++; break;
                                     case "Full Day Umpire": fullUmpire++; break;
                                 }
                             }
                         }
                     } else {
                         // Legacy structure (single string value)
                         String type = daySnap.getValue(String.class);
                         if (type != null) {
                             switch (type) {
                                 case "Half Day Coach": halfCoach++; break;
                                 case "Full Day Coach": fullCoach++; break;
                                 case "Half Day Umpire": halfUmpire++; break;
                                 case "Full Day Umpire": fullUmpire++; break;
                             }
                         }
                     }
                }

                tvHalfCoach.setText(String.valueOf(halfCoach));
                tvFullCoach.setText(String.valueOf(fullCoach));
                tvHalfUmpire.setText(String.valueOf(halfUmpire));
                tvFullUmpire.setText(String.valueOf(fullUmpire));
                
                tvTotal.setText(String.valueOf(halfCoach + fullCoach + halfUmpire + fullUmpire));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Coach_Extramatch_Activity.this, "Failed to load matches", Toast.LENGTH_SHORT).show();
            }
        });
    }
}