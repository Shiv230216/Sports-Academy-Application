package com.spark.sportsacademy.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;
import com.spark.sportsacademy.Model.ExpenseModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private final Context context;
    private final List<ExpenseModel> expenseList;

    public ExpenseAdapter(Context context, List<ExpenseModel> expenseList) {
        this.context = context;
        this.expenseList = expenseList;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        ExpenseModel model = expenseList.get(position);

        // Set data
        holder.itemIcon.setText(model.getCategoryIcon() != null ? model.getCategoryIcon() : "💸");
        holder.itemTitle.setText(model.getTitle());
        
        // Display date and category in subtitle
        String subtitle = "";
        if (model.getDate() != null && !model.getDate().isEmpty()) {
            subtitle = model.getDate();
            if (model.getCategory() != null && !model.getCategory().isEmpty()) {
                subtitle += " • " + model.getCategory();
            }
        } else if (model.getCategory() != null && !model.getCategory().isEmpty()) {
            subtitle = model.getCategory();
        }
        holder.itemSubtitle.setText(subtitle);
        
        holder.amountValue.setText("₹ " + model.getAmount());

        // Menu Click
        holder.menuIcon.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.menuIcon);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");
            
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Edit")) {
                    Intent intent = new Intent(context, com.spark.sportsacademy.AddExpenseActivity.class);
                    intent.putExtra("id", model.getId());
                    context.startActivity(intent);
                } else if (item.getTitle().equals("Delete")) {
                    showDeleteDialog(model);
                }
                return true;
            });
            popup.show();
        });
    }

    private void showDeleteDialog(ExpenseModel model) {
        if (model.getId() == null) return;
        
        new AlertDialog.Builder(context)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    FirebaseDatabase.getInstance().getReference("fees").child("expenses")
                            .child(model.getId())
                            .removeValue()
                            .addOnSuccessListener(aVoid -> 
                                Toast.makeText(context, "Expense Deleted", Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        CardView cardRoot;
        TextView itemIcon, itemTitle, itemSubtitle, amountValue;
        ImageView menuIcon;
        // References for GONE views
        View itemDate, statusText, statusIcon, btnView, btnEdit;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.card_root);
            menuIcon = itemView.findViewById(R.id.menu_icon);
            itemIcon = itemView.findViewById(R.id.item_icon);
            itemTitle = itemView.findViewById(R.id.item_title);
            itemSubtitle = itemView.findViewById(R.id.item_subtitle);
            amountValue = itemView.findViewById(R.id.amount_value);
        }
    }
}
