package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.PlayerModel;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlayerSelectionAdapter extends RecyclerView.Adapter<PlayerSelectionAdapter.ViewHolder> {

    private Context context;
    private List<PlayerModel> playerList;
    private Set<String> selectedPlayerPhones;
    private OnSelectionChangedListener listener;

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int count);
    }

    public PlayerSelectionAdapter(Context context, List<PlayerModel> playerList, OnSelectionChangedListener listener) {
        this.context = context;
        this.playerList = playerList;
        this.selectedPlayerPhones = new HashSet<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_player_selection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlayerModel player = playerList.get(position);
        
        holder.textPlayerName.setText(player.getName());
        holder.textPlayerPhone.setText(player.getPhone());
        holder.textPlayerSport.setText(player.getSport() + " - " + player.getAgeGroup());
        
        String phone = player.getPhone();
        holder.checkBox.setChecked(selectedPlayerPhones.contains(phone));
        
        holder.itemView.setOnClickListener(v -> {
            if (selectedPlayerPhones.contains(phone)) {
                selectedPlayerPhones.remove(phone);
                holder.checkBox.setChecked(false);
            } else {
                selectedPlayerPhones.add(phone);
                holder.checkBox.setChecked(true);
            }
            if (listener != null) {
                listener.onSelectionChanged(selectedPlayerPhones.size());
            }
        });
        
        holder.checkBox.setOnClickListener(v -> {
            if (holder.checkBox.isChecked()) {
                selectedPlayerPhones.add(phone);
            } else {
                selectedPlayerPhones.remove(phone);
            }
            if (listener != null) {
                listener.onSelectionChanged(selectedPlayerPhones.size());
            }
        });
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    public List<String> getSelectedPlayerPhones() {
        return new ArrayList<>(selectedPlayerPhones);
    }

    public void updateSelectionCounts() {
        selectedPlayerPhones.clear();
        if (playerList != null) {
            for (PlayerModel player : playerList) {
                if (player.isSelected() && player.getPhone() != null) {
                    selectedPlayerPhones.add(player.getPhone());
                }
            }
        }
        notifyDataSetChanged();
        if (listener != null) {
            listener.onSelectionChanged(selectedPlayerPhones.size());
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textPlayerName, textPlayerPhone, textPlayerSport;
        CheckBox checkBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textPlayerName = itemView.findViewById(R.id.text_player_name);
            textPlayerPhone = itemView.findViewById(R.id.text_player_phone);
            textPlayerSport = itemView.findViewById(R.id.text_player_sport);
            checkBox = itemView.findViewById(R.id.checkbox_player);
        }
    }
}
