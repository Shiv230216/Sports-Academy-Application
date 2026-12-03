package com.spark.sportsacademy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.Trainer;

import java.util.ArrayList;
import java.util.List;

public class TrainerAdapter extends RecyclerView.Adapter<TrainerAdapter.TrainerViewHolder> {

    private Context context;
    private List<Trainer> trainerList;
    private List<Trainer> trainerListFull; // for filtering/search

    public TrainerAdapter(List<Trainer> trainerList) {
        this.trainerList = trainerList;
        trainerListFull = new ArrayList<>(trainerList);
    }

    @NonNull
    @Override
    public TrainerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_trainer, parent, false);
        return new TrainerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrainerViewHolder holder, int position) {
        Trainer TrainerModel = trainerList.get(position);

        // Set trainer details
        holder.trainerName.setText(TrainerModel.getName());
        holder.trainerSport.setText(TrainerModel.getSport());
        holder.trainerPhone.setText(TrainerModel.getPhone());
        holder.trainerEmail.setText(TrainerModel.getEmail());

        // Placeholder image (replace with Glide/Picasso if needed)
        holder.trainerImage.setImageResource(R.drawable.ic_profile);

        // Delete trainer
        holder.buttonDelete.setOnClickListener(v -> {
            trainerList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, trainerList.size());
        });

        // Menu click (optional)
        holder.buttonMenu.setOnClickListener(v -> {
            // Handle menu actions like edit, view profile, etc.
        });
    }

    @Override
    public int getItemCount() {
        return trainerList.size();
    }

    // Filter trainers by sport, name, or any field
    public void updateList(List<Trainer> filteredList) {
        trainerList = filteredList;
        notifyDataSetChanged();
    }

    public static class TrainerViewHolder extends RecyclerView.ViewHolder {
        ImageView trainerImage;
        TextView trainerName, trainerSport, trainerPhone, trainerEmail;
        ImageButton buttonMenu, buttonDelete;

        public TrainerViewHolder(@NonNull View itemView) {
            super(itemView);
            trainerImage = itemView.findViewById(R.id.image_trainer_photo);
            trainerName = itemView.findViewById(R.id.text_trainer_name);
            trainerSport = itemView.findViewById(R.id.text_trainer_designation);
            trainerPhone = itemView.findViewById(R.id.text_trainer_phone);
            trainerEmail = itemView.findViewById(R.id.text_trainer_email);
            buttonMenu = itemView.findViewById(R.id.button_menu);
            buttonDelete = itemView.findViewById(R.id.button_add_fee);
        }
    }
}
