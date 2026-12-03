package com.spark.sportsacademy.Student;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.R;

public class StudentProgressFragment extends Fragment {

    private TextView tvStudentName, tvStudentSport, tvOverallStats, tvLastUpdated;
    private TextView tvBattingVal, tvBowlingVal, tvFieldingVal, tvFitnessVal, tvDisciplineVal;
    private ProgressBar pbOverall, pbBatting, pbBowling, pbFielding, pbFitness, pbDiscipline;
    private LinearLayout llDataContent;

    private DatabaseReference playerRef;
    private String phone;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupFirebase();
    }

    private void initViews(View view) {
        tvStudentName = view.findViewById(R.id.tvStudentName);
        tvStudentSport = view.findViewById(R.id.tvStudentSport);
        tvOverallStats = view.findViewById(R.id.tvOverallStats);
        tvLastUpdated = view.findViewById(R.id.tvLastUpdated);

        tvBattingVal = view.findViewById(R.id.tvBattingVal);
        tvBowlingVal = view.findViewById(R.id.tvBowlingVal);
        tvFieldingVal = view.findViewById(R.id.tvFieldingVal);
        tvFitnessVal = view.findViewById(R.id.tvFitnessVal);
        tvDisciplineVal = view.findViewById(R.id.tvDisciplineVal);

        pbOverall = view.findViewById(R.id.pbOverall);
        pbBatting = view.findViewById(R.id.pbBatting);
        pbBowling = view.findViewById(R.id.pbBowling);
        pbFielding = view.findViewById(R.id.pbFielding);
        pbFitness = view.findViewById(R.id.pbFitness);
        pbDiscipline = view.findViewById(R.id.pbDiscipline);

        llDataContent = view.findViewById(R.id.llDataContent);
    }

    private void setupFirebase() {
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        phone = sp.getString("userId", null);

        Log.d("phonenum", "setupFirebase: " +phone);
        if (phone != null) {
            // Use Query because the node key might actully be a PushID, not the phone number directly
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Players");
            ref.orderByChild("phone").equalTo(phone).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!isAdded()) return;

                    if (snapshot.exists()) {
                        // The query returns a list of matches (usually just 1). Loop to get the actual node.
                        for (DataSnapshot playerSnap : snapshot.getChildren()) {
                             updatePlayerUI(playerSnap);
                             return; // Stop after first match
                        }
                    } else {
                         // No match found
                         if (llDataContent != null) llDataContent.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                     if (isAdded()) Toast.makeText(getContext(), "Error loading data", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(getContext(), "User data not found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchPlayerData() {
        // Moved logic into setupFirebase for cleaner Query handling
    }

    private void updatePlayerUI(DataSnapshot snapshot) {
        String name = snapshot.child("name").getValue(String.class);
        String sport = snapshot.child("sport").getValue(String.class);
        
        tvStudentName.setText(name != null ? name : "Student");
        tvStudentSport.setText(sport != null ? sport : "-");

        DataSnapshot perfSnap = snapshot.child("performance");
        if (perfSnap.exists()) {
            if (llDataContent != null) llDataContent.setVisibility(View.VISIBLE);
           // if (llEmptyState != null) llEmptyState.setVisibility(View.GONE);

            // Fetch values as Objects first to handle potential Integer/Long types in DB even if quotes missing
            int batting = parsePercentage(perfSnap.child("batting").getValue());
            int bowling = parsePercentage(perfSnap.child("bowling").getValue());
            int fielding = parsePercentage(perfSnap.child("fielding").getValue());
            int fitness = parsePercentage(perfSnap.child("fitness").getValue());
            int discipline = parsePercentage(perfSnap.child("discipline").getValue());

            updateStatUI(tvBattingVal, pbBatting, batting);
            updateStatUI(tvBowlingVal, pbBowling, bowling);
            updateStatUI(tvFieldingVal, pbFielding, fielding);
            updateStatUI(tvFitnessVal, pbFitness, fitness);
            updateStatUI(tvDisciplineVal, pbDiscipline, discipline);

            int overall = (batting + bowling + fielding + fitness + discipline) / 5;
            
            ObjectAnimator.ofInt(pbOverall, "progress", 0, overall)
                .setDuration(1200)
                .start();

            tvOverallStats.setText( overall + "%");
            
            if (overall >= 75) pbOverall.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            else if (overall >= 50) pbOverall.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
            else pbOverall.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#F44336")));
            
            tvLastUpdated.setText("Performance data synchronized");

        } else {
            // Handle no performance data by just showing 0s
            if (llDataContent != null) llDataContent.setVisibility(View.VISIBLE);
            tvLastUpdated.setText("Performance metrics not yet added");
        }
    }

    private void startPulseAnimation() {
        // Pulse animation removed
    }

    private int parsePercentage(Object valObj) {
        if (valObj == null) return 0;
        String val = String.valueOf(valObj); // Convert whatever it is to String
        try {
            return Integer.parseInt(val.replace("%", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void updateStatUI(TextView tv, ProgressBar pb, int val) {
        tv.setText(val + "%");
        
        ObjectAnimator.ofInt(pb, "progress", 0, val)
            .setDuration(1000)
            .start();
        
        // Color coding
        if (val >= 80) {
            tv.setTextColor(Color.parseColor("#4CAF50")); // Green
            pb.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
        } else if (val >= 60) {
            tv.setTextColor(Color.parseColor("#FF9800")); // Orange
            pb.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
        } else {
            tv.setTextColor(Color.parseColor("#F44336")); // Red
            pb.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#F44336")));
        }
    }
}
