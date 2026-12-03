package com.spark.sportsacademy.Student;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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

public class StudentAttendanceFragment extends Fragment {

    private TextView txtPresent, txtAbsent, txtHoliday, txtTotal;
    private RecyclerView calendarRecyclerView;
    private ImageView btnPreviousMonth, btnNextMonth;
    private TextView monthYearText;

    private DatabaseReference attendanceRef;
    private CalendarAdapter calendarAdapter;
    private ArrayList<String> calendarDays = new ArrayList<>();
    private Map<String, String> attendanceStatus = new HashMap<>();
    private int currentMonth;
    private int currentYear;

    private final String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private String[] months;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_attendance, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        months = getResources().getStringArray(R.array.months);

        initViews(view);
        setupRecyclerView();
        setupFirebase();
        setupMonthNavigation();
    }

    private void initViews(View view) {
        txtPresent = view.findViewById(R.id.txtPresent);
        txtAbsent = view.findViewById(R.id.txtAbsent);
        txtHoliday = view.findViewById(R.id.txtHoliday);
        txtTotal = view.findViewById(R.id.txtTotal);
        calendarRecyclerView = view.findViewById(R.id.calendarRecyclerView);
        btnPreviousMonth = view.findViewById(R.id.btnPreviousMonth);
        btnNextMonth = view.findViewById(R.id.btnNextMonth);
        monthYearText = view.findViewById(R.id.monthYearText);
    }

    private void setupRecyclerView() {
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 7));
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
    }

    private void setupFirebase() {
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        String phone = sp.getString("userId", null);

        if (phone != null) {
            attendanceRef = FirebaseDatabase.getInstance().getReference("StudentAttendance").child(phone);
            fetchAttendance(currentMonth, currentYear);
        } else {
            Toast.makeText(getContext(), "User details not found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchAttendance(int month, int year) {
        if (attendanceRef == null) return;

        String monthMMM = monthAbbreviations[month];
        String yearStr = String.valueOf(year);

        attendanceRef.child(yearStr).child(monthMMM).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attendanceStatus.clear();
                int presentC = 0, absentC = 0, holidayC = 0;

                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);

                Calendar monthCal = Calendar.getInstance();
                monthCal.set(year, month, 1, 0, 0, 0);
                monthCal.set(Calendar.MILLISECOND, 0);
                int daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH);

                for (int d = 1; d <= daysInMonth; d++) {
                    Calendar currentDay = Calendar.getInstance();
                    currentDay.set(year, month, d, 0, 0, 0);
                    currentDay.set(Calendar.MILLISECOND, 0);

                    // Skip summary count for today and future
                    boolean isPast = currentDay.before(today);
                    
                    String dateKey = String.format(Locale.US, "%02d", d);
                    String dayStr = String.valueOf(d);

                    if (snapshot.hasChild(dateKey)) {
                        String status = snapshot.child(dateKey).getValue(String.class);
                        if (status != null) {
                            String mappedStatus = ""; 
                            if (status.equalsIgnoreCase("Present") || status.contains("Coach")) {
                                mappedStatus = "Full";
                                if (isPast) presentC++;
                            } else if (status.equalsIgnoreCase("Absent")) {
                                mappedStatus = "No Status";
                                if (isPast) absentC++;
                            } else if (status.equalsIgnoreCase("Holiday")) {
                                mappedStatus = "Holiday";
                                if (isPast) holidayC++;
                            }
                            
                            if (!mappedStatus.isEmpty()) {
                                attendanceStatus.put(dayStr, mappedStatus);
                            }
                        }
                    }
                    // If no record exists for a past date, we DO NOT count it as absent anymore.
                    // This solves the user's issue where "no status" was counting as "absent".
                }

                txtPresent.setText(String.valueOf(presentC));
                txtAbsent.setText(String.valueOf(absentC));
                txtHoliday.setText(String.valueOf(holidayC));
                txtTotal.setText(String.valueOf(presentC + absentC + holidayC));

                generateCalendarDays(year, month);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (getContext() != null)
                    Toast.makeText(getContext(), "Failed to load attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateCalendarDays(int year, int month) {
        calendarDays.clear();
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1, 0, 0, 0);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        int firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;

        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarDays.add("");
        }
        for (int i = 1; i <= daysInMonth; i++) {
            calendarDays.add(String.valueOf(i));
        }

        List<String> weekOffDays = new ArrayList<>();
        if (getContext() != null) {
            calendarAdapter = new CalendarAdapter(getContext(), calendarDays, attendanceStatus, null, null, false, year, month, weekOffDays);
            calendarRecyclerView.setAdapter(calendarAdapter);
        }
    }
}
