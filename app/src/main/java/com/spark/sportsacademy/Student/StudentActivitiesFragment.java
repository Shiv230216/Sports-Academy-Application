package com.spark.sportsacademy.Student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.spark.sportsacademy.Model.AnnouncementModel;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StudentActivitiesFragment extends Fragment {

    private RecyclerView rvActivities;
    private View layoutEmptyState;
    private List<AnnouncementModel> activityList;
    private ActivityAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_activities, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        rvActivities = view.findViewById(R.id.rvActivities);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
        activityList = new ArrayList<>();
        adapter = new ActivityAdapter(activityList);
        
        rvActivities.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvActivities.setAdapter(adapter);
        
        loadActivities();
    }

    private void loadActivities() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Notice");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                activityList.clear();
                for (DataSnapshot postSnap : snapshot.getChildren()) {
                    AnnouncementModel model = postSnap.getValue(AnnouncementModel.class);
                    if (model != null) {
                        activityList.add(model);
                    }
                }
                Collections.reverse(activityList);
                adapter.notifyDataSetChanged();
                
                if (layoutEmptyState != null) {
                    if (activityList.isEmpty()) {
                        layoutEmptyState.setVisibility(View.VISIBLE);
                        TextView tvTitle = layoutEmptyState.findViewById(R.id.tv_empty_title);
                        TextView tvSub = layoutEmptyState.findViewById(R.id.tv_empty_subtitle);
                        if (tvTitle != null) tvTitle.setText("No Announcements");
                        if (tvSub != null) tvSub.setText("Check back later for important updates and notifications.");
                    } else {
                        layoutEmptyState.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {
        private List<AnnouncementModel> list;

        ActivityAdapter(List<AnnouncementModel> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity_card, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            AnnouncementModel model = list.get(position);
            holder.tvTitle.setText(model.getTitle());
            holder.tvDate.setText(model.getDate());
            holder.tvDesc.setText(model.getDescription());

            holder.itemView.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(getContext(), NoticeDetailActivity.class);
                intent.putExtra("title", model.getTitle());
                intent.putExtra("date", model.getDate());
                intent.putExtra("description", model.getDescription());
                intent.putExtra("imageUrl", model.getImageUrl());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDate, tvDesc;
            ViewHolder(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tvActivityTitle);
                tvDate = v.findViewById(R.id.tvActivityDate);
                tvDesc = v.findViewById(R.id.tvActivityDesc);
            }
        }
    }
}
