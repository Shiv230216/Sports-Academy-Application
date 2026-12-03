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

    private List<PlayerModel> playerList;

    public AttendanceAdapter(List<PlayerModel> playerList) {
        this.playerList = playerList;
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

        // Set attendance status (Non-editable)
        String status = player.getAttendance();
        if ("Present".equals(status)) {
            holder.tvStatus.setText("Present");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_present);
            holder.tvStatus.setVisibility(View.VISIBLE);
        } else if ("Absent".equals(status)) {
            holder.tvStatus.setText("Absent");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_absent);
            holder.tvStatus.setVisibility(View.VISIBLE);
        } else {
            holder.tvStatus.setText("Not Marked");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_unselected);
            holder.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray));
            holder.tvStatus.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAgeGroup, tvStatus;
        ImageView playerImage;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.player_name);
            tvAgeGroup = itemView.findViewById(R.id.player_age_group);
            tvStatus = itemView.findViewById(R.id.tv_attendance_status);
            playerImage = itemView.findViewById(R.id.player_image);
        }
    }
}
