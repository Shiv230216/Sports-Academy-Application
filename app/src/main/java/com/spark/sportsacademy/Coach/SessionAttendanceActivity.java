package com.spark.sportsacademy.Coach;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.spark.sportsacademy.R;

import java.util.Calendar;
import java.util.Locale;

public class SessionAttendanceActivity extends AppCompatActivity {

    private TextView txtDate;
    private Spinner spinnerSession;
    private View btnSave;
    private ImageView btnBack;

    private DatabaseReference sessionRef;
    private String academyId;

    private final String[] sessions = {"Morning", "Evening", "Night"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_attendance);

        initViews();
        setupFirebase();
        setupSpinner();

        btnBack.setOnClickListener(v -> finish());
        txtDate.setOnClickListener(v -> pickDate());
        btnSave.setOnClickListener(v -> saveSessionAttendance());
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
        spinnerSession = findViewById(R.id.spinnerSession);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupFirebase() {
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        String phone = sp.getString("phone", null);
        academyId = sp.getString("academyId", null);

        if (phone != null) {
            sessionRef = FirebaseDatabase.getInstance().getReference("SessionAttendance").child(phone);
        } else {
            Toast.makeText(this, "Phone number not found. Please login again.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item_black, sessions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSession.setAdapter(adapter);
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
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void saveSessionAttendance() {
        if (sessionRef == null) return;

        String date = txtDate.getText().toString();
        if (date.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        String session = spinnerSession.getSelectedItem().toString();

        String[] parts = date.split("/");
        if (parts.length != 3) return;

        String day = parts[0];
        int monthIndex = Integer.parseInt(parts[1]) - 1;
        String year = parts[2];
        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String monthMMM = monthAbbreviations[monthIndex];

        // Store under SessionAttendance/{phone}/{year}/{MMM}/{day}/{session} = true
        sessionRef.child(year).child(monthMMM).child(day).child(session).setValue(true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Session Attendance Saved!", Toast.LENGTH_SHORT).show();
                    txtDate.setText("");
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
