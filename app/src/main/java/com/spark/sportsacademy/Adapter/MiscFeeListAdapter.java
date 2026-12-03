package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.MiscFeeModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class MiscFeeListAdapter extends RecyclerView.Adapter<MiscFeeListAdapter.ViewHolder> {

    private Context context;
    private List<MiscFeeModel> feeList;
    private OnActionClickListener listener;

    public interface OnActionClickListener {
        void onEdit(MiscFeeModel fee);
        void onDelete(MiscFeeModel fee);
    }

    public MiscFeeListAdapter(Context context, List<MiscFeeModel> feeList, OnActionClickListener listener) {
        this.context = context;
        this.feeList = feeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_misc_fee_manage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MiscFeeModel fee = feeList.get(position);

        // Fee ID here is actually the Title Key used to group them
        holder.tvFeeTitle.setText(fee.getTitle());
        holder.tvFeeAmount.setText("₹" + fee.getAmount());
        holder.tvFeeDate.setText(fee.getDate());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(fee));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(fee));
    }

    @Override
    public int getItemCount() {
        return feeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFeeTitle, tvFeeAmount, tvFeeDate;
        LinearLayout btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFeeTitle = itemView.findViewById(R.id.tvFeeTitle);
            tvFeeAmount = itemView.findViewById(R.id.tvFeeAmount);
            tvFeeDate = itemView.findViewById(R.id.tvFeeDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
