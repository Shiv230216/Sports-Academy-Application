package com.spark.sportsacademy.Coach.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Coach.Model.PlayerAttendModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class MarkAttendanceAdapter extends RecyclerView.Adapter<MarkAttendanceAdapter.ViewHolder> {

    Context context;
    List<PlayerAttendModel> list;

    public MarkAttendanceAdapter(Context context, List<PlayerAttendModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_mark_attendance, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        PlayerAttendModel model = list.get(position);

        holder.studentName.setText(model.getName());
        holder.rollNo.setText("Roll: " + (position + 1));
        
        // Set initial
        if (model.getName() != null && !model.getName().isEmpty()) {
            holder.txtInitial.setText(model.getName().substring(0, 1).toUpperCase());
        }

        // Remove listener before setting checked state
        holder.radioGroup.setOnCheckedChangeListener(null);

        if (model.getStatusSaved()) {
            if (model.isPresent()) {
                holder.radioPresent.setChecked(true);
                updateUI(holder, true);
            } else {
                holder.radioAbsent.setChecked(true);
                updateUI(holder, false);
            }
        } else {
            // Default or clear
            holder.radioGroup.clearCheck();
            holder.whatsapp.setVisibility(View.GONE);
        }

        holder.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            model.setStatusSaved(true);
            if (checkedId == holder.radioPresent.getId()) {
                model.setPresent(true);
                updateUI(holder, true);
            } else if (checkedId == holder.radioAbsent.getId()) {
                model.setPresent(false);
                updateUI(holder, false);
            }
        });

        holder.whatsapp.setOnClickListener(v -> {
            if (model.getPhone() != null && !model.getPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://wa.me/" + model.getPhone()));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    private void updateUI(ViewHolder h, boolean isPresent) {
        if (isPresent) {
            h.whatsapp.setVisibility(View.GONE);
        } else {
            h.whatsapp.setVisibility(View.VISIBLE);
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView studentName, rollNo, txtInitial;
        RadioGroup radioGroup;
        RadioButton radioPresent, radioAbsent;
        ImageView whatsapp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            studentName = itemView.findViewById(R.id.student_name);
            rollNo = itemView.findViewById(R.id.roll_no);
            txtInitial = itemView.findViewById(R.id.txtInitial);
            radioGroup = itemView.findViewById(R.id.radio_group);
            radioPresent = itemView.findViewById(R.id.radio_present);
            radioAbsent = itemView.findViewById(R.id.radio_absent);
            whatsapp = itemView.findViewById(R.id.whatsapp);
        }
    }
}
