package com.spark.sportsacademy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.TrainerAdapter;
import com.spark.sportsacademy.Model.Trainer;

import java.util.ArrayList;
import java.util.List;

public class TrainerFragment extends Fragment implements TrainerAdapter.OnTrainerActionListener {

    private RecyclerView recyclerView;
    private TrainerAdapter trainerAdapter;
    private final List<Trainer> trainerList = new ArrayList<>();

    private TextView btnCricket, btnFootball;
    private MaterialButton btnAddTrainer;
    private TextView tvTotalTrainers;
    private View layoutEmptyState;

    // ✅ DEFAULT SPORT
    private String selectedSport = "Cricket";

    private DatabaseReference trainersRef;
    private ValueEventListener valueEventListener;
    private ActivityResultLauncher<Intent> addTrainerLauncher;

    private String academyId;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        academyId = getAcademyId();
        if (academyId == null) {
            Toast.makeText(getContext(), "Academy not logged in", Toast.LENGTH_LONG).show();
            return;
        }

        trainersRef = FirebaseDatabase.getInstance().getReference("Trainers");

        addTrainerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == requireActivity().RESULT_OK) {
                        loadTrainers();
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_trainer, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_trainers);
        btnCricket = view.findViewById(R.id.btn_cricket);
        btnFootball = view.findViewById(R.id.btn_football);
        btnAddTrainer = view.findViewById(R.id.btn_add_trainer);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
    //    tvTotalTrainers = view.findViewById(R.id.tv_total_trainers);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        trainerAdapter = new TrainerAdapter(trainerList, this, trainer -> {
            Intent intent = new Intent(getContext(), TrainerDetailsActivity.class);
            intent.putExtra("trainer", trainer);
            startActivity(intent);
        });

        recyclerView.setAdapter(trainerAdapter);

        // 🔘 SPORT FILTERS
        btnCricket.setOnClickListener(v -> {
            selectedSport = "Cricket";
            updateSportUI();
            loadTrainers();
        });

        btnFootball.setOnClickListener(v -> {
            selectedSport = "Football";
            updateSportUI();
            loadTrainers();
        });

        btnAddTrainer.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddTrainerActivity.class);
            addTrainerLauncher.launch(intent);
        });

        updateSportUI();
        loadTrainers();

        return view;
    }

    private void updateSportUI() {
        btnCricket.setBackground(null);
        btnFootball.setBackground(null);

        btnCricket.setTextColor(android.graphics.Color.parseColor("#757575"));
        btnFootball.setTextColor(android.graphics.Color.parseColor("#757575"));

        if ("Cricket".equals(selectedSport)) {
            btnCricket.setBackgroundResource(R.drawable.bg_segment_selected);
            btnCricket.setTextColor(android.graphics.Color.WHITE);
        } else {
            btnFootball.setBackgroundResource(R.drawable.bg_segment_selected);
            btnFootball.setTextColor(android.graphics.Color.WHITE);
        }
    }

    // ✅ SAFE FIREBASE QUERY
    private void loadTrainers() {
        if (valueEventListener != null) {
            trainersRef.removeEventListener(valueEventListener);
        }

        Query query = trainersRef.orderByChild("academyId").equalTo(academyId);

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                trainerList.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    try {
                        Trainer trainer = new Trainer();
                        trainer.setId(ds.getKey());

                        // Safe parsing for Strings
                        trainer.setAcademyId(String.valueOf(ds.child("academyId").getValue()));
                        trainer.setName(ds.child("name").getValue() != null ? String.valueOf(ds.child("name").getValue()) : "");
                        trainer.setSport(ds.child("sport").getValue() != null ? String.valueOf(ds.child("sport").getValue()) : "");
                        trainer.setPhone(ds.child("phone").getValue() != null ? String.valueOf(ds.child("phone").getValue()) : "");
                        trainer.setEmail(ds.child("email").getValue() != null ? String.valueOf(ds.child("email").getValue()) : "");
                        trainer.setSessionType(ds.child("sessionType").getValue() != null ? String.valueOf(ds.child("sessionType").getValue()) : "");
                        
                        if (ds.hasChild("profileUrl")) {
                             trainer.setProfileUrl(String.valueOf(ds.child("profileUrl").getValue()));
                        }

                        // Safe parsing for Doubles
                        trainer.setBaseAmount(safelyGetDouble(ds, "baseAmount"));
                        trainer.setHalfDayAmount(safelyGetDouble(ds, "halfDayAmount"));
                        trainer.setFullDayAmount(safelyGetDouble(ds, "fullDayAmount"));

                        // ✅ SPORT FILTERING IN JAVA
                        if (trainer.getSport() != null &&
                                trainer.getSport().equalsIgnoreCase(selectedSport)) {
                            trainerList.add(trainer);
                        }
                    } catch (Exception e) {
                        Log.e("TrainerFragment", "Error parsing trainer: " + e.getMessage());
                    }
                }

                trainerAdapter.notifyDataSetChanged();
                
                if (layoutEmptyState != null) {
                    if (trainerList.isEmpty()) {
                        layoutEmptyState.setVisibility(View.VISIBLE);
                        // Optional: customize empty text for filters
                        TextView tvEmptyTitle = layoutEmptyState.findViewById(R.id.tv_empty_title);
                        if (tvEmptyTitle != null) tvEmptyTitle.setText("No " + selectedSport + " Trainers");
                    } else {
                        layoutEmptyState.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(),
                        "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        query.addValueEventListener(valueEventListener);
    }

    private String getAcademyId() {
        SharedPreferences sp = requireContext()
                .getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        return sp.getString("academyId", null);
    }

    @Override
    public void onDeleteTrainer(Trainer trainer, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Trainer")
                .setMessage("Are you sure you want to delete this trainer?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    trainersRef.child(trainer.getId()).removeValue()
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(getContext(),
                                            "Trainer deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(getContext(),
                                            e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditTrainer(Trainer trainer) {
        Intent intent = new Intent(getContext(), AddTrainerActivity.class);
        intent.putExtra("trainer", trainer);
        intent.putExtra("isEditMode", true);
        addTrainerLauncher.launch(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (valueEventListener != null) {
            trainersRef.removeEventListener(valueEventListener);
        }
    }

    private double safelyGetDouble(DataSnapshot ds, String key) {
        Object val = ds.child(key).getValue();
        if (val == null) return 0.0;
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(val));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
