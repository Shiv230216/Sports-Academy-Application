package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.PaymentHistoryModel;
import com.spark.sportsacademy.R;
import com.spark.sportsacademy.Student.InvoiceActivity;

import java.util.List;

public class StudentFeeAdapter extends RecyclerView.Adapter<StudentFeeAdapter.ViewHolder> {

    private Context context;
    private List<PaymentHistoryModel> list;
    private OnPaymentClickListener listener;

    public interface OnPaymentClickListener {
        void onPayClick(PaymentHistoryModel model);
    }

    public void setOnPaymentClickListener(OnPaymentClickListener listener) {
        this.listener = listener;
    }

    public StudentFeeAdapter(Context context, List<PaymentHistoryModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PaymentHistoryModel model = list.get(position);

        holder.tvTitle.setText(model.getTitle());
        holder.tvDate.setText(model.getDate());
        holder.tvAmount.setText("₹" + model.getAmount());
        holder.tvStatus.setText(model.getStatus());
        holder.tvMethod.setText(model.getMethod() != null ? model.getMethod() : "Cash/Direct");

        boolean isPaid = "Paid".equalsIgnoreCase(model.getStatus());

        if (isPaid) {
            holder.tvStatus.setTextColor(Color.parseColor("#059669")); // Green
            holder.tvStatus.setBackgroundColor(Color.parseColor("#D1FAE5"));
            holder.tvMethod.setVisibility(View.VISIBLE);
            holder.btnPayItem.setVisibility(View.GONE);
            
            // Open Invoice on click for PAID items
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, InvoiceActivity.class);
                intent.putExtra("title", model.getTitle());
                intent.putExtra("amount", model.getAmount());
                intent.putExtra("date", model.getDate());
                intent.putExtra("method", model.getMethod() != null ? model.getMethod() : "Online");
                intent.putExtra("txnId", model.getPaymentId() != null ? model.getPaymentId() : "N/A");
                context.startActivity(intent);
            });
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#DC2626")); // Red
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FEE2E2"));
            holder.tvMethod.setVisibility(View.GONE);
            holder.btnPayItem.setVisibility(View.VISIBLE);
            
            holder.btnPayItem.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPayClick(model);
                }
            });
            holder.itemView.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvAmount, tvStatus, tvMethod;
        Button btnPayItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_payment_title);
            tvDate = itemView.findViewById(R.id.tv_payment_date);
            tvAmount = itemView.findViewById(R.id.tv_payment_amount);
            tvStatus = itemView.findViewById(R.id.tv_payment_status);
            tvMethod = itemView.findViewById(R.id.tv_payment_method);
            btnPayItem = itemView.findViewById(R.id.btn_pay_item);
        }
    }
}
