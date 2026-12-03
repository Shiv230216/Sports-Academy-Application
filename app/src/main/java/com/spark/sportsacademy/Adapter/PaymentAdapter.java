package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.Payment;
import com.spark.sportsacademy.R;

import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private Context context;
    private List<Payment> paymentList;

    public PaymentAdapter(Context context, List<Payment> paymentList) {
        this.context = context;
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_smart, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        Payment payment = paymentList.get(position);
        holder.date.setText(payment.getDate());
        holder.amount.setText(payment.getAmount());
        holder.method.setText(payment.getMethod());
        holder.status.setText(payment.getStatus());

        // Change status color using if-else
        String statusLower = payment.getStatus().toLowerCase();
        if (statusLower.equals("paid")) {
            holder.status.setTextColor(context.getResources().getColor(R.color.green_700));
        } else if (statusLower.equals("pending")) {
            holder.status.setTextColor(context.getResources().getColor(R.color.orange_700));
        } else if (statusLower.equals("failed")) {
            holder.status.setTextColor(context.getResources().getColor(R.color.red_700));
        } else {
            holder.status.setTextColor(context.getResources().getColor(R.color.gray));
        }
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView date, amount, method, status;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.text_date);
            amount = itemView.findViewById(R.id.text_amount);
            method = itemView.findViewById(R.id.text_method);
            status = itemView.findViewById(R.id.text_status);
        }
    }
}
