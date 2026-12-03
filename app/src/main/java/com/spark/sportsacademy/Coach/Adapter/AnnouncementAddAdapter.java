package com.spark.sportsacademy.Coach.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Coach.Model.AnnouncementAddModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class AnnouncementAddAdapter extends RecyclerView.Adapter<AnnouncementAddAdapter.ViewHolder> {

    private final List<AnnouncementAddModel> announcementList;
    private final Context context;

    public AnnouncementAddAdapter(List<AnnouncementAddModel> announcementList, Context context) {
        this.announcementList = announcementList;
        this.context = context;
    }

    @NonNull
    @Override
    public AnnouncementAddAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_announcement_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnnouncementAddAdapter.ViewHolder holder, int position) {
        AnnouncementAddModel item = announcementList.get(position);

        holder.txtTitle.setText(item.getTitle());
        holder.txtDescription.setText(item.getDescription());
        holder.txtPriority.setText(item.getPriority());
        holder.txtDate.setText(item.getDate());

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(context, com.spark.sportsacademy.Student.NoticeDetailActivity.class);
            intent.putExtra("title", item.getTitle());
            intent.putExtra("date", item.getDate());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("imageUrl", item.getImageUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return announcementList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDescription, txtPriority, txtBy, txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtPriority = itemView.findViewById(R.id.txtPriority);
            txtBy = itemView.findViewById(R.id.txtBy);
            txtDate = itemView.findViewById(R.id.txtDate);
        }
    }
}
