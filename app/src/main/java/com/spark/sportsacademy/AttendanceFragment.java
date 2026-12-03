package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.AttendanceAdapter;
import com.spark.sportsacademy.Model.PlayerModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AttendanceFragment extends Fragment {

    private static final String TAG = "AttendanceFragment";

    private RecyclerView recyclerViewPlayers;
    private TextView tvPresentCount, tvAbsentCount, tvTotalCount;
    private TextView btnCricket, btnFootball;
    private TextView btnAll, btnU10, btnU12, btnU14, btnU16, btnU18, btnU19, btnOpen;
    private Spinner spinnerSession;
    private TextView tvDayName, tvFullDate;
    private ImageView btnPrevDate, btnNextDate;
    private LinearLayout btnPickDate;
    private ProgressBar progressBar;

    private List<PlayerModel> playerList = new ArrayList<>();
    private AttendanceAdapter attendanceAdapter;

    private DatabaseReference playersRef, studentAttendanceRef;
    private String academyId;
    private Calendar selectedDate = Calendar.getInstance();
    private String selectedGame = "Cricket";
    private String selectedAgeGroup = "All";
    private String selectedSession = "Morning";

    private SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.getDefault());
    private SimpleDateFormat fullDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.getDefault());
    private SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", Locale.getDefault());
    private SimpleDateFormat dayOfMonthFormat = new SimpleDateFormat("dd", Locale.getDefault());

    public AttendanceFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_attendance, container, false);

        initViews(view);
        setupFirebase();
        setupListeners();
        setupSessionSpinner();
        updateDateDisplay();
        loadPlayers();

        return view;
    }

    private void initViews(View view) {
        recyclerViewPlayers = view.findViewById(R.id.recycler_view_players);
        tvPresentCount = view.findViewById(R.id.tv_present_count);
        tvAbsentCount = view.findViewById(R.id.tv_absent_count);
        tvTotalCount = view.findViewById(R.id.tv_total_count);
        btnCricket = view.findViewById(R.id.btn_cricket);
        btnFootball = view.findViewById(R.id.btn_football);
        
        btnAll = view.findViewById(R.id.btnAll);
        btnU10 = view.findViewById(R.id.btnU10);
        btnU12 = view.findViewById(R.id.btnU12);
        btnU14 = view.findViewById(R.id.btnU14);
        btnU16 = view.findViewById(R.id.btnU16);
        btnU18 = view.findViewById(R.id.btnU18);
        btnU19 = view.findViewById(R.id.btnU19);
        btnOpen = view.findViewById(R.id.btnOpen);


        spinnerSession = view.findViewById(R.id.spinner_session);
        tvDayName = view.findViewById(R.id.tv_day_name);
        tvFullDate = view.findViewById(R.id.tv_full_date);
        btnPrevDate = view.findViewById(R.id.btn_prev_date);
        btnNextDate = view.findViewById(R.id.btn_next_date);
        btnPickDate = view.findViewById(R.id.btn_pick_date);
        progressBar = view.findViewById(R.id.progress_bar);

        recyclerViewPlayers.setLayoutManager(new LinearLayoutManager(getContext()));
        attendanceAdapter = new AttendanceAdapter(playerList);
        recyclerViewPlayers.setAdapter(attendanceAdapter);
    }

    private void setupFirebase() {
        SharedPreferences sp = getActivity().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);
        playersRef = FirebaseDatabase.getInstance().getReference("Players");
        studentAttendanceRef = FirebaseDatabase.getInstance().getReference("StudentAttendance");
    }

    private void setupListeners() {
        btnCricket.setOnClickListener(v -> {
            selectedGame = "Cricket";
            updateGameSelectionUI();
            loadPlayers();
        });

        btnFootball.setOnClickListener(v -> {
            selectedGame = "Football";
            updateGameSelectionUI();
            loadPlayers();
        });

        View.OnClickListener ageFilterListener = v -> {
            TextView clickedBtn = (TextView) v;
            selectedAgeGroup = clickedBtn.getText().toString();
            updateAgeFilterUI();
            loadPlayers();
        };

        btnAll.setOnClickListener(ageFilterListener);
        btnU10.setOnClickListener(ageFilterListener);
        btnU12.setOnClickListener(ageFilterListener);
        btnU14.setOnClickListener(ageFilterListener);
        btnU16.setOnClickListener(ageFilterListener);
        btnU18.setOnClickListener(ageFilterListener);
        btnU19.setOnClickListener(ageFilterListener);
        btnOpen.setOnClickListener(ageFilterListener);

        btnPrevDate.setOnClickListener(v -> {
            selectedDate.add(Calendar.DAY_OF_MONTH, -1);
            updateDateDisplay();
            loadAttendanceForPlayers();
        });

        btnNextDate.setOnClickListener(v -> {
            selectedDate.add(Calendar.DAY_OF_MONTH, 1);
            updateDateDisplay();
            loadAttendanceForPlayers();
        });

        btnPickDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
                    (view, year, month, dayOfMonth) -> {
                        selectedDate.set(Calendar.YEAR, year);
                        selectedDate.set(Calendar.MONTH, month);
                        selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateDateDisplay();
                        loadAttendanceForPlayers();
                    },
                    selectedDate.get(Calendar.YEAR),
                    selectedDate.get(Calendar.MONTH),
                    selectedDate.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });
    }

    private void setupSessionSpinner() {
        List<String> sessions = new ArrayList<>();
        sessions.add("Morning");
        sessions.add("Evening");
        sessions.add("Night");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item_black, sessions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSession.setAdapter(adapter);

        spinnerSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSession = sessions.get(position);
                loadPlayers();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateGameSelectionUI() {
        if (selectedGame.equals("Cricket")) {
            btnCricket.setBackgroundResource(R.drawable.bg_segment_selected);
            btnCricket.setTextColor(getResources().getColor(R.color.white));
            btnFootball.setBackground(null);
            btnFootball.setTextColor(getResources().getColor(R.color.gray));
        } else {
            btnFootball.setBackgroundResource(R.drawable.bg_segment_selected);
            btnFootball.setTextColor(getResources().getColor(R.color.white));
            btnCricket.setBackground(null);
            btnCricket.setTextColor(getResources().getColor(R.color.gray));
        }
    }

    private void updateAgeFilterUI() {
        TextView[] buttons = {btnAll, btnU10, btnU12, btnU14, btnU16, btnU18, btnU19, btnOpen};
        for (TextView btn : buttons) {
            if (btn.getText().toString().equals(selectedAgeGroup)) {
                btn.setBackgroundResource(R.drawable.bg_chip_selected);
                btn.setTextColor(getResources().getColor(R.color.white));
            } else {
                btn.setBackgroundResource(R.drawable.bg_chip_unselected);
                btn.setTextColor(getResources().getColor(R.color.gray));
            }
        }
    }

    private void updateDateDisplay() {
        tvDayName.setText(dayFormat.format(selectedDate.getTime()));
        tvFullDate.setText(fullDateFormat.format(selectedDate.getTime()));
    }

    private void loadPlayers() {
        if (academyId == null) return;

        progressBar.setVisibility(View.VISIBLE);
        playersRef.orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        playerList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            PlayerModel player = data.getValue(PlayerModel.class);
                            if (player != null) {
                                if (!player.getSport().equalsIgnoreCase(selectedGame)) continue;
                                if (!selectedAgeGroup.equals("All") && !player.getAgeGroup().equals(selectedAgeGroup)) continue;
                                String playerSession = player.getSession() != null ? player.getSession().toLowerCase() : "";
                                if (!playerSession.contains(selectedSession.toLowerCase())) continue;

                                playerList.add(player);
                            }
                        }
                        loadAttendanceForPlayers();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        Log.e(TAG, "Error loading players", error.toException());
                    }
                });
    }

    private void loadAttendanceForPlayers() {
        if (playerList.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            updateStats();
            attendanceAdapter.notifyDataSetChanged();
            return;
        }

        String year = yearFormat.format(selectedDate.getTime());
        String month = monthFormat.format(selectedDate.getTime());
        String day = dayOfMonthFormat.format(selectedDate.getTime());

        final int[] loadedCount = {0};
        for (PlayerModel player : playerList) {
            if (player.getPhone() == null || player.getPhone().isEmpty()) {
                player.setAttendance(null);
                loadedCount[0]++;
                checkAllLoaded(loadedCount[0]);
                continue;
            }

            studentAttendanceRef.child(player.getPhone()).child(year).child(month).child(day)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                String status = snapshot.getValue(String.class);
                                player.setAttendance(status);
                            } else {
                                player.setAttendance(null);
                            }
                            loadedCount[0]++;
                            checkAllLoaded(loadedCount[0]);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            loadedCount[0]++;
                            checkAllLoaded(loadedCount[0]);
                        }
                    });
        }
    }

    private void checkAllLoaded(int count) {
        if (count == playerList.size()) {
            progressBar.setVisibility(View.GONE);
            attendanceAdapter.notifyDataSetChanged();
            updateStats();
        }
    }

    private void updateStats() {
        int present = 0;
        int absent = 0;
        for (PlayerModel player : playerList) {
            if ("Present".equals(player.getAttendance())) {
                present++;
            } else if ("Absent".equals(player.getAttendance())) {
                absent++;
            }
        }
        tvPresentCount.setText(String.valueOf(present));
        tvAbsentCount.setText(String.valueOf(absent));
        tvTotalCount.setText(String.valueOf(present + absent));
    }
}
