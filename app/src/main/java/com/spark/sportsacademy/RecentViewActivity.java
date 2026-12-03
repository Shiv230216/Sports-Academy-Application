package com.spark.sportsacademy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.AnnouncementAdapter;
import com.spark.sportsacademy.Coach.AddAnnouncementActivity;
import com.spark.sportsacademy.Model.AnnouncementModel;

import java.util.ArrayList;
import java.util.List;

public class RecentViewActivity extends AppCompatActivity {

    private ImageView backButton;
    private MaterialButton addButton;
    private RecyclerView announcementsRecyclerView;
    private AnnouncementAdapter adapter;
    private List<AnnouncementModel> announcementList;
    private DatabaseReference noticeRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recent_view);

        // Initialize Views
        backButton = findViewById(R.id.back_button);
        addButton = findViewById(R.id.add_button);
        announcementsRecyclerView = findViewById(R.id.announcements_recycler_view);

        // Set RecyclerView
        announcementsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        announcementList = new ArrayList<>();
        adapter = new AnnouncementAdapter(this, announcementList);
        announcementsRecyclerView.setAdapter(adapter);

        noticeRef = FirebaseDatabase.getInstance().getReference("Notice");
        loadAnnouncements();

        // Back Button Click
        backButton.setOnClickListener(v -> onBackPressed());

        // Add Button Click
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(RecentViewActivity.this, AddAnnouncementActivity.class);
            startActivity(intent);
        });


    }


    private void loadAnnouncements() {
        noticeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                announcementList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    AnnouncementModel model = ds.getValue(AnnouncementModel.class);
                    if (model != null) {
                        announcementList.add(0, model); // Latest first
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RecentViewActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
