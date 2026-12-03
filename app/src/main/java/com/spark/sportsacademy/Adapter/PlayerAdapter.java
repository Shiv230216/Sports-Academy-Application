package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.spark.sportsacademy.Model.PlayerModel;
import com.spark.sportsacademy.PlayerDetailsActivity;
import com.spark.sportsacademy.R;

import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {

    private final Context context;
    private final List<PlayerModel> playerList;
    private OnPlayerActionListener actionListener;

    public interface OnPlayerActionListener {
        void onDeletePlayer(PlayerModel player);
        void onEditPlayer(PlayerModel player);
    }

    public void setOnPlayerActionListener(OnPlayerActionListener actionListener) {
        this.actionListener = actionListener;
    }

    public PlayerAdapter(Context context, List<PlayerModel> playerList) {
        this.context = context;
        this.playerList = playerList;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_player, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        PlayerModel player = playerList.get(position);

        holder.tvName.setText(player.getName());
        holder.tvSport.setText(player.getSport());
        holder.tvAgeGroup.setText(player.getAgeGroup());

        if (player.isActive()) {
            holder.itemView.setAlpha(1.0f);
            holder.tvStatus.setText("Active");
            holder.tvStatus.setTextColor(Color.parseColor("#00C853"));
        } else {
            holder.itemView.setAlpha(0.6f);
            holder.tvStatus.setText("Inactive");
            holder.tvStatus.setTextColor(Color.RED);
        }

        if (player.getProfileUrl() != null && !player.getProfileUrl().isEmpty()) {
            Glide.with(context)
                    .load(player.getProfileUrl())
                    .placeholder(R.drawable.ic_player)
                    .circleCrop()
                    .into(holder.imgProfile);
        } else {
            holder.imgProfile.setImageResource(R.drawable.ic_player);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PlayerDetailsActivity.class);
            intent.putExtra("playerPhone", player.getPhone());
            context.startActivity(intent);
        });

        holder.btnMenu.setOnClickListener(v -> {
             PopupMenu popup = new PopupMenu(context, holder.btnMenu);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");

            popup.setOnMenuItemClickListener(item -> {
                if (actionListener != null) {
                    if (item.getTitle().equals("Edit")) {
                        actionListener.onEditPlayer(player);
                    } else if (item.getTitle().equals("Delete")) {
                        actionListener.onDeletePlayer(player);
                    }
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSport, tvAgeGroup, tvStatus;
        ImageView imgProfile;
        ImageButton btnMenu;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.text_player_name);
            tvSport = itemView.findViewById(R.id.text_player_sport);
            tvAgeGroup = itemView.findViewById(R.id.text_player_age_group);
            tvStatus = itemView.findViewById(R.id.tvstatus);
            imgProfile = itemView.findViewById(R.id.imgProfile);
            btnMenu = itemView.findViewById(R.id.btn_menu_player);
        }
    }
}
