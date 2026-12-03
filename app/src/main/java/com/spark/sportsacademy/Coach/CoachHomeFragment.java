package com.spark.sportsacademy.Coach;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
import com.spark.sportsacademy.Coach.Adapter.AnnouncementAddAdapter;
import com.spark.sportsacademy.Coach.Model.AnnouncementAddModel;
import com.spark.sportsacademy.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CoachHomeFragment extends Fragment {

    private TextView tvWelcome, tvDate, tvViewAll;
    private LinearLayout itemTakeAttendance, itemMarkAttendance,
            itemCreateAnnouncement, itemViewStudents, itemAddStudent;
    private RecyclerView recyclerAnnouncements;

    private AnnouncementAddAdapter announcementAdapter;
    private List<AnnouncementAddModel> announcementsList;
    private List<AnnouncementAddModel> recentAnnouncementsList; // For showing only 2 recent

    private DatabaseReference announcementRef;

    public CoachHomeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_coach_home, container, false);

        initViews(view);
        setDate();
        setupRecyclerView();
        setupClickListeners();
        loadRecentAnnouncements();

        return view;
    }

    private void initViews(View view) {
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvDate = view.findViewById(R.id.tvDate);
        tvViewAll = view.findViewById(R.id.tvViewAll);

        itemTakeAttendance = view.findViewById(R.id.item_take_attendance);
        itemMarkAttendance = view.findViewById(R.id.item_mark_attendance);
        itemCreateAnnouncement = view.findViewById(R.id.item_create_announcement);
        itemViewStudents = view.findViewById(R.id.item_view_students);
        itemAddStudent = view.findViewById(R.id.item_add_student);

        recyclerAnnouncements = view.findViewById(R.id.recyclerAnnouncements);
    }

    private void setDate() {
        String today = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
                .format(new Date());
        tvDate.setText(today);
    }

    private void setupRecyclerView() {
        recentAnnouncementsList = new ArrayList<>();
        announcementAdapter = new AnnouncementAddAdapter(recentAnnouncementsList, getContext());
        
        recyclerAnnouncements.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerAnnouncements.setAdapter(announcementAdapter);
        recyclerAnnouncements.setNestedScrollingEnabled(false); // Disable nested scrolling for better performance
        
        // Initialize Firebase reference
        announcementRef = FirebaseDatabase.getInstance().getReference("Notice");
    }

    private void loadRecentAnnouncements() {
        announcementRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                announcementsList = new ArrayList<>();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    AnnouncementAddModel model = snap.getValue(AnnouncementAddModel.class);
                    if (model != null) {
                        announcementsList.add(model);
                    }
                }

                // Reverse to get newest first
                Collections.reverse(announcementsList);

                // Show only 2 recent announcements
                recentAnnouncementsList.clear();
                int count = Math.min(2, announcementsList.size());
                for (int i = 0; i < count; i++) {
                    recentAnnouncementsList.add(announcementsList.get(i));
                }

                announcementAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void setupClickListeners() {
        itemTakeAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), MarkAttendanceActivity.class);
            String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            intent.putExtra("Date", today);
            startActivity(intent);
        });

        itemMarkAttendance.setOnClickListener(v ->
                startActivity(new Intent(getContext(), MycoachAttendanceActivity.class)));

        itemCreateAnnouncement.setOnClickListener(v ->
                startActivity(new Intent(getContext(), AddAnnouncementActivity.class)));

        itemViewStudents.setOnClickListener(v -> {
            CoachStudentsFragment fragment = new CoachStudentsFragment();

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        itemAddStudent.setOnClickListener(v ->
                startActivity(new Intent(getContext(), AddStudentActivity.class)));

        // View All button - Navigate to CoachAnnouncementsFragment
        tvViewAll.setOnClickListener(v -> {
            CoachAnnouncementsFragment fragment = new CoachAnnouncementsFragment();

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });
    }
}
