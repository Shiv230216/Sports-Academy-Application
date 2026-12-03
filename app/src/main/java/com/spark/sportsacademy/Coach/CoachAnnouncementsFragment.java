package com.spark.sportsacademy.Coach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Coach.Adapter.AnnouncementAddAdapter;
import com.spark.sportsacademy.Coach.Model.AnnouncementAddModel;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CoachAnnouncementsFragment extends Fragment {

    private RecyclerView recyclerViewAnnouncements;
    private FloatingActionButton btnAddAnnouncement;
    private AnnouncementAddAdapter adapter;
    private List<AnnouncementAddModel> announcementList;

    private DatabaseReference announcementRef;

    // Launcher for AddAnnouncementActivity
    private final ActivityResultLauncher<Intent> addLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {

                    String title = result.getData().getStringExtra("title");
                    String description = result.getData().getStringExtra("description");
                    String date = result.getData().getStringExtra("date");

                    AnnouncementAddModel model = new AnnouncementAddModel(
                            title,
                            description,
                            "Medium",
                            "Coach",
                            date,
                            false
                    );

                    String id = announcementRef.push().getKey();
                    announcementRef.child(id).setValue(model);
                }
            });

    public CoachAnnouncementsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_coach_announcements, container, false);

        recyclerViewAnnouncements = view.findViewById(R.id.recyclerViewAnnouncements);
        btnAddAnnouncement = view.findViewById(R.id.btnAddAnnouncement);

        recyclerViewAnnouncements.setLayoutManager(new LinearLayoutManager(requireContext()));

        announcementList = new ArrayList<>();
        adapter = new AnnouncementAddAdapter(announcementList, requireContext());
        recyclerViewAnnouncements.setAdapter(adapter);

        announcementRef = FirebaseDatabase.getInstance().getReference("Notice");

        loadAnnouncements();

        btnAddAnnouncement.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddAnnouncementActivity.class);
            addLauncher.launch(intent);
        });

        // Back Button Logic
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getActivity() instanceof CoachDashboardActivity) {
                ((CoachDashboardActivity) getActivity()).bottomNavigationView.setSelectedItemId(R.id.nav_home);
            }
        });

        return view;
    }

    // Load data from Firebase
    private void loadAnnouncements() {
        announcementRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                announcementList.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    AnnouncementAddModel model = snap.getValue(AnnouncementAddModel.class);
                    if (model != null) {
                        announcementList.add(model);
                    }
                }

                Collections.reverse(announcementList); // newest on top
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
