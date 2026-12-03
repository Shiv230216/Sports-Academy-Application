package com.spark.sportsacademy.Coach;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class CoachAttendanceFragment extends Fragment {

    private static final String TAG = "CoachAttendanceFragment";

    TextView btnStudentAttendance, btnMyAttendance;
    PieChart pieChart;
    Spinner spSession;

    Calendar myCalendar = Calendar.getInstance();
    String currentDay = "", currentMonth = "", currentYear = "";

    // Firebase references
    private DatabaseReference playersRef, studentAttendanceRef;
    private String academyId;
    private String selectedSession = "All"; // Default to show all sessions

    // Attendance data
    private HashMap<String, String> studentAttendanceMap = new HashMap<>();
    private boolean isLoadingData = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_coach_attendance, container, false);

        btnStudentAttendance = view.findViewById(R.id.btnStudentAttendance);
        btnMyAttendance = view.findViewById(R.id.btnMyAttendance);
        pieChart = view.findViewById(R.id.pieChart);
        spSession = view.findViewById(R.id.spSession);

        SharedPreferences sp = getActivity().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(getActivity(), "Academy ID Missing! Please Login Again.", Toast.LENGTH_SHORT).show();
        } else {
            // Initialize Firebase references
            playersRef = FirebaseDatabase.getInstance().getReference("Players");
            studentAttendanceRef = FirebaseDatabase.getInstance().getReference("StudentAttendance");

            // Setup session spinner
            setupSessionSpinner();

            // Setup PieChart
            setupPieChart();
        }

        btnStudentAttendance.setOnClickListener(v -> showDateDialog());

        btnMyAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MycoachAttendanceActivity.class);
            startActivity(intent);
        });

        // Back Button Logic
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getActivity() instanceof CoachDashboardActivity) {
                ((CoachDashboardActivity) getActivity()).bottomNavigationView.setSelectedItemId(R.id.nav_home);
            }
        });

        return view;
    }

    private void setupSessionSpinner() {
        ArrayList<String> sessions = new ArrayList<>();
        sessions.add("All");
        sessions.add("Morning");
        sessions.add("Evening");
        sessions.add("Night");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                R.layout.spinner_item, sessions);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spSession.setAdapter(adapter);

        spSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSession = sessions.get(position);
                Log.d(TAG, "Session selected: " + selectedSession);
                // Reload attendance data with new session filter
                if (!isLoadingData) {
                    loadTodayAttendance();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (academyId != null && !isLoadingData) {
            loadTodayAttendance();
        }
    }

    private void loadTodayAttendance() {
        if (isLoadingData) {
            Log.d(TAG, "Already loading data, skipping...");
            return;
        }

        isLoadingData = true;
        studentAttendanceMap.clear();

        Log.d(TAG, "Starting to load attendance data...");

        // Get today's date
        Calendar calendar = Calendar.getInstance();
        String year = String.valueOf(calendar.get(Calendar.YEAR));
        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String monthMMM = monthAbbreviations[calendar.get(Calendar.MONTH)];
        String day = String.format(Locale.getDefault(), "%02d", calendar.get(Calendar.DAY_OF_MONTH));

        Log.d(TAG, "Date: " + year + "/" + monthMMM + "/" + day + " | Session: " + selectedSession);

        // Load all players first
        playersRef.orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Log.d(TAG, "No students found");
                            isLoadingData = false;
                            updatePieChartFromMap();
                            return;
                        }

                        // Collect students matching session filter
                        ArrayList<StudentInfo> students = new ArrayList<>();
                        
                        for (DataSnapshot playerSnapshot : snapshot.getChildren()) {
                            String phone = playerSnapshot.child("phone").getValue(String.class);
                            String playerSession = playerSnapshot.child("session").getValue(String.class);
                            Boolean isActive = playerSnapshot.child("active").getValue(Boolean.class);
                            
                            // Filter by session and active status
                            boolean matchesSession = selectedSession.equals("All") || 
                                    (playerSession != null && playerSession.equals(selectedSession));
                            
                            if (matchesSession && (isActive == null || isActive) && phone != null && !phone.isEmpty()) {
                                students.add(new StudentInfo(phone, playerSession));
                            }
                        }

                        Log.d(TAG, "Found " + students.size() + " students for session: " + selectedSession);

                        if (students.isEmpty()) {
                            isLoadingData = false;
                            updatePieChartFromMap();
                            return;
                        }

                        // Save students to SharedPreferences
                        saveStudentsToPrefs(students);

                        // Load attendance for each student
                        final int[] loadedCount = {0};
                        final int totalStudents = students.size();

                        for (StudentInfo student : students) {
                            studentAttendanceRef.child(student.phone)
                                    .child(year)
                                    .child(monthMMM)
                                    .child(day)
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot attendanceSnapshot) {
                                            String status = attendanceSnapshot.getValue(String.class);
                                            
                                            // Store attendance status (default to Absent if not marked)
                                            if (status != null && !status.isEmpty()) {
                                                studentAttendanceMap.put(student.phone, status);
                                            } else {
                                                studentAttendanceMap.put(student.phone, "Absent");
                                            }

                                            loadedCount[0]++;
                                            
                                            // When all loaded, update UI
                                            if (loadedCount[0] == totalStudents) {
                                                Log.d(TAG, "All attendance loaded. Total records: " + studentAttendanceMap.size());
                                                isLoadingData = false;
                                                updatePieChartFromMap();
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {
                                            Log.e(TAG, "Error loading attendance: " + error.getMessage());
                                            studentAttendanceMap.put(student.phone, "Absent");
                                            loadedCount[0]++;
                                            
                                            if (loadedCount[0] == totalStudents) {
                                                isLoadingData = false;
                                                updatePieChartFromMap();
                                            }
                                        }
                                    });
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error loading players: " + error.getMessage());
                        isLoadingData = false;
                        Toast.makeText(getActivity(), "Failed to load students", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updatePieChartFromMap() {
        // Count attendance from the map
        int presentCount = 0;
        int absentCount = 0;
        int holidayCount = 0;

        for (String status : studentAttendanceMap.values()) {
            if ("Present".equals(status)) {
                presentCount++;
            } else if ("Absent".equals(status)) {
                absentCount++;
            } else if ("Holiday".equals(status)) {
                holidayCount++;
            }
        }

        Log.d(TAG, "FINAL COUNT - Present=" + presentCount + ", Absent=" + absentCount + 
                ", Holiday=" + holidayCount + " (Total students: " + studentAttendanceMap.size() + ")");

        // Update pie chart
        ArrayList<PieEntry> entries = new ArrayList<>();

        if (presentCount > 0) {
            entries.add(new PieEntry(presentCount, "Present"));
        }
        if (absentCount > 0) {
            entries.add(new PieEntry(absentCount, "Absent"));
        }
        if (holidayCount > 0) {
            entries.add(new PieEntry(holidayCount, "Holiday"));
        }

        if (entries.isEmpty()) {
            entries.add(new PieEntry(1, "No Data"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        // Colors
        ArrayList<Integer> colors = new ArrayList<>();
        if (presentCount > 0) colors.add(Color.parseColor("#4CAF50"));
        if (absentCount > 0) colors.add(Color.parseColor("#F44336"));
        if (holidayCount > 0) colors.add(Color.parseColor("#FF9800"));
        if (entries.size() == 1 && entries.get(0).getLabel().equals("No Data")) {
            colors.clear();
            colors.add(Color.parseColor("#BDBDBD"));
        }

        dataSet.setColors(colors);
        dataSet.setValueTextSize(18f);
        dataSet.setValueTextColor(Color.WHITE);

        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.invalidate();
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(false);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);

        pieChart.setDragDecelerationFrictionCoef(0.95f);

        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);

        pieChart.setHoleRadius(45f);
        pieChart.setTransparentCircleRadius(50f);

        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Today's\nAttendance");
        pieChart.setCenterTextSize(16f);
        pieChart.setCenterTextColor(Color.parseColor("#1A1A1A"));

        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);

        pieChart.setDrawEntryLabels(false);

        Legend legend = pieChart.getLegend();
        legend.setEnabled(true);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(12f);
        legend.setTextColor(Color.BLACK);

        pieChart.animateY(1200);
    }

    private void showDateDialog() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getActivity(),
                (view, year, month, dayOfMonth) -> {
                    currentDay = String.format(Locale.getDefault(), "%02d", dayOfMonth);
                    currentMonth = String.format(Locale.getDefault(), "%02d", month + 1);
                    currentYear = String.valueOf(year);

                    String selectedDate = currentDay + "/" + currentMonth + "/" + currentYear;

                    Intent intent = new Intent(getActivity(), MarkAttendanceActivity.class);
                    intent.putExtra("Date", selectedDate);
                    intent.putExtra("selectedSession", selectedSession);
                    startActivity(intent);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }

    private void saveStudentsToPrefs(ArrayList<StudentInfo> students) {
        SharedPreferences sp = getActivity().getSharedPreferences("CoachData", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        
        // Simple serialization using JSONArray
        try {
            org.json.JSONArray jsonArray = new org.json.JSONArray();
            for (StudentInfo s : students) {
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("phone", s.phone);
                obj.put("session", s.session);
                jsonArray.put(obj);
            }
            editor.putString("cached_students", jsonArray.toString());
            editor.apply();
            Log.d(TAG, "Saved " + students.size() + " students to SharedPreferences");
        } catch (Exception e) {
            Log.e(TAG, "Error saving students to prefs: " + e.getMessage());
        }
    }

    // Helper class to store student info
    private static class StudentInfo {
        String phone;
        String session;

        StudentInfo(String phone, String session) {
            this.phone = phone;
            this.session = session;
        }
    }
}
