// File: app/src/main/java/com/spark/academyapp/Adapter/TrainerAdapter.java
package com.spark.sportsacademy.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.spark.sportsacademy.Model.Trainer;
import com.spark.sportsacademy.R;

import java.util.List;

public class TrainerAdapter extends RecyclerView.Adapter<TrainerAdapter.TrainerViewHolder> {

    private final List<Trainer> trainerList;
    private final OnTrainerActionListener actionListener;
    private final OnTrainerClickListener clickListener;

    public interface OnTrainerActionListener {
        void onDeleteTrainer(Trainer trainer, int position);
        void onEditTrainer(Trainer trainer);
    }

    public interface OnTrainerClickListener {
        void onTrainerClick(Trainer trainer);
    }

    public TrainerAdapter(List<Trainer> trainerList,
                          OnTrainerActionListener actionListener,
                          OnTrainerClickListener clickListener) {
        this.trainerList = trainerList;
        this.actionListener = actionListener;
        this.clickListener = clickListener;
    }

    @NonNull @Override
    public TrainerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trainer, parent, false);
        return new TrainerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrainerViewHolder holder, int position) {
        Trainer trainer = trainerList.get(position);

        holder.tvName.setText(trainer.getName());
        holder.tvDesignation.setText(String.format("%s - %s Coach",
                trainer.getSport(), trainer.getSessionType()));
        holder.tvPhone.setText(trainer.getPhone());
        holder.tvEmail.setText(trainer.getEmail());

        // Load profile image
        if (trainer.getProfileUrl() != null && !trainer.getProfileUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(trainer.getProfileUrl())
                    .placeholder(R.drawable.ic_person_group)
                    .circleCrop()
                    .into(holder.imgProfile);
        }

        // Item click
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onTrainerClick(trainer);
            }
        });

        // Menu button
        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(holder.itemView.getContext(), holder.btnMenu);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");
            
            popup.setOnMenuItemClickListener(item -> {
                if (actionListener != null) {
                    if (item.getTitle().equals("Edit")) {
                        actionListener.onEditTrainer(trainer);
                    } else if (item.getTitle().equals("Delete")) {
                        actionListener.onDeleteTrainer(trainer, position);
                    }
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return trainerList.size();
    }

    static class TrainerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesignation, tvPhone, tvEmail;
        ImageView imgProfile;
        ImageButton btnMenu;

        TrainerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.text_trainer_name);
            tvDesignation = itemView.findViewById(R.id.text_trainer_designation);
            tvPhone = itemView.findViewById(R.id.text_trainer_phone);
            tvEmail = itemView.findViewById(R.id.text_trainer_email);
            imgProfile = itemView.findViewById(R.id.image_trainer_photo);
            btnMenu = itemView.findViewById(R.id.button_menu);
        }
    }
}