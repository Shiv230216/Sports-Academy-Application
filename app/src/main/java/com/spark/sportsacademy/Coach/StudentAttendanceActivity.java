package com.spark.sportsacademy.Coach;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.CalendarAdapter;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudentAttendanceActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Spinner spinnerSession;
    private TextView txtPresent, txtAbsent, txtHoliday, txtTotal, txtPercentage;
    private RecyclerView calendarRecyclerView;
    private ImageView btnPreviousMonth, btnNextMonth;
    private TextView monthYearText;

    private DatabaseReference attendanceRef;
    private String studentPhone;
    private CalendarAdapter calendarAdapter;
    private ArrayList<String> calendarDays = new ArrayList<>();
    private Map<String, String> attendanceStatus = new HashMap<>();
    private int currentMonth;
    private int currentYear;

    private final String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    private final String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);

        initViews();
        setupRecyclerView();
        setupFirebase();
        setupMonthNavigation();
        setupSpinner();

        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        spinnerSession = findViewById(R.id.spinnerSession);
        txtPresent = findViewById(R.id.txtPresent);
        txtAbsent = findViewById(R.id.txtAbsent);
        txtHoliday = findViewById(R.id.txtHoliday);
        txtTotal = findViewById(R.id.txtTotal);
        txtPercentage = findViewById(R.id.txtPercentage);
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView);
        btnPreviousMonth = findViewById(R.id.btnPreviousMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        monthYearText = findViewById(R.id.monthYearText);
    }

    private void setupRecyclerView() {
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        // Initial date
        Calendar calendar = Calendar.getInstance();
        currentMonth = calendar.get(Calendar.MONTH);
        currentYear = calendar.get(Calendar.YEAR);
        updateMonthYearText();
    }

    private void setupMonthNavigation() {
        btnPreviousMonth.setOnClickListener(v -> {
            if (currentMonth == 0) {
                currentMonth = 11;
                currentYear--;
            } else {
                currentMonth--;
            }
            updateMonthYearText();
            fetchAttendance(currentMonth, currentYear);
        });

        btnNextMonth.setOnClickListener(v -> {
            if (currentMonth == 11) {
                currentMonth = 0;
                currentYear++;
            } else {
                currentMonth++;
            }
            updateMonthYearText();
            fetchAttendance(currentMonth, currentYear);
        });
    }

    private void updateMonthYearText() {
        String text = months[currentMonth] + " " + currentYear;
        monthYearText.setText(text);
        spinnerSession.setSelection(currentMonth);
    }

    private void setupFirebase() {
        // Get student phone from Intent
        studentPhone = getIntent().getStringExtra("studentPhone");
        
        if (studentPhone == null || studentPhone.isEmpty()) {
            Toast.makeText(this, "Student phone number not found!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        attendanceRef = FirebaseDatabase.getInstance().getReference("StudentAttendance").child(studentPhone);
        fetchAttendance(currentMonth, currentYear);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSession.setAdapter(adapter);

        spinnerSession.setSelection(currentMonth);

        spinnerSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentMonth) {
                    currentMonth = position;
                    updateMonthYearText();
                    fetchAttendance(currentMonth, currentYear);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchAttendance(int month, int year) {
        if (attendanceRef == null)
            return;

        String monthMMM = monthAbbreviations[month];
        String yearStr = String.valueOf(year);

        attendanceRef.child(yearStr).child(monthMMM).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attendanceStatus.clear();
                int present = 0, absent = 0, holiday = 0;

                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);

                Calendar monthCal = Calendar.getInstance();
                monthCal.set(Calendar.YEAR, year);
                monthCal.set(Calendar.MONTH, month);
                monthCal.set(Calendar.DAY_OF_MONTH, 1);
                int daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH);

                for (int day = 1; day <= daysInMonth; day++) {
                    Calendar currentDay = Calendar.getInstance();
                    currentDay.set(year, month, day);
                    currentDay.set(Calendar.HOUR_OF_DAY, 0);
                    currentDay.set(Calendar.MINUTE, 0);
                    currentDay.set(Calendar.SECOND, 0);
                    currentDay.set(Calendar.MILLISECOND, 0);

                    // Skip future dates for stats
                    if (currentDay.after(today)) {
                        continue;
                    }

                    String dateKey = String.format(Locale.US, "%02d", day);
                    String dayStr = String.valueOf(day);

                    if (snapshot.hasChild(dateKey)) {
                        String status = snapshot.child(dateKey).getValue(String.class);

                        if (status != null) {
                            if (status.equalsIgnoreCase("Present")) {
                                attendanceStatus.put(dayStr, "Full");
                                present++;
                            } else if (status.equalsIgnoreCase("Absent")) {
                                attendanceStatus.put(dayStr, "No Status");
                                absent++;
                            } else if (status.equalsIgnoreCase("Holiday")) {
                                attendanceStatus.put(dayStr, "Holiday");
                                holiday++;
                            }
                        }
                    } else {
                        // Past date with no record = absent
                        if (currentDay.before(today)) {
                            attendanceStatus.put(dayStr, "No Status");
                            absent++;
                        }
                    }
                }

                txtPresent.setText(String.valueOf(present));
                txtAbsent.setText(String.valueOf(absent));
                txtHoliday.setText(String.valueOf(holiday));
                txtTotal.setText(String.valueOf(present + absent + holiday));
                
                // Calculate and display percentage
                int total = present + absent + holiday;
                if (total > 0) {
                    float percentage = (present * 100.0f) / total;
                    txtPercentage.setText(String.format(Locale.US, "%.1f%%", percentage));
                } else {
                    txtPercentage.setText("0%");
                }

                generateCalendarDays(year, month);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentAttendanceActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateCalendarDays(int year, int month) {
        calendarDays.clear();
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        int firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;

        // Add empty strings for days before the first day of the month
        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarDays.add("");
        }

        // Add days of the month
        for (int i = 1; i <= daysInMonth; i++) {
            calendarDays.add(String.valueOf(i));
        }

        List<String> weekOffDays = new ArrayList<>();
        
        calendarAdapter = new CalendarAdapter(StudentAttendanceActivity.this, calendarDays, attendanceStatus, null, null, false, year, month, weekOffDays);
        calendarRecyclerView.setAdapter(calendarAdapter);
    }
}
