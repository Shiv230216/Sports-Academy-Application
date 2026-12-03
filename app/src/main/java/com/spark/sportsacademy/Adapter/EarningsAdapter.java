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
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.spark.sportsacademy.AddEarningActivity;
import com.spark.sportsacademy.Model.EarningModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class EarningsAdapter extends RecyclerView.Adapter<EarningsAdapter.EarningsViewHolder> {

    private final List<EarningModel> earnings;
    private final Context context;

    public EarningsAdapter(Context context, List<EarningModel> earnings) {
        this.context = context;
        this.earnings = earnings;
    }

    @NonNull
    @Override
    public EarningsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_earning, parent, false);
        return new EarningsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EarningsViewHolder holder, int position) {
        EarningModel earning = earnings.get(position);

        holder.tvTitle.setText(earning.getTitle());
        holder.tvSubtitle.setText(earning.getSubtitle());
        holder.tvAmount.setText(earning.getAmount());

        holder.menuIcon.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.menuIcon);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");
            
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Edit")) {
                    Intent intent = new Intent(context, AddEarningActivity.class);
                    intent.putExtra("id", earning.getId());
                    intent.putExtra("title", earning.getTitle());
                    intent.putExtra("subtitle", earning.getSubtitle());
                    intent.putExtra("date", earning.getDate());
                    if (earning.getAmount() != null) {
                       intent.putExtra("amount", earning.getAmount().replace("₹ ", "").replace("₹", ""));
                    }
                    intent.putExtra("status", earning.getStatus());
                    intent.putExtra("desc", earning.getDescription());
                    intent.putExtra("type", earning.getType());

                    context.startActivity(intent);
                } else if (item.getTitle().equals("Delete")) {
                    showDeleteDialog(earning, position);
                }
                return true;
            });
            popup.show();
        });
    }

    private void showDeleteDialog(EarningModel earning, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Earning")
                .setMessage("Are you sure you want to delete this earning record? This will permanently delete it from all records.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    
                    // 1. Determine Source Reference (PaymentHistory or MiscFee or Earnings)
                    DatabaseReference refSource = null;
                    
                    if ("Academic".equals(earning.getType())) {
                        if (earning.getStudentPhone() != null && earning.getId() != null) {
                            refSource = FirebaseDatabase.getInstance().getReference("PaymentHistory")
                                    .child(earning.getStudentPhone()).child(earning.getId());
                        }
                    } else if ("Misc".equals(earning.getType())) {
                        // Path: fees/miscfee/{Category}/{Phone}
                         if (earning.getCategory() != null && earning.getStudentPhone() != null) {
                             refSource = FirebaseDatabase.getInstance().getReference("fees").child("miscfee")
                                     .child(earning.getCategory()).child(earning.getStudentPhone());
                         }
                    } else {
                        // Other - already covered by global, but maybe used for local list checks?
                        // If it's "Other", it lives in fees/earnings primarily.
                        if (earning.getId() != null) {
                            refSource = FirebaseDatabase.getInstance().getReference("fees").child("earnings")
                                    .child(earning.getId());
                        }
                    }
                    
                    // 2. Determine Global Earning Reference (for permanent delete from earning node)
                    DatabaseReference refGlobal = null;
                    if (earning.getId() != null) {
                        refGlobal = FirebaseDatabase.getInstance().getReference("fees").child("earnings")
                                .child(earning.getId());
                    }

                    // Execute Deletions
                    if (refSource != null || refGlobal != null) {
                        // Delete from source
                        if (refSource != null) refSource.removeValue();
                        
                        // Delete from global earning node (AS REQUESTED)
                        if (refGlobal != null) {
                             refGlobal.removeValue().addOnSuccessListener(aVoid -> {
                                Toast.makeText(context, "Deleted Permanently", Toast.LENGTH_SHORT).show();
                                try {
                                    earnings.remove(position);
                                    notifyItemRemoved(position);
                                    notifyItemRangeChanged(position, earnings.size());
                                } catch (Exception e) {
                                    notifyDataSetChanged();
                                }
                             }).addOnFailureListener(e -> Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        } else {
                             // Fallback if only source existed (unlikely if IDs match)
                             Toast.makeText(context, "Deleted from Source", Toast.LENGTH_SHORT).show();
                             try {
                                 earnings.remove(position);
                                 notifyItemRemoved(position);
                             } catch (Exception e) {}
                        }
                    } else {
                        Toast.makeText(context, "Delete failed: Data missing", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return earnings.size();
    }

    static class EarningsViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvAmount;
        ImageView menuIcon;

        public EarningsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.item_title);
            tvSubtitle = itemView.findViewById(R.id.item_subtitle);
            tvAmount = itemView.findViewById(R.id.amount_value);
            menuIcon = itemView.findViewById(R.id.menu_icon);
        }
    }
}
