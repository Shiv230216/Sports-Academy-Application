package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.PaymentHistoryModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class PaymentHistoryAdapter extends RecyclerView.Adapter<PaymentHistoryAdapter.ViewHolder> {

    private Context context;
    private List<PaymentHistoryModel> paymentList;
    private OnPaymentClickListener listener;

    public interface OnPaymentClickListener {
        void onPaymentClick(PaymentHistoryModel payment, int position);
    }

    public PaymentHistoryAdapter(Context context, List<PaymentHistoryModel> paymentList) {
        this.context = context;
        this.paymentList = paymentList;
    }

    public void setOnPaymentClickListener(OnPaymentClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PaymentHistoryModel payment = paymentList.get(position);

        holder.tvTitle.setText(payment.getTitle() != null ? payment.getTitle() : "Payment");
        holder.tvDate.setText(payment.getDate() != null ? payment.getDate() : "N/A");
        holder.tvAmount.setText("₹" + (payment.getAmount() != null ? payment.getAmount() : "0"));
        holder.tvMethod.setText(payment.getMethod() != null ? payment.getMethod() : "Cash");

        // Set status with color
        String status = payment.getStatus() != null ? payment.getStatus() : "Paid"; // Default to Paid for legacy
        holder.tvStatus.setText(status);

        switch (status.toLowerCase()) {
            case "paid":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#D1FAE5"));
                holder.tvStatus.setTextColor(Color.parseColor("#059669"));
                break;
            case "pending":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEF3C7"));
                holder.tvStatus.setTextColor(Color.parseColor("#D97706"));
                break;
            case "failed":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEE2E2"));
                holder.tvStatus.setTextColor(Color.parseColor("#DC2626"));
                break;
            default:
                holder.tvStatus.setBackgroundColor(Color.parseColor("#E5E7EB"));
                holder.tvStatus.setTextColor(Color.parseColor("#6B7280"));
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPaymentClick(payment, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvAmount, tvStatus, tvMethod;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_payment_title);
            tvDate = itemView.findViewById(R.id.tv_payment_date);
            tvAmount = itemView.findViewById(R.id.tv_payment_amount);
            tvStatus = itemView.findViewById(R.id.tv_payment_status);
            tvMethod = itemView.findViewById(R.id.tv_payment_method);
        }
    }
}
