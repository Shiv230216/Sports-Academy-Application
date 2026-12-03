package com.spark.sportsacademy;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Model.Trainer;

import android.app.AlertDialog;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.spark.sportsacademy.Adapter.TrainerCalendarAdapter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class TrainerDetailsActivity extends AppCompatActivity {

    private static final String TAG = "ATTENDANCE_DEBUG";

    // Views
    private ImageView ivBack, ivCoachImage;
    private TextView tvCoachName, tvCoachDesignation, tvCoachPhone, tvCoachEmail;
    private Spinner spinnerMonthSelector;
    private android.widget.EditText tvHalfDayCoach, tvFullDayCoach, tvHalfDayUmpire, tvFullDayUmpire; // Changed to EditText
    private TextView tvTotalSessions, tvTotalExtraMatches, monthYearText;
    private MaterialButton btnAddExpense;
    private RecyclerView calendarRecyclerView;
    private ImageView btnPreviousMonth, btnNextMonth;
    private TrainerCalendarAdapter calendarAdapter;

    // Firebase
    private DatabaseReference attendanceRef;
    private Trainer trainer;
    private final String currentYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));

    private final String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    
    // State
    private String selectedMonthAbbr = "";
    private int currentMonth, currentYearInt;
    private ArrayList<String> calendarDays = new ArrayList<>();
    private Map<String, String> attendanceStatus = new HashMap<>();
    private Map<String, Integer> matchCounts = new HashMap<>();
    private Map<String, Integer> sessionCounts = new HashMap<>();
    private DatabaseReference sessionRef;
    private DataSnapshot attendanceSnapshot, sessionSnapshot;
    private ValueEventListener attendanceListener, sessionListener;
    private String[] monthFullNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trainer_details);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        Log.d(TAG, "onCreate started");

        // Init Views
        ivBack = findViewById(R.id.ivBack);
        ivCoachImage = findViewById(R.id.ivCoachImage);
        tvCoachName = findViewById(R.id.tvCoachName);
        tvCoachDesignation = findViewById(R.id.tvCoachDesignation);
        tvCoachPhone = findViewById(R.id.tvCoachPhone);
        tvCoachEmail = findViewById(R.id.tvCoachEmail);
        spinnerMonthSelector = findViewById(R.id.spinnerMonthSelector);

        tvTotalSessions = findViewById(R.id.tvTotalSessions);
        tvTotalExtraMatches = findViewById(R.id.tvTotalExtraMatches);
        monthYearText = findViewById(R.id.monthYearText);
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView);
        btnPreviousMonth = findViewById(R.id.btnPreviousMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);

        btnAddExpense = findViewById(R.id.btnAddExpense);

        // Initialize Calendar State
        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH);
        currentYearInt = cal.get(Calendar.YEAR);
        updateMonthYearDisplay();

        setupCalendarNavigation();

        ivBack.setOnClickListener(v -> finish());

        // Get Trainer
        trainer = (Trainer) getIntent().getSerializableExtra("trainer");
        if (trainer == null) {
            Log.e(TAG, "Trainer object is NULL");
            Toast.makeText(this, "Trainer not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "Trainer loaded: " + trainer.getName() + " | Phone: " + trainer.getPhone());

        // Set Trainer Info
        tvCoachName.setText(trainer.getName());
        tvCoachDesignation.setText(trainer.getSport() + " - " + trainer.getSessionType());
        tvCoachPhone.setText(trainer.getPhone());
        tvCoachEmail.setText(trainer.getEmail());

        // Firebase ref
        attendanceRef = FirebaseDatabase.getInstance().getReference("attendance");
        sessionRef = FirebaseDatabase.getInstance().getReference("SessionAttendance");
        Log.d(TAG, "Firebase references set");

        btnAddExpense.setOnClickListener(v ->
                Toast.makeText(this, "Add Expense clicked", Toast.LENGTH_SHORT).show());
        
        // Initial load
        fetchData(currentMonth, currentYearInt);
    }

    private void setupCalendarNavigation() {
        btnPreviousMonth.setOnClickListener(v -> {
            if (currentMonth == 0) {
                currentMonth = 11;
                currentYearInt--;
            } else {
                currentMonth--;
            }
            updateMonthYearDisplay();
            fetchData(currentMonth, currentYearInt);
        });

        btnNextMonth.setOnClickListener(v -> {
            if (currentMonth == 11) {
                currentMonth = 0;
                currentYearInt++;
            } else {
                currentMonth++;
            }
            updateMonthYearDisplay();
            fetchData(currentMonth, currentYearInt);
        });
    }

    private void updateMonthYearDisplay() {
        monthYearText.setText(monthFullNames[currentMonth] + " " + currentYearInt);
        selectedMonthAbbr = monthAbbreviations[currentMonth];
    }

    private void fetchData(int month, int year) {
        if (trainer.getPhone() == null) return;

        // Remove old listeners
        if (attendanceListener != null) {
            attendanceRef.child(trainer.getPhone()).child(String.valueOf(currentYearInt)).child(monthAbbreviations[currentMonth]).removeEventListener(attendanceListener);
        }
        if (sessionListener != null) {
            sessionRef.child(trainer.getPhone()).child(String.valueOf(currentYearInt)).child(monthAbbreviations[currentMonth]).removeEventListener(sessionListener);
        }

        String monthMMM = monthAbbreviations[month];
        String yearStr = String.valueOf(year);

        // Fetch Extra Matches
        attendanceListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attendanceSnapshot = snapshot;
                processAndDisplayData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        };
        attendanceRef.child(trainer.getPhone()).child(yearStr).child(monthMMM).addValueEventListener(attendanceListener);

        // Fetch Session Attendance
        sessionListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sessionSnapshot = snapshot;
                processAndDisplayData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        };
        sessionRef.child(trainer.getPhone()).child(yearStr).child(monthMMM).addValueEventListener(sessionListener);
    }

    private void processAndDisplayData() {
        attendanceStatus.clear();
        matchCounts.clear();
        sessionCounts.clear();

        int totalRegularSessionsCount = 0;
        int totalExtraMatchesCount = 0;

        // Process Sessions (Regular Sessions)
        if (sessionSnapshot != null) {
            for (DataSnapshot daySnap : sessionSnapshot.getChildren()) {
                String day = daySnap.getKey();
                if (day == null) continue;
                
                int count = (int) daySnap.getChildrenCount();
                if (count > 0) {
                    sessionCounts.put(day, count);
                    attendanceStatus.put(day, "Full");
                    totalRegularSessionsCount += count;
                }
            }
        }

        // Process Extra Duties (Matches)
        if (attendanceSnapshot != null) {
            for (DataSnapshot daySnap : attendanceSnapshot.getChildren()) {
                if (daySnap.getKey().equals("manual_counts")) continue;
                String day = daySnap.getKey();
                if (day == null) continue;

                if (daySnap.hasChildren()) {
                    int count = (int) daySnap.getChildrenCount();
                    matchCounts.put(day, count);
                    totalExtraMatchesCount += count;
                    if (!attendanceStatus.containsKey(day)) {
                        attendanceStatus.put(day, "Full");
                    }
                } else {
                    String status = daySnap.getValue(String.class);
                    if (status != null) {
                        if (status.equals("Holiday")) {
                            attendanceStatus.put(day, "Holiday");
                        } else if (status.equals("Absent")) {
                            attendanceStatus.put(day, "No Status");
                        } else {
                            matchCounts.put(day, 1);
                            totalExtraMatchesCount += 1;
                            attendanceStatus.put(day, "Full");
                        }
                    }
                }
            }
        }
        
        // Update UI Counts
        tvTotalSessions.setText(String.valueOf(totalRegularSessionsCount));
        tvTotalExtraMatches.setText(String.valueOf(totalExtraMatchesCount));

        generateCalendarDays(currentYearInt, currentMonth);
    }


    private void generateCalendarDays(int year, int month) {
        calendarDays.clear();
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        int firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;

        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarDays.add("");
        }

        for (int i = 1; i <= daysInMonth; i++) {
            calendarDays.add(String.valueOf(i));
        }

        calendarAdapter = new TrainerCalendarAdapter(this, calendarDays, attendanceStatus, matchCounts, sessionCounts, year, month, this::showEditAttendanceDialog);
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        calendarRecyclerView.setAdapter(calendarAdapter);
    }

    private void showEditAttendanceDialog(int day) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_trainer_attendance, null);
        CheckBox cbMorning = dialogView.findViewById(R.id.cbMorning);
        CheckBox cbEvening = dialogView.findViewById(R.id.cbEvening);
        CheckBox cbNight = dialogView.findViewById(R.id.cbNight);
        
        CheckBox cbHalfCoach = dialogView.findViewById(R.id.cbHalfCoach);
        CheckBox cbFullCoach = dialogView.findViewById(R.id.cbFullCoach);
        CheckBox cbHalfUmpire = dialogView.findViewById(R.id.cbHalfUmpire);
        CheckBox cbFullUmpire = dialogView.findViewById(R.id.cbFullUmpire);
        
        RadioGroup rgStatus = dialogView.findViewById(R.id.rgStatus);
        RadioButton rbNone = dialogView.findViewById(R.id.rbNone);
        RadioButton rbHoliday = dialogView.findViewById(R.id.rbHoliday);
        RadioButton rbAbsent = dialogView.findViewById(R.id.rbAbsent);

        String dayStr = String.valueOf(day);

        // Pre-fill Sessions
        if (sessionSnapshot != null && sessionSnapshot.hasChild(dayStr)) {
            DataSnapshot daySessions = sessionSnapshot.child(dayStr);
            cbMorning.setChecked(daySessions.hasChild("Morning"));
            cbEvening.setChecked(daySessions.hasChild("Evening"));
            cbNight.setChecked(daySessions.hasChild("Night"));
        }

        // Pre-fill Extra Duty / Status
        if (attendanceSnapshot != null && attendanceSnapshot.hasChild(dayStr)) {
            DataSnapshot dayDuty = attendanceSnapshot.child(dayStr);
            if (dayDuty.hasChildren()) {
                // Multiple duties possible
                for (DataSnapshot child : dayDuty.getChildren()) {
                    String type = child.getValue(String.class);
                    if ("Half Day Coach".equals(type)) cbHalfCoach.setChecked(true);
                    else if ("Full Day Coach".equals(type)) cbFullCoach.setChecked(true);
                    else if ("Half Day Umpire".equals(type)) cbHalfUmpire.setChecked(true);
                    else if ("Full Day Umpire".equals(type)) cbFullUmpire.setChecked(true);
                }
                rbNone.setChecked(true);
            } else {
                String status = dayDuty.getValue(String.class);
                if ("Holiday".equals(status)) rbHoliday.setChecked(true);
                else if ("Absent".equals(status)) rbAbsent.setChecked(true);
                else rbNone.setChecked(true);
            }
        } else {
            rbNone.setChecked(true);
        }

        new AlertDialog.Builder(this)
                .setTitle("Edit Attendance - " + day + " " + monthAbbreviations[currentMonth])
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    saveAttendanceForDate(day, 
                        cbMorning.isChecked(), cbEvening.isChecked(), cbNight.isChecked(),
                        cbHalfCoach.isChecked(), cbFullCoach.isChecked(), 
                        cbHalfUmpire.isChecked(), cbFullUmpire.isChecked(),
                        rgStatus.getCheckedRadioButtonId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveAttendanceForDate(int day, boolean morning, boolean evening, boolean night, 
                                     boolean halfCoach, boolean fullCoach, 
                                     boolean halfUmpire, boolean fullUmpire,
                                     int statusId) {
        String dayStr = String.valueOf(day);
        String monthMMM = monthAbbreviations[currentMonth];
        String yearStr = String.valueOf(currentYearInt);

        // 1. Save Sessions
        Map<String, Object> sessions = new HashMap<>();
        if (morning) sessions.put("Morning", true);
        if (evening) sessions.put("Evening", true);
        if (night) sessions.put("Night", true);

        sessionRef.child(trainer.getPhone()).child(yearStr).child(monthMMM).child(dayStr).setValue(sessions);

        // 2. Save Extra Duty / Status
        DatabaseReference dayRef = attendanceRef.child(trainer.getPhone()).child(yearStr).child(monthMMM).child(dayStr);
        dayRef.removeValue(); // Clear existing

        if (statusId == R.id.rbHoliday) {
            dayRef.setValue("Holiday");
        } else if (statusId == R.id.rbAbsent) {
            dayRef.setValue("Absent");
        } else {
            // Save multiple extra duties if selected
            if (halfCoach) dayRef.push().setValue("Half Day Coach");
            if (fullCoach) dayRef.push().setValue("Full Day Coach");
            if (halfUmpire) dayRef.push().setValue("Half Day Umpire");
            if (fullUmpire) dayRef.push().setValue("Full Day Umpire");

        }

        Toast.makeText(this, "Attendance updated for " + dayStr + " " + monthMMM, Toast.LENGTH_SHORT).show();
    }
}
