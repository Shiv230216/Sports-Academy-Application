package com.spark.sportsacademy.Coach.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Coach.Model.PlayerAttendModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class PlayerAttendAdapter extends RecyclerView.Adapter<PlayerAttendAdapter.PlayerViewHolder> {

    private final Context context;
    private final List<PlayerAttendModel> playerList;

    public PlayerAttendAdapter(Context context, List<PlayerAttendModel> playerList) {
        this.context = context;
        this.playerList = playerList;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_coach_player_attend, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        PlayerAttendModel player = playerList.get(position);
        holder.tvName.setText(player.getName());
        holder.tvId.setText("ID: " + player.getId());
        holder.etRemarks.setText(player.getRemarks());

        // Set button colors based on attendance
        if (player.isPresent()) {
            holder.btnPresent.setBackgroundTintList(context.getResources().getColorStateList(R.color.green_200));
            holder.btnAbsent.setBackgroundTintList(context.getResources().getColorStateList(R.color.gray));
        } else {
            holder.btnPresent.setBackgroundTintList(context.getResources().getColorStateList(R.color.gray));
            holder.btnAbsent.setBackgroundTintList(context.getResources().getColorStateList(R.color.red));
        }

        // Button click listeners
        holder.btnPresent.setOnClickListener(v -> {
            player.setPresent(true);
            notifyItemChanged(position);
        });

        holder.btnAbsent.setOnClickListener(v -> {
            player.setPresent(false);
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    static class PlayerViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvId;
        Button btnPresent, btnAbsent;
        TextView etRemarks;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPlayerName);
            tvId = itemView.findViewById(R.id.tvPlayerId);
            etRemarks = itemView.findViewById(R.id.tvPlayerRemarks);
            btnPresent = itemView.findViewById(R.id.btnPresent);
            btnAbsent = itemView.findViewById(R.id.btnAbsent);
        }
    }
}
