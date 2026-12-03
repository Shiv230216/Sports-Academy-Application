package com.spark.sportsacademy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.PlayerAdapter;
import com.spark.sportsacademy.Coach.AddStudentActivity;
import com.spark.sportsacademy.Model.PlayerModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlayerFragment extends Fragment {

    private RecyclerView rvPlayers;
    private PlayerAdapter adapter;
    private final List<PlayerModel> all = new ArrayList<>();
    private final List<PlayerModel> filtered = new ArrayList<>();

    private EditText etSearch;
    private TextView tvTotal;
    private TextView btnCricket, btnFootball;
    private TextView btnAll, btnU10, btnU12, btnU14, btnU16,btnU19, btnOpen;

    private String selectedSport = "Cricket"; // Default match behavior
    private String selectedAge = null;
    private String paymentFilter = "All"; // Filter: All, Paid, Unpaid

    private DatabaseReference playersRef;
    private ValueEventListener listener;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (getArguments() != null) {
            paymentFilter = getArguments().getString("paymentFilter", "All");
        }
        View v = inflater.inflate(R.layout.fragment_player, container, false);

        rvPlayers = v.findViewById(R.id.listPlayers);
        etSearch = v.findViewById(R.id.etSearch);
        tvTotal = v.findViewById(R.id.tvTotalPlayers);
        btnCricket = v.findViewById(R.id.btnCricket);
        btnFootball = v.findViewById(R.id.btnFootball);
        
        btnAll = v.findViewById(R.id.btnAll);
        btnU10 = v.findViewById(R.id.btnU10);
        btnU12 = v.findViewById(R.id.btnU12);
        btnU14 = v.findViewById(R.id.btnU14);
        btnU16 = v.findViewById(R.id.btnU16);
        btnU19 = v.findViewById(R.id.btnU19);
        btnOpen = v.findViewById(R.id.btnOpen);

        rvPlayers.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new PlayerAdapter(requireContext(), filtered);
        
        adapter.setOnPlayerActionListener(new PlayerAdapter.OnPlayerActionListener() {
            @Override
            public void onDeletePlayer(PlayerModel player) {
                showDeleteConfirmDialog(player);
            }

            @Override
            public void onEditPlayer(PlayerModel player) {
                Intent intent = new Intent(requireContext(), AddStudentActivity.class);
                intent.putExtra("player", player);
                intent.putExtra("isEditMode", true);
                startActivity(intent);
            }
        });
        
        rvPlayers.setAdapter(adapter);

        String academyId = getAcademyId();
        if (academyId == null) {
            Toast.makeText(requireContext(), "Login required!", Toast.LENGTH_LONG).show();
            return v;
        }

        // Firebase reference
        playersRef = FirebaseDatabase.getInstance().getReference("Players");

        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                all.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    PlayerModel p = ds.getValue(PlayerModel.class);
                    if (p != null) {
                        p.setId(ds.getKey());
                        // Filter by academyId
                        if (academyId.equals(p.getAcademyId())) {
                            all.add(p);
                        }
                    }
                }
                applyFilters();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        // Initial UI State
        updateSportUI(); // might show neither selected if "All"
        updateAgeUI(btnAll); // Default "All" selected

        // Progress Dialog
        final android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(requireContext());
        progressDialog.setMessage("Loading Student List...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                all.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    PlayerModel p = ds.getValue(PlayerModel.class);
                    if (p != null) {
                        p.setId(ds.getKey());
                        // Filter by academyId
                        if (academyId.equals(p.getAcademyId())) {
                            all.add(p);
                        }
                    }
                }
                applyFilters();
                progressDialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        playersRef.addValueEventListener(listener);

        // Search filter
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Sport buttons
        btnCricket.setOnClickListener(v1 -> { 

            // Let's assume simple switching.
            selectedSport = "Cricket"; 
            updateSportUI();
            applyFilters();


        });
        btnFootball.setOnClickListener(v12 -> { 
            selectedSport = "Football"; 
            updateSportUI();
            applyFilters(); 
        });

        // Age buttons
        btnAll.setOnClickListener(v13 -> { selectedAge = null; updateAgeUI(btnAll); applyFilters(); });
        btnU10.setOnClickListener(v14 -> { selectedAge = "U-10"; updateAgeUI(btnU10); applyFilters(); });
        btnU12.setOnClickListener(v15 -> { selectedAge = "U-12"; updateAgeUI(btnU12); applyFilters(); });
        btnU14.setOnClickListener(v16 -> { selectedAge = "U-14"; updateAgeUI(btnU14); applyFilters(); });
        btnU16.setOnClickListener(v17 -> { selectedAge = "U-16"; updateAgeUI(btnU16); applyFilters(); });
        btnU19.setOnClickListener(v19 -> { selectedAge = "U-19"; updateAgeUI(btnU19); applyFilters(); });
        btnOpen.setOnClickListener(v18 -> { selectedAge = "Senior"; updateAgeUI(btnOpen); applyFilters(); });

        // Initial UI State
        updateSportUI(); // might show neither selected if "All"
        updateAgeUI(btnAll); // Default "All" selected

        return v;
    }

    private String getAcademyId() {
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        return sp.getString("academyId", null);
    }

    private void updateSportUI() {
        // Reset both first
        btnCricket.setBackgroundResource(0); // Clear background
        btnCricket.setTextColor(Color.parseColor("#5A5A5A")); // Gray for unselected
        btnFootball.setBackgroundResource(0); // Clear background
        btnFootball.setTextColor(Color.parseColor("#5A5A5A")); // Gray for unselected

        if ("Cricket".equalsIgnoreCase(selectedSport)) {
            btnCricket.setBackgroundResource(R.drawable.bg_segment_selected); // Terracotta orange
            btnCricket.setTextColor(Color.WHITE);
        } else if ("Football".equalsIgnoreCase(selectedSport)) {
            btnFootball.setBackgroundResource(R.drawable.bg_segment_selected); // Terracotta orange
            btnFootball.setTextColor(Color.WHITE);
        } 
        // If "All" or null, neither is highlighted, which is fine for initial state
    }

    private void updateAgeUI(TextView selectedView) {
        TextView[] allAges = {btnAll, btnU10, btnU12, btnU14, btnU16, btnU19, btnOpen};
        
        for (TextView btn : allAges) {
            if (btn == selectedView) {
                btn.setBackgroundResource(R.drawable.bg_chip_selected); // Terracotta orange
                btn.setTextColor(Color.WHITE);
            } else {
                btn.setBackgroundResource(R.drawable.bg_chip_unselected); // White with gray border
                btn.setTextColor(Color.parseColor("#5A5A5A")); // Gray text for unselected
            }
        }
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        filtered.clear();

        for (PlayerModel p : all) {
            boolean nameOk = p.getName() != null && p.getName().toLowerCase(Locale.ROOT).contains(query);
            boolean sportOk = selectedSport.equals("All") ||
                    (p.getSport() != null && p.getSport().equalsIgnoreCase(selectedSport));
            boolean ageOk = selectedAge == null ||
                    (p.getAgeGroup() != null && p.getAgeGroup().equalsIgnoreCase(selectedAge));

            boolean paymentOk = true;
            if ("Paid".equalsIgnoreCase(paymentFilter)) {
                paymentOk = isPaid(p);
            } else if ("Unpaid".equalsIgnoreCase(paymentFilter)) {
                paymentOk = !isPaid(p);
            }

            if (nameOk && sportOk && ageOk && paymentOk) {
                filtered.add(p);
            }
        }

        // Strict Sorting: Active students first, then Inactive
        java.util.Collections.sort(filtered, (p1, p2) -> {
            if (p1.isActive() && !p2.isActive()) return -1;
            if (!p1.isActive() && p2.isActive()) return 1;
            // Maintain alphabetical order within groups
            String name1 = p1.getName() != null ? p1.getName() : "";
            String name2 = p2.getName() != null ? p2.getName() : "";
            return name1.compareToIgnoreCase(name2);
        });

        adapter.notifyDataSetChanged();
        
        if ("Paid".equalsIgnoreCase(paymentFilter)) {
            tvTotal.setText("Paid Players = " + filtered.size());
        } else if ("Unpaid".equalsIgnoreCase(paymentFilter)) {
            tvTotal.setText("Unpaid Players = " + filtered.size());
        } else {
            tvTotal.setText("Total Players = " + filtered.size());
        }
    }

    private boolean isPaid(PlayerModel p) {
        try {
            String remaining = p.getRemainingFees().replaceAll("[^\\d]", "");
            if (remaining.isEmpty()) return true;
            return Integer.parseInt(remaining) <= 0;
        } catch (Exception e) {
            return true;
        }
    }

    private void showDeleteConfirmDialog(PlayerModel player) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Player")
                .setMessage("Are you sure you want to delete " + player.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deletePlayer(player))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deletePlayer(PlayerModel player) {
        if (player.getId() == null) {
            Toast.makeText(requireContext(), "Invalid player ID", Toast.LENGTH_SHORT).show();
            return;
        }

        playersRef.child(player.getId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(requireContext(), "Player deleted successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Failed to delete player: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (playersRef != null && listener != null) {
            playersRef.removeEventListener(listener);
        }
    }
}
