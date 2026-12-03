package com.spark.sportsacademy.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.spark.sportsacademy.Model.PlayerModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    public interface OnAttendanceChangeListener {
        void onAttendanceChanged(PlayerModel player, boolean isPresent);
    }

    private List<PlayerModel> playerList;
    private OnAttendanceChangeListener listener;

    public AttendanceAdapter(List<PlayerModel> playerList, OnAttendanceChangeListener listener) {
        this.playerList = playerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player_list, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        PlayerModel player = playerList.get(position);

        holder.tvName.setText(player.getName());
        holder.tvAgeGroup.setText(player.getAgeGroup());

        // Load profile image
        if (player.getProfileUrl() != null && !player.getProfileUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(player.getProfileUrl())
                    .placeholder(R.drawable.ic_profile)
                    .circleCrop()
                    .into(holder.playerImage);
        } else {
            holder.playerImage.setImageResource(R.drawable.ic_profile);
        }

        // Set button states based on current attendance status
        updateButtons(holder, player.getAttendance());

        // Handle Present button click
        holder.btnPresent.setOnClickListener(v -> {
            if (listener != null) listener.onAttendanceChanged(player, true);
        });

        // Handle Absent button click
        holder.btnAbsent.setOnClickListener(v -> {
            if (listener != null) listener.onAttendanceChanged(player, false);
        });
    }

    private void updateButtons(AttendanceViewHolder holder, String status) {
        if ("Present".equals(status)) {
            holder.btnPresent.setBackgroundResource(R.drawable.background_present);
            holder.btnPresent.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.white));
            holder.btnAbsent.setBackgroundResource(R.drawable.background_absent_unselected);
            holder.btnAbsent.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray));
        } else if ("Absent".equals(status)) {
            holder.btnPresent.setBackgroundResource(R.drawable.background_present_unselected);
            holder.btnPresent.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray));
            holder.btnAbsent.setBackgroundResource(R.drawable.background_absent);
            holder.btnAbsent.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.white));
        } else {
            // Not marked yet
            holder.btnPresent.setBackgroundResource(R.drawable.background_present_unselected);
            holder.btnPresent.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray));
            holder.btnAbsent.setBackgroundResource(R.drawable.background_absent_unselected);
            holder.btnAbsent.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray));
        }
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAgeGroup;
        TextView btnPresent, btnAbsent;
        ImageView playerImage;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.player_name);
            tvAgeGroup = itemView.findViewById(R.id.player_age_group);
            btnPresent = itemView.findViewById(R.id.button_present);
            btnAbsent = itemView.findViewById(R.id.button_absent);
            playerImage = itemView.findViewById(R.id.player_image);
        }
    }
}
