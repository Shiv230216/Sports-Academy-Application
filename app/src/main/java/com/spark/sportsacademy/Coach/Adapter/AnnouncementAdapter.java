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

public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

    private List<AnnouncementAddModel> list;
    private Context context;

    public AnnouncementAdapter(List<AnnouncementAddModel> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_announcement_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnnouncementAddModel model = list.get(position);

        holder.txtTitle.setText(model.title);
        holder.txtDescription.setText(model.description);
        holder.txtPriority.setText(model.priority);
        holder.txtBy.setText("By: " + model.createdBy);
        holder.txtDate.setText("• " + model.date);
    }

    @Override
    public int getItemCount() {
        return list.size();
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
