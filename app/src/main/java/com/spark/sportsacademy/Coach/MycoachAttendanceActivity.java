package com.spark.sportsacademy.Coach;

import android.content.Context;
import android.content.Intent;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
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
import java.util.Map;

public class MycoachAttendanceActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Spinner spinnerSession;
    private TextView txtPresent, txtAbsent, txtHoliday, txtTotal;
    private RecyclerView calendarRecyclerView;
    private View btnExtraMatches, btnSessionAttendance;
    private ImageView btnPreviousMonth, btnNextMonth;
    private TextView monthYearText;

    private DatabaseReference attendanceRef, sessionRef;
    private String academyId, coachId, coachPhone;
    private CalendarAdapter calendarAdapter;
    private ArrayList<String> calendarDays = new ArrayList<>();
    private Map<String, String> attendanceStatus = new HashMap<>();
    private Map<String, Integer> matchCounts = new HashMap<>();
    private Map<String, Integer> sessionCounts = new HashMap<>();
    
    private DataSnapshot attendanceSnapshot;
    private DataSnapshot sessionSnapshot;

    private int currentMonth;
    private int currentYear;

    private String[] months;

    private final String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mycoach_attendance);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        months = getResources().getStringArray(R.array.months);
        initViews();
        setupRecyclerView();
        setupFirebase();
        setupMonthNavigation();
        setupSpinner();

        btnBack.setOnClickListener(v -> finish());

        btnExtraMatches.setOnClickListener(v -> {
            Intent intent = new Intent(MycoachAttendanceActivity.this, Coach_Extramatch_Activity.class);
            startActivity(intent);
        });

        btnSessionAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(MycoachAttendanceActivity.this, SessionAttendanceActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        spinnerSession = findViewById(R.id.spinnerSession);
        txtPresent = findViewById(R.id.txtPresent);
        txtAbsent = findViewById(R.id.txtAbsent);
        txtHoliday = findViewById(R.id.txtHoliday);
        txtTotal = findViewById(R.id.txtTotal);
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView);
        btnExtraMatches = findViewById(R.id.btnExtraMatches);
        btnSessionAttendance = findViewById(R.id.btnSessionAttendance); // New Button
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
            fetchData(currentMonth, currentYear);
        });

        btnNextMonth.setOnClickListener(v -> {
            if (currentMonth == 11) {
                currentMonth = 0;
                currentYear++;
            } else {
                currentMonth++;
            }
            updateMonthYearText();
            fetchData(currentMonth, currentYear);
        });
    }

    private void updateMonthYearText() {
        String text = months[currentMonth] + " " + currentYear;
        monthYearText.setText(text);
        spinnerSession.setSelection(currentMonth);
    }

    private void setupFirebase() {
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);
        coachPhone = sp.getString("phone", null);
        coachId = FirebaseAuth.getInstance().getUid();

        if (coachPhone != null) {
            attendanceRef = FirebaseDatabase.getInstance().getReference("attendance").child(coachPhone);
            sessionRef = FirebaseDatabase.getInstance().getReference("SessionAttendance").child(coachPhone);
            fetchData(currentMonth, currentYear);
        } else {
            Toast.makeText(this, "Phone number not found! Please Login Again.", Toast.LENGTH_LONG).show();
        }
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.months, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerSession.setAdapter(adapter);

        spinnerSession.setSelection(currentMonth);

        spinnerSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentMonth) {
                    currentMonth = position;
                    updateMonthYearText();
                    fetchData(currentMonth, currentYear);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchData(int month, int year) {
        if (attendanceRef == null) return;
        
        // Reset snapshots
        attendanceSnapshot = null;
        sessionSnapshot = null;

        String monthMMM = monthAbbreviations[month];
        String yearStr = String.valueOf(year);

        // Fetch Attendance (Extra matches & regular)
        attendanceRef.child(yearStr).child(monthMMM).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attendanceSnapshot = snapshot;
                processAndDisplayData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        // Fetch Session Attendance
        sessionRef.child(yearStr).child(monthMMM).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sessionSnapshot = snapshot;
                processAndDisplayData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void processAndDisplayData() {
        attendanceStatus.clear();
        matchCounts.clear();
        sessionCounts.clear();
        int present = 0, absent = 0, holiday = 0;

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar monthCal = Calendar.getInstance();
        monthCal.set(Calendar.YEAR, currentYear);
        monthCal.set(Calendar.MONTH, currentMonth);
        monthCal.set(Calendar.DAY_OF_MONTH, 1);
        int daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Track days we have definitively processed as Present/Holiday to avoid double counting Absent
        Map<String, Boolean> processedDays = new HashMap<>();

        // 1. Process Session Attendance (Primary source for Green/Present)
        if (sessionSnapshot != null) {
            for (DataSnapshot daySnap : sessionSnapshot.getChildren()) {
                String dayKey = daySnap.getKey();
                
                try {
                     int dayInt = Integer.parseInt(dayKey);
                     String dayStr = String.valueOf(dayInt);
                     
                     long sessionCount = 0;
                     if (daySnap.hasChildren()) {
                         // New format: multiple sessions
                         sessionCount = daySnap.getChildrenCount();
                     } else {
                         // Old format: single session string
                         String session = daySnap.getValue(String.class);
                         if (session != null && !session.isEmpty()) {
                             sessionCount = 1;
                         }
                     }

                     if (sessionCount > 0) {
                         attendanceStatus.put(dayStr, "Full"); // Green
                         
                         // Add to sessionCounts for the blue badge
                         int currentCount = sessionCounts.getOrDefault(dayStr, 0);
                         sessionCounts.put(dayStr, currentCount + (int)sessionCount);

                         if (!processedDays.containsKey(dayStr)) {
                             present++;
                             processedDays.put(dayStr, true);
                         }
                     }
                } catch (NumberFormatException e) { }
            }
        }

        // 2. Process Attendance Node (Extra Matches & Manual Overrides)
        if (attendanceSnapshot != null) {
            for (DataSnapshot daySnap : attendanceSnapshot.getChildren()) {
                 if (daySnap.getKey().equals("manual_counts")) continue;

                 String dayKey = daySnap.getKey();
                 
                 try {
                     int dayInt = Integer.parseInt(dayKey);
                     String dayStr = String.valueOf(dayInt);
                     
                     // Check if it's a list (Multiple Matches) or Single Value (Legacy)
                     if (daySnap.hasChildren()) {
                         // New Format: day -> {pushId: "Half Day Coach", pushId2: "Full Day Umpire"}
                         for (DataSnapshot matchSnap : daySnap.getChildren()) {
                             String status = matchSnap.getValue(String.class);
                             if (status != null) {
                                 String lowerStatus = status.toLowerCase();
                                 
                                 // Badge Logic (Coach/Umpire)
                                 if (lowerStatus.contains("coach") || lowerStatus.contains("umpire")) {
                                     int currentCount = matchCounts.getOrDefault(dayStr, 0);
                                     matchCounts.put(dayStr, currentCount + 1);
                                     
                                     // Mark Present
                                     if (!processedDays.containsKey(dayStr)) {
                                         attendanceStatus.put(dayStr, "Full");
                                         present++;
                                         processedDays.put(dayStr, true);
                                     }
                                 } else if (lowerStatus.equals("present")) {
                                     if (!processedDays.containsKey(dayStr)) {
                                         attendanceStatus.put(dayStr, "Full");
                                         present++;
                                         processedDays.put(dayStr, true);
                                     }
                                 } else if (lowerStatus.equals("holiday")) {
                                     if (!processedDays.containsKey(dayStr)) {
                                         attendanceStatus.put(dayStr, "Holiday");
                                         holiday++;
                                         processedDays.put(dayStr, true);
                                     }
                                 } else if (lowerStatus.equals("absent")) {
                                     if (!processedDays.containsKey(dayStr)) {
                                         attendanceStatus.put(dayStr, "No Status");
                                         absent++;
                                         processedDays.put(dayStr, true);
                                     }
                                 }
                             }
                         }
                     } else {
                         // Legacy Format: day -> "Half Day Coach"
                         String status = daySnap.getValue(String.class);
                         if (status != null) {
                            String lowerStatus = status.toLowerCase();
                            
                            if (lowerStatus.contains("coach") || lowerStatus.contains("umpire")) {
                                int currentCount = matchCounts.getOrDefault(dayStr, 0);
                                matchCounts.put(dayStr, currentCount + 1);
                                
                                if (!processedDays.containsKey(dayStr)) {
                                    attendanceStatus.put(dayStr, "Full");
                                    present++;
                                    processedDays.put(dayStr, true);
                                }
                            } else if (lowerStatus.equals("present")) {
                                if (!processedDays.containsKey(dayStr)) {
                                    attendanceStatus.put(dayStr, "Full");
                                    present++;
                                    processedDays.put(dayStr, true);
                                }
                            } else if (lowerStatus.equals("holiday")) {
                                if (!processedDays.containsKey(dayStr)) {
                                    attendanceStatus.put(dayStr, "Holiday");
                                    holiday++;
                                    processedDays.put(dayStr, true);
                                }
                            } else if (lowerStatus.equals("absent")) {
                                if (!processedDays.containsKey(dayStr)) {
                                    attendanceStatus.put(dayStr, "No Status");
                                    absent++;
                                    processedDays.put(dayStr, true);
                                }
                            }
                         }
                     }
                 } catch (NumberFormatException e) { }
            }
        }

        // 3. Fill in missing past days as Absent (Red)
        for (int day = 1; day <= daysInMonth; day++) {
            Calendar currentDay = Calendar.getInstance();
            currentDay.set(currentYear, currentMonth, day);
            currentDay.set(Calendar.HOUR_OF_DAY, 0);
            currentDay.set(Calendar.MINUTE, 0);
            currentDay.set(Calendar.SECOND, 0);
            currentDay.set(Calendar.MILLISECOND, 0);

            if (currentDay.after(today)) continue;

            String dayStr = String.valueOf(day);
            
            // If we haven't processed this day yet (no Session, no Attendance record)
            if (!processedDays.containsKey(dayStr)) {
                
                // If it's today or past, mark as Absent
                // (Unless it's Sunday? Adapter handles Sunday visual, but status map drives logic)
                // Adapter usually grays out Sunday weekoff.
                // Let's just mark "No Status" (Red) for now, Adapter will override visual if Sunday.
                // But we need to count it.
                
                // Check if Sunday - optional, usually Sundays are week offs not absent.
                // But for now keeping logic simple: No record = Absent.
                
                if (currentDay.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                    attendanceStatus.put(dayStr, "No Status");
                    absent++;
                }
            }
        }

        txtPresent.setText(String.valueOf(present));
        txtAbsent.setText(String.valueOf(absent));
        txtHoliday.setText(String.valueOf(holiday));
        txtTotal.setText(String.valueOf(present + absent + holiday));

        generateCalendarDays(currentYear, currentMonth);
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

        List<String> weekOffDays = new ArrayList<>(); 
        
        calendarAdapter = new CalendarAdapter(MycoachAttendanceActivity.this, calendarDays, attendanceStatus, matchCounts, sessionCounts, false, year, month, weekOffDays);
        calendarRecyclerView.setAdapter(calendarAdapter);
    }
}
