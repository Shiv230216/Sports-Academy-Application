package com.spark.sportsacademy.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.CoachPayoutReportModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class CoachPayoutReportAdapter extends RecyclerView.Adapter<CoachPayoutReportAdapter.ViewHolder> {

    private List<CoachPayoutReportModel> reportList;
    private OnStatusChangeListener statusListener;

    public interface OnStatusChangeListener {
        void onStatusChange(CoachPayoutReportModel model, String newStatus);
    }

    public CoachPayoutReportAdapter(List<CoachPayoutReportModel> reportList, OnStatusChangeListener statusListener) {
        this.reportList = reportList;
        this.statusListener = statusListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_coach_payout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CoachPayoutReportModel model = reportList.get(position);

        holder.tvTrainerName.setText(model.getTrainerName());
        holder.tvTrainerPhone.setText("+91 " + model.getTrainerPhone());
        
        // Status Badge Logic
        String status = model.getStatus() != null ? model.getStatus() : "Unpaid";
        holder.tvStatusBadge.setText(status);
        
        if ("Paid".equalsIgnoreCase(status)) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_badge_paid);
        } else {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_badge_unpaid);
        }

        // Stats with Counts (Clean display for new boxed UI)
        holder.tvSessionInfo.setText(String.valueOf(model.getRegularSessions()));
        holder.tvHalfDayInfo.setText(String.valueOf(model.getHalfTotalCount()));
        holder.tvFullDayInfo.setText(String.valueOf(model.getFullTotalCount()));
        
        // Conditional Display based on Rate Type
        if ("Monthly".equalsIgnoreCase(model.getRateType())) {
            // Hide Session/Day breakdowns
            holder.layoutSessionInfo.setVisibility(View.GONE);
            holder.layoutHalfDayInfo.setVisibility(View.GONE);
            holder.layoutFullDayInfo.setVisibility(View.GONE);
            
            // Show Monthly Text or reuse a view
            holder.tvNetEarnings.setText("₹" + (int)model.getTotalEarned());
            holder.tvSessionAmount.setText("Fixed Monthly Salary"); 
            holder.tvSessionInfo.setText("Monthly");

            // Make sure the session box is visible to show "Fixed Monthly Salary"
            holder.layoutSessionInfo.setVisibility(View.VISIBLE);
             // But hide the title "SESSIONS" in xml if possible or just use the layout
            // A better approach: 
            // Reuse the Session Layout to show "Monthly Salary"
            // Hide Half/Full Day
            
        } else {
            // Show Session/Day Breakdowns
            holder.layoutSessionInfo.setVisibility(View.VISIBLE);
            holder.layoutHalfDayInfo.setVisibility(View.VISIBLE);
            holder.layoutFullDayInfo.setVisibility(View.VISIBLE);
            
            holder.tvSessionInfo.setText(String.valueOf(model.getRegularSessions()));
            holder.tvHalfDayInfo.setText(String.valueOf(model.getHalfTotalCount()));
            holder.tvFullDayInfo.setText(String.valueOf(model.getFullTotalCount()));
            
            holder.tvSessionAmount.setText("₹" + (int)model.getBaseTotalAmt());
            holder.tvHalfDayAmount.setText("₹" + (int)model.getHalfTotalAmt());
            holder.tvFullDayAmount.setText("₹" + (int)model.getFullTotalAmt());
            
            holder.tvNetEarnings.setText("₹" + (int)model.getTotalEarned());
        }

        // Status Click Listener
        holder.tvStatusBadge.setOnClickListener(v -> {
            String currentStatus = model.getStatus();
            String newStatus = "Paid".equalsIgnoreCase(currentStatus) ? "Unpaid" : "Paid";
            if (statusListener != null) {
                statusListener.onStatusChange(model, newStatus);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTrainerName, tvTrainerPhone, tvStatusBadge, tvSessionInfo, tvHalfDayInfo, tvFullDayInfo, tvNetEarnings;
        TextView tvSessionAmount, tvHalfDayAmount, tvFullDayAmount;
        View layoutSessionInfo, layoutHalfDayInfo, layoutFullDayInfo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTrainerName = itemView.findViewById(R.id.tvTrainerName);
            tvTrainerPhone = itemView.findViewById(R.id.tvTrainerPhone);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvSessionInfo = itemView.findViewById(R.id.tvSessionInfo);
            tvHalfDayInfo = itemView.findViewById(R.id.tvHalfDayInfo);
            tvFullDayInfo = itemView.findViewById(R.id.tvFullDayInfo);
            tvNetEarnings = itemView.findViewById(R.id.tvNetEarnings);
            tvSessionAmount = itemView.findViewById(R.id.tvSessionAmount);
            tvHalfDayAmount = itemView.findViewById(R.id.tvHalfDayAmount);
            tvFullDayAmount = itemView.findViewById(R.id.tvFullDayAmount);
            
            layoutSessionInfo = itemView.findViewById(R.id.layoutSessionInfo);
            layoutHalfDayInfo = itemView.findViewById(R.id.layoutHalfDayInfo);
            layoutFullDayInfo = itemView.findViewById(R.id.layoutFullDayInfo);
        }
    }
}