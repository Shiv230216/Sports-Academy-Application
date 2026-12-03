package com.spark.sportsacademy.Coach;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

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
import com.spark.sportsacademy.Coach.Adapter.StudentAdapter;
import com.spark.sportsacademy.Coach.Model.Student;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.List;

public class CoachStudentsFragment extends Fragment {

    private RecyclerView recyclerStudents;
    private StudentAdapter adapter;
    private List<Student> studentList = new ArrayList<>();
    private List<Student> filteredList = new ArrayList<>();
    private SearchView searchView;
    private TextView btnAll, btnU10, btnU12, btnU14, btnU16, btnU19, btnOpen;
    private String selectedAge = null;

    private Spinner spinnerBatch;
    private View layoutEmptyState;
    private DatabaseReference dbRef;
    private ValueEventListener studentListener;

    private String academyId; // academy id of the logged-in coach

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_coach_students, container, false);

        recyclerStudents = view.findViewById(R.id.recyclerStudents);
        searchView = view.findViewById(R.id.searchView);
        spinnerBatch = view.findViewById(R.id.spinnerBatch);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);

        // Bind Age Group Buttons
        btnAll = view.findViewById(R.id.btnAll);
        btnU10 = view.findViewById(R.id.btnU10);
        btnU12 = view.findViewById(R.id.btnU12);
        btnU14 = view.findViewById(R.id.btnU14);
        btnU16 = view.findViewById(R.id.btnU16);
        btnU19 = view.findViewById(R.id.btnU19);
        btnOpen = view.findViewById(R.id.btnOpen);

        recyclerStudents.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new StudentAdapter(requireContext(), filteredList);
        recyclerStudents.setAdapter(adapter);

        // ... existing search view styling ...
        int searchTextId = searchView.getContext().getResources().getIdentifier("android:id/search_src_text", null, null);
        android.widget.TextView searchText = searchView.findViewById(searchTextId);
        if (searchText != null) {
            searchText.setTextColor(android.graphics.Color.BLACK);
            searchText.setHintTextColor(android.graphics.Color.GRAY);
        }

        // Setup Spinner
        String[] batches = {"All Sessions", "Morning", "Evening", "Night"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_item, batches);
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerBatch.setAdapter(spinnerAdapter);

        spinnerBatch.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int position, long id) {
                filterData(searchView.getQuery().toString(), batches[position]);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterData(query, spinnerBatch.getSelectedItem().toString());
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterData(newText, spinnerBatch.getSelectedItem().toString());
                return false;
            }
        });

        // Age Selection Listeners
        btnAll.setOnClickListener(v -> { selectedAge = null; updateAgeUI(btnAll); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });
        btnU10.setOnClickListener(v -> { selectedAge = "U-10"; updateAgeUI(btnU10); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });
        btnU12.setOnClickListener(v -> { selectedAge = "U-12"; updateAgeUI(btnU12); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });
        btnU14.setOnClickListener(v -> { selectedAge = "U-14"; updateAgeUI(btnU14); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });
        btnU16.setOnClickListener(v -> { selectedAge = "U-16"; updateAgeUI(btnU16); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });
        btnU19.setOnClickListener(v -> { selectedAge = "U-19"; updateAgeUI(btnU19); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });
        btnOpen.setOnClickListener(v -> { selectedAge = "Senior"; updateAgeUI(btnOpen); filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString()); });

        updateAgeUI(btnAll); // Default

        // Get academyId from SharedPreferences
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);

        if (academyId == null || academyId.isEmpty()) {
            Toast.makeText(getContext(), "Academy ID not found in session", Toast.LENGTH_SHORT).show();
            return view;
        }

        // Firebase reference (Players node)
        dbRef = FirebaseDatabase.getInstance().getReference("Players");

        loadStudents();

        // Back Button Logic
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getActivity() instanceof CoachDashboardActivity) {
                ((CoachDashboardActivity) getActivity()).bottomNavigationView.setSelectedItemId(R.id.nav_home);
            }
        });

        return view;
    }

    private void loadStudents() {
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        String academyId = sp.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(getContext(), "No academy linked. Please login again.", Toast.LENGTH_SHORT).show();
            Log.e("CoachStudentsFragment", "academyId is null, cannot load students.");
            return;
        }

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Players");
        dbRef.orderByChild("academyId").equalTo(academyId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        studentList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            try {
                                Student s = new Student();
                                s.setPhone(ds.getKey());

                                s.setName(ds.child("name").getValue(String.class));
                                s.setSport(ds.child("sport").getValue(String.class));
                                s.setSession(ds.child("session").getValue(String.class));
                                s.setGender(ds.child("gender").getValue(String.class));
                                s.setAcademyId(ds.child("academyId").getValue(String.class));
                                s.setAgeGroup(ds.child("ageGroup").getValue(String.class));
                                Boolean isActive = ds.child("active").getValue(Boolean.class);
                                s.setActive(isActive != null ? isActive : false);

                                s.setGuardianName(ds.child("guardianName").getValue(String.class));
                                s.setGuardianPhone(ds.child("guardianPhone").getValue(String.class));
                                s.setGuardianEmail(ds.child("guardianEmail").getValue(String.class));
                                s.setGuardianRelation(ds.child("guardianRelation").getValue(String.class));

                                s.setPaidFees(getStringValue(ds.child("paidFees")));
                                s.setRemainingFees(getStringValue(ds.child("remainingFees")));
                                s.setTotalFees(getStringValue(ds.child("totalFees")));

                                if (s.getName() != null) {
                                    studentList.add(s);
                                }
                            } catch (Exception e) {
                                Log.e("CoachStudentsFragment", "Error parsing student: " + e.getMessage());
                            }
                        }
                        if (getContext() != null && spinnerBatch != null) {
                            filterData(searchView.getQuery().toString(), spinnerBatch.getSelectedItem().toString());
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to load: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Helper method to convert DataSnapshot value to String (handles both String and numeric types)
    private String getStringValue(DataSnapshot snapshot) {
        if (snapshot.getValue() == null) {
            return "0";
        }
        
        Object value = snapshot.getValue();
        if (value instanceof String) {
            return (String) value;
        } else if (value instanceof Long) {
            return String.valueOf(value);
        } else if (value instanceof Integer) {
            return String.valueOf(value);
        } else if (value instanceof Double) {
            return String.valueOf(((Double) value).intValue());
        } else {
            return value.toString();
        }
    }

    // Updated Filter Logic
    private void filterData(String query, String batch) {
        filteredList.clear();

        for (Student s : studentList) {
            boolean matchesName = s.getName() != null && s.getName().toLowerCase().contains(query.toLowerCase());
            boolean matchesBatch = batch.equals("All Sessions")
                    || (s.getSession() != null && s.getSession().equalsIgnoreCase(batch));
            boolean matchesAge = selectedAge == null
                    || (s.getAgeGroup() != null && s.getAgeGroup().equalsIgnoreCase(selectedAge));

            if (matchesName && matchesBatch && matchesAge) {
                filteredList.add(s);
            }
        }

        // Strict Sorting: Active students first, then Inactive
        java.util.Collections.sort(filteredList, (s1, s2) -> {
            if (s1.isActive() && !s2.isActive()) return -1;
            if (!s1.isActive() && s2.isActive()) return 1;
            // Maintain alphabetical order within groups
            String name1 = s1.getName() != null ? s1.getName() : "";
            String name2 = s2.getName() != null ? s2.getName() : "";
            return name1.compareToIgnoreCase(name2);
        });

        adapter.notifyDataSetChanged();

        if (layoutEmptyState != null) {
            if (filteredList.isEmpty()) {
                layoutEmptyState.setVisibility(View.VISIBLE);
                TextView tvTitle = layoutEmptyState.findViewById(R.id.tv_empty_title);
                if (tvTitle != null) tvTitle.setText("No Students Found");
            } else {
                layoutEmptyState.setVisibility(View.GONE);
            }
        }
    }

    private void updateAgeUI(TextView selectedView) {
        TextView[] allAges = {btnAll, btnU10, btnU12, btnU14, btnU16, btnU19, btnOpen};

        for (TextView btn : allAges) {
            if (btn == selectedView) {

                btn.setBackgroundResource(R.drawable.bg_chip_selected);
                btn.setTextColor(android.graphics.Color.WHITE);

            } else {

                btn.setBackgroundResource(R.drawable.bg_chip_selected_white);
                btn.setTextColor(android.graphics.Color.parseColor("#3294A2"));
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dbRef != null && studentListener != null) {
            dbRef.removeEventListener(studentListener);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStudents(); // Re-fetch every time the fragment is visible
    }
}
