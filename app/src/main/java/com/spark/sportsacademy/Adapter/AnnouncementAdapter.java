package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;
import com.spark.sportsacademy.Model.AnnouncementModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

    private Context context;
    private List<AnnouncementModel> list;


    public AnnouncementAdapter(Context context, List<AnnouncementModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_announcement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnnouncementModel model = list.get(position);

        holder.announcementContent.setText(model.getTitle());
        holder.announcementDescription.setText(model.getDescription());
        holder.announcementTimestamp.setText(model.getDate());
        holder.deleteIcon.setColorFilter(android.graphics.Color.RED);

        // Hide Image in list as requested - will show in Detail Activity
        holder.cardAnnouncementImage.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(context, com.spark.sportsacademy.Student.NoticeDetailActivity.class);
            intent.putExtra("title", model.getTitle());
            intent.putExtra("date", model.getDate());
            intent.putExtra("description", model.getDescription());
            intent.putExtra("imageUrl", model.getImageUrl());
            context.startActivity(intent);
        });

        holder.deleteIcon.setOnClickListener(v -> {
            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(context)
                    .setTitle("Delete Announcement")
                    .setMessage("Are you sure you want to delete this announcement?")
                    .setPositiveButton("Delete", (dialogInterface, which) -> {
                        FirebaseDatabase.getInstance()
                                .getReference("Notice")
                                .child(model.getId())
                                .removeValue()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(context, "Deleted: " + model.getTitle(), Toast.LENGTH_SHORT).show();
                                    int currentPosition = holder.getAdapterPosition();
                                    if (currentPosition != RecyclerView.NO_POSITION) {
                                        list.remove(currentPosition);
                                        notifyItemRemoved(currentPosition);
                                        notifyItemRangeChanged(currentPosition, list.size());
                                    }
                                });
                    })
                    .setNegativeButton("Cancel", null)
                    .create();

            dialog.setOnShowListener(arg0 -> {
                dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setTextColor(android.graphics.Color.RED);
                dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(android.graphics.Color.GRAY);
            });
            dialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView announcementContent, announcementDescription, announcementTimestamp;
        ImageView deleteIcon, announcementIcon;
        ImageView announcementImage;
        View cardAnnouncementImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            announcementContent = itemView.findViewById(R.id.announcement_content);
            announcementDescription = itemView.findViewById(R.id.announcement_description);
            announcementTimestamp = itemView.findViewById(R.id.announcement_timestamp);
            deleteIcon = itemView.findViewById(R.id.delete_icon);
            announcementIcon = itemView.findViewById(R.id.announcement_icon);
            announcementImage = itemView.findViewById(R.id.announcement_image);
            cardAnnouncementImage = itemView.findViewById(R.id.card_announcement_image);
        }
    }
}
