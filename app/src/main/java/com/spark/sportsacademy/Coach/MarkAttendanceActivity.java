package com.spark.sportsacademy.Coach;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Coach.Adapter.MarkAttendanceAdapter;
import com.spark.sportsacademy.Coach.Model.PlayerAttendModel;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MarkAttendanceActivity extends AppCompatActivity {

    TextView tvSelectedDate;
    RecyclerView rvMarkAttendance;
    Button btnSaveAttendance, btnResetAttendance, btnSetHoliday;
    Spinner spSession;
    TextView btnAll, btnU10, btnU12, btnU14, btnU16, btnU19, btnOpen;

    List<PlayerAttendModel> list;
    List<PlayerAttendModel> allStudentsList; // Store all students
    MarkAttendanceAdapter adapter;

    DatabaseReference attendanceRef, playersRef, studentAttendanceRef;

    String academyId, selectedDate, selectedSession = "All", selectedAge = null;
    boolean isHoliday = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        // Set status bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        rvMarkAttendance = findViewById(R.id.rvMarkAttendance);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);
        btnResetAttendance = findViewById(R.id.btnResetAttendance);
        btnSetHoliday = findViewById(R.id.btnSetHoliday);
        spSession = findViewById(R.id.spSession);

        btnAll = findViewById(R.id.btnAll);
        btnU10 = findViewById(R.id.btnU10);
        btnU12 = findViewById(R.id.btnU12);
        btnU14 = findViewById(R.id.btnU14);
        btnU16 = findViewById(R.id.btnU16);
        btnU19 = findViewById(R.id.btnU19);
        btnOpen = findViewById(R.id.btnOpen);
        
        // Back Button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Get date from intent - it comes as "Date" in dd/MM/yyyy format
        String dateFromIntent = getIntent().getStringExtra("Date");
        
        if (dateFromIntent != null && !dateFromIntent.isEmpty()) {
            // Convert from dd/MM/yyyy to yyyy-MM-dd
            try {
                String[] parts = dateFromIntent.split("/");
                if (parts.length == 3) {
                    selectedDate = parts[2] + "-" + parts[1] + "-" + parts[0]; // yyyy-MM-dd
                    tvSelectedDate.setText(dateFromIntent);
                } else {
                    selectedDate = dateFromIntent;
                    tvSelectedDate.setText(selectedDate);
                }
            } catch (Exception e) {
                selectedDate = dateFromIntent;
                tvSelectedDate.setText(selectedDate);
            }
        } else {
            // Fallback to old key if exists
            selectedDate = getIntent().getStringExtra("selectedDate");
            tvSelectedDate.setText(selectedDate != null ? selectedDate : "Not Selected");
        }

        // Get selected session from intent (passed from CoachAttendanceFragment)
        String sessionFromIntent = getIntent().getStringExtra("selectedSession");
        if (sessionFromIntent != null && !sessionFromIntent.isEmpty()) {
            selectedSession = sessionFromIntent;
        }

        // Get academy ID saved after login
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Academy ID Missing! Please Login Again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        attendanceRef = FirebaseDatabase.getInstance().getReference("Attendance").child(academyId);
        playersRef = FirebaseDatabase.getInstance().getReference("Players");
        studentAttendanceRef = FirebaseDatabase.getInstance().getReference("StudentAttendance");

        list = new ArrayList<>();
        allStudentsList = new ArrayList<>();

        adapter = new MarkAttendanceAdapter(this, list);
        rvMarkAttendance.setLayoutManager(new LinearLayoutManager(this));
        rvMarkAttendance.setAdapter(adapter);

        // Setup session spinner
        setupSessionSpinner();

        loadStudents();  // Fetch student list from Firebase

        btnAll.setOnClickListener(v -> { selectedAge = null; updateAgeUI(btnAll); applyFilters(); });
        btnU10.setOnClickListener(v -> { selectedAge = "U-10"; updateAgeUI(btnU10); applyFilters(); });
        btnU12.setOnClickListener(v -> { selectedAge = "U-12"; updateAgeUI(btnU12); applyFilters(); });
        btnU14.setOnClickListener(v -> { selectedAge = "U-14"; updateAgeUI(btnU14); applyFilters(); });
        btnU16.setOnClickListener(v -> { selectedAge = "U-16"; updateAgeUI(btnU16); applyFilters(); });
        btnU19.setOnClickListener(v -> { selectedAge = "U-19"; updateAgeUI(btnU19); applyFilters(); });
        btnOpen.setOnClickListener(v -> { selectedAge = "Senior"; updateAgeUI(btnOpen); applyFilters(); });

        btnSaveAttendance.setOnClickListener(v -> saveAttendance());
        btnResetAttendance.setOnClickListener(v -> resetAttendance());
        btnSetHoliday.setOnClickListener(v -> showHolidayConfirmationDialog());
    }

    private void setupSessionSpinner() {
        ArrayList<String> sessions = new ArrayList<>();
        sessions.add("All");
        sessions.add("Morning");
        sessions.add("Evening");
        sessions.add("Full Day");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                R.layout.spinner_item, sessions);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spSession.setAdapter(adapter);

        // Set the selected session from intent
        int position = sessions.indexOf(selectedSession);
        if (position >= 0) {
            spSession.setSelection(position);
        }

        spSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSession = sessions.get(position);
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void applyFilters() {
        list.clear();

        for (PlayerAttendModel student : allStudentsList) {
            boolean matchesSession = selectedSession.equals("All") ||
                    (student.getSession() != null && student.getSession().equals(selectedSession));
            boolean matchesAge = selectedAge == null ||
                    (student.getAgeGroup() != null && student.getAgeGroup().equalsIgnoreCase(selectedAge));

            if (matchesSession && matchesAge) {
                list.add(student);
            }
        }

        adapter.notifyDataSetChanged();
        String filterMsg = "Showing " + list.size() + " students";
        if (!selectedSession.equals("All")) filterMsg += " for " + selectedSession;
        if (selectedAge != null) filterMsg += " (" + selectedAge + ")";
        Toast.makeText(this, filterMsg, Toast.LENGTH_SHORT).show();
    }

    private void updateAgeUI(TextView selectedView) {
        TextView[] allAges = {btnAll, btnU10, btnU12, btnU14, btnU16, btnU19, btnOpen};

        for (TextView btn : allAges) {
            if (btn == selectedView) {
                btn.setBackgroundResource(R.drawable.bg_chip_selected);
                btn.setTextColor(Color.WHITE);
            } else {
                btn.setBackgroundResource(R.drawable.bg_chip_selected_white);
                btn.setTextColor(Color.parseColor("#5A5A5A"));
            }
        }
    }

    private void loadStudents() {

        Toast.makeText(this, "Loading Students...", Toast.LENGTH_SHORT).show();

        playersRef.orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        allStudentsList.clear();

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            String id = ds.getKey();
                            String name = ds.child("name").getValue(String.class);
                            String phone = ds.child("phone").getValue(String.class);
                            String session = ds.child("session").getValue(String.class);
                            String ageGroup = ds.child("ageGroup").getValue(String.class);
                            Boolean isActive = ds.child("active").getValue(Boolean.class);

                            if (id != null && name != null && (isActive == null || isActive)) {
                                PlayerAttendModel model = new PlayerAttendModel(id, name, phone != null ? phone : "");
                                model.setSession(session != null ? session : "");
                                model.setAgeGroup(ageGroup != null ? ageGroup : "");
                                allStudentsList.add(model);
                            }
                        }

                        // Filter students
                        applyFilters();

                        if (allStudentsList.isEmpty()) {
                            Toast.makeText(MarkAttendanceActivity.this, "No Students Found!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MarkAttendanceActivity.this, "Students Loaded", Toast.LENGTH_SHORT).show();
                            // After loading students, load their attendance from Firebase
                            loadAttendanceFromFirebase();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MarkAttendanceActivity.this,
                                "Failed to Load: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadAttendanceFromFirebase() {
        if (selectedDate == null || selectedDate.isEmpty()) {
            return;
        }

        // Parse the selected date (format: YYYY-MM-DD)
        String[] dateParts = selectedDate.split("-");
        if (dateParts.length != 3) {
            return;
        }

        String year = dateParts[0];
        int monthIndex = Integer.parseInt(dateParts[1]) - 1; // 0-11
        String day = String.format("%02d", Integer.parseInt(dateParts[2]));

        // Month abbreviations
        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        if (monthIndex < 0 || monthIndex > 11) {
            return;
        }

        String monthMMM = monthAbbreviations[monthIndex];

        // Load attendance for each student in the current filtered list
        for (PlayerAttendModel student : list) {
            if (student.getPhone() != null && !student.getPhone().isEmpty()) {
                studentAttendanceRef.child(student.getPhone())
                        .child(year)
                        .child(monthMMM)
                        .child(day)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    String status = snapshot.getValue(String.class);
                                    if ("Present".equals(status)) {
                                        student.setPresent(true);
                                        student.setStatusSaved(true);
                                    } else if ("Absent".equals(status)) {
                                        student.setPresent(false);
                                        student.setStatusSaved(true);
                                    } else if ("Holiday".equals(status)) {
                                        // Mark as holiday
                                        isHoliday = true;
                                        updateUIForHoliday();
                                    }
                                    adapter.notifyDataSetChanged();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                // Handle error silently
                            }
                        });
            }
        }
    }

    private void resetAttendance() {
        // Reset all students to default (Present)
        for (PlayerAttendModel student : list) {
            student.setPresent(true);
            student.setStatusSaved(true);
        }
        isHoliday = false;
        tvSelectedDate.setText(getIntent().getStringExtra("Date")); // Restore original date text
        // Reset card background if we had a reference, but we color the text/dot instead
        tvSelectedDate.setTextColor(Color.WHITE);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Attendance Reset to Default (All Present)", Toast.LENGTH_SHORT).show();
    }

    private void showHolidayConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Set Holiday")
                .setMessage("Do you want to set this day as a Holiday for " + selectedSession + " session?")
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        setHoliday();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setHoliday() {
        isHoliday = true;
        updateUIForHoliday();
        
        // Immediately save holiday to Firebase
        saveHolidayToFirebase();
    }
    
    private void saveHolidayToFirebase() {
        // Parse the selected date (format: YYYY-MM-DD)
        String[] dateParts = selectedDate.split("-");
        if (dateParts.length != 3) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return;
        }

        String year = dateParts[0];
        int monthIndex = Integer.parseInt(dateParts[1]) - 1; // 0-11
        String day = String.format("%02d", Integer.parseInt(dateParts[2]));

        // Month abbreviations
        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        if (monthIndex < 0 || monthIndex > 11) {
            Toast.makeText(this, "Invalid month", Toast.LENGTH_SHORT).show();
            return;
        }

        String monthMMM = monthAbbreviations[monthIndex];

        // Old structure for backward compatibility
        HashMap<String, Object> attendanceMap = new HashMap<>();

        // Collect all tasks for batch save
        java.util.List<com.google.android.gms.tasks.Task<Void>> tasks = new java.util.ArrayList<>();

        // Save "Holiday" status for students in current filtered list only
        for (PlayerAttendModel student : list) {
            // Save to old structure: Attendance/{academyId}/{date}/{studentId}
            attendanceMap.put(student.getId(), "Holiday");

            // Save to new structure: StudentAttendance/{studentPhone}/{year}/{MonthMMM}/{day}
            if (student.getPhone() != null && !student.getPhone().isEmpty()) {
                com.google.android.gms.tasks.Task<Void> task = studentAttendanceRef.child(student.getPhone())
                        .child(year)
                        .child(monthMMM)
                        .child(day)
                        .setValue("Holiday");
                tasks.add(task);
            }
        }

        // Save to old structure
        com.google.android.gms.tasks.Task<Void> oldStructureTask = attendanceRef.child(selectedDate)
                .updateChildren(attendanceMap);
        tasks.add(oldStructureTask);

        // Wait for all tasks to complete
        com.google.android.gms.tasks.Tasks.whenAll(tasks)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Holiday Saved for " + selectedSession + " session!", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error saving holiday: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void updateUIForHoliday() {
        // Change the date text color to indicate holiday
        tvSelectedDate.setText("HOLIDAY");
        tvSelectedDate.setTextColor(Color.parseColor("#C62828")); // Reddish for holiday alert
    }

    private void saveAttendance() {
        // Parse the selected date (format: YYYY-MM-DD or similar)
        String[] dateParts = selectedDate.split("-");
        if (dateParts.length != 3) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return;
        }

        String year = dateParts[0];
        int monthIndex = Integer.parseInt(dateParts[1]) - 1; // 0-11
        String day = String.format("%02d", Integer.parseInt(dateParts[2]));

        // Month abbreviations
        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        if (monthIndex < 0 || monthIndex > 11) {
            Toast.makeText(this, "Invalid month", Toast.LENGTH_SHORT).show();
            return;
        }

        String monthMMM = monthAbbreviations[monthIndex];

        // Old structure for backward compatibility
        HashMap<String, Object> attendanceMap = new HashMap<>();

        final int[] savedCount = {0}; // Use array to make it effectively final
        final int totalStudents = list.size();

        // Collect all tasks for batch save
        java.util.List<com.google.android.gms.tasks.Task<Void>> tasks = new java.util.ArrayList<>();

        // If it's a holiday, save "Holiday" status for students in current filtered list
        if (isHoliday) {
            for (PlayerAttendModel student : list) {
                // Save to old structure: Attendance/{academyId}/{date}/{studentId}
                attendanceMap.put(student.getId(), "Holiday");

                // Save to new structure: StudentAttendance/{studentPhone}/{year}/{MonthMMM}/{day}
                if (student.getPhone() != null && !student.getPhone().isEmpty()) {
                    com.google.android.gms.tasks.Task<Void> task = studentAttendanceRef.child(student.getPhone())
                            .child(year)
                            .child(monthMMM)
                            .child(day)
                            .setValue("Holiday");
                    tasks.add(task);
                    savedCount[0]++;
                }
            }
        } else {
            // Normal attendance save for students in current filtered list
            for (PlayerAttendModel student : list) {
                String status = student.isPresent() ? "Present" : "Absent";

                // Save to old structure: Attendance/{academyId}/{date}/{studentId}
                attendanceMap.put(student.getId(), status);

                // Save to new structure: StudentAttendance/{studentPhone}/{year}/{MonthMMM}/{day}
                if (student.getPhone() != null && !student.getPhone().isEmpty()) {
                    com.google.android.gms.tasks.Task<Void> task = studentAttendanceRef.child(student.getPhone())
                            .child(year)
                            .child(monthMMM)
                            .child(day)
                            .setValue(status);
                    tasks.add(task);
                    savedCount[0]++;
                }
            }
        }

        // Save to old structure first
        com.google.android.gms.tasks.Task<Void> oldStructureTask = attendanceRef.child(selectedDate)
                .updateChildren(attendanceMap);
        tasks.add(oldStructureTask);

        // Wait for all tasks to complete
        com.google.android.gms.tasks.Tasks.whenAll(tasks)
                .addOnSuccessListener(unused -> {
                    String message = isHoliday ?
                            "Holiday Saved for " + selectedSession + " session!" :
                            "Attendance Saved for " + selectedSession + " session! (" + savedCount[0] + "/" + totalStudents + " students)";
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error saving attendance: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
