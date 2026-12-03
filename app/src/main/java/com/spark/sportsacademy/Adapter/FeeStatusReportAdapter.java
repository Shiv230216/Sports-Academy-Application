package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.spark.sportsacademy.Model.FeeReportModel;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.List;

public class FeeStatusReportAdapter extends RecyclerView.Adapter<FeeStatusReportAdapter.ViewHolder> {

    private Context context;

    private List<FeeReportModel> list;
    private List<FeeReportModel> filteredList;

    public FeeStatusReportAdapter(Context context, List<FeeReportModel> list) {
        this.context = context;
        this.list = list;
        this.filteredList = new ArrayList<>(list);
    }

    public void updateList(List<FeeReportModel> newList) {
        this.list = newList;
        this.filteredList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(list);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (FeeReportModel item : list) {
                if (item.getPlayerName().toLowerCase().contains(lowerQuery) || 
                    item.getPlayerPhone().contains(lowerQuery)) {
                    filteredList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_fee_status_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeeReportModel model = filteredList.get(position);

        holder.tvPlayerName.setText(model.getPlayerName());
        holder.tvFeeTitle.setText(model.getFeeTitle());
        holder.tvFeeAmount.setText("₹ " + model.getAmount());
        holder.tvTransactionDate.setText(model.getStatus().equalsIgnoreCase("Pending") ? "Record Date: " + model.getDate() : "Paid on: " + model.getDate());
        
        holder.tvSessionRange.setText(model.getFromDate() + " - " + model.getToDate());
        holder.tvDueDate.setText(model.getDueDate());
        holder.tvTotalRemaining.setText("₹ " + (model.getTotalRemaining() != null ? model.getTotalRemaining() : "0"));

        boolean isPaid = "Paid".equalsIgnoreCase(model.getStatus()) || "Completed".equalsIgnoreCase(model.getStatus());
        holder.tvStatusBadge.setText(isPaid ? "PAID" : "PENDING");
        holder.tvStatusBadge.getBackground().setTint(isPaid ? Color.parseColor("#E8F5E9") : Color.parseColor("#FFEBEE"));
        holder.tvStatusBadge.setTextColor(isPaid ? Color.parseColor("#2E7D32") : Color.parseColor("#C62828"));

        if (model.getProfileUrl() != null && !model.getProfileUrl().isEmpty()) {
            Glide.with(context).load(model.getProfileUrl()).placeholder(R.drawable.ic_player).circleCrop().into(holder.imgProfile);
        } else {
            holder.imgProfile.setImageResource(R.drawable.ic_player);
        }

        // WhatsApp Reminder Logic
        if (!isPaid) {
            holder.btnWhatsApp.setVisibility(View.VISIBLE);
            holder.btnWhatsApp.setImageResource(R.drawable.whtap);
            holder.btnWhatsApp.setOnClickListener(v -> {
                try {
                    String phone = model.getPlayerPhone();
                    if (phone == null || phone.isEmpty()) {
                        Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Format phone for international use if needed (assuming Indian numbers +91)
                    if (!phone.startsWith("+")) {
                        if (phone.length() == 10) phone = "91" + phone;
                    }

                    String message = "Dear *" + model.getPlayerName() + "*,\n\n" +
                            "This is a reminder regarding your pending fee for *" + model.getFeeTitle() + "*:\n" +
                            "Amount: *₹ " + model.getAmount() + "*\n\n" +
                            "Please clear it at the earliest.\n\n" +
                            "Thank you!";
                    
                    String url = "https://api.whatsapp.com/send?phone=" + phone + "&text=" + Uri.encode(message);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(url));
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "WhatsApp not installed or error occurred", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            holder.btnWhatsApp.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlayerName, tvFeeTitle, tvFeeAmount, tvTransactionDate, tvStatusBadge, tvSessionRange, tvDueDate, tvTotalRemaining;
        ImageView imgProfile, btnWhatsApp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlayerName = itemView.findViewById(R.id.text_player_name);
            tvFeeTitle = itemView.findViewById(R.id.text_fee_title);
            tvFeeAmount = itemView.findViewById(R.id.text_fee_amount);
            tvTransactionDate = itemView.findViewById(R.id.text_transaction_date);
            tvStatusBadge = itemView.findViewById(R.id.text_status_badge);
            tvSessionRange = itemView.findViewById(R.id.text_session_range);
            tvDueDate = itemView.findViewById(R.id.text_due_date);
            tvTotalRemaining = itemView.findViewById(R.id.text_total_remaining);
            imgProfile = itemView.findViewById(R.id.img_player_profile);
            btnWhatsApp = itemView.findViewById(R.id.btn_whatsapp_reminder);
        }
    }
}
