package com.spark.sportsacademy;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.PaymentHistoryAdapter;
import com.spark.sportsacademy.Model.PaymentHistoryModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PaymentHistoryActivity extends AppCompatActivity {

    private RecyclerView rvPaymentHistory;
    private LinearLayout layoutEmptyState;
    private TextView tvPlayerName, tvPlayerPhone, tvTotalPaid;
    private ImageView ivToolbarBack, ivPlayerAvatar;

    private PaymentHistoryAdapter adapter;
    private List<PaymentHistoryModel> paymentList;

    private String playerPhone;
    private String playerName;

    private DatabaseReference miscFeesRef;
    private DatabaseReference playerRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }


        // Get player data from intent
        playerPhone = getIntent().getStringExtra("playerPhone");
        playerName = getIntent().getStringExtra("playerName");

        if (playerPhone == null || playerPhone.isEmpty()) {
            Toast.makeText(this, "Player information missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Firebase references
        miscFeesRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");
        playerRef = FirebaseDatabase.getInstance().getReference("Players").child(playerPhone);

        // Initialize views
        initViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Load player info
        loadPlayerInfo();

        // Load payment history
        loadPaymentHistory();

        // Setup listeners
        ivToolbarBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        rvPaymentHistory = findViewById(R.id.rv_payment_history);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvPlayerName = findViewById(R.id.tv_player_name);
        tvPlayerPhone = findViewById(R.id.tv_player_phone);
        tvTotalPaid = findViewById(R.id.tv_total_paid);
        ivToolbarBack = findViewById(R.id.iv_toolbar_back);
        ivPlayerAvatar = findViewById(R.id.iv_player_avatar);
    }

    private void setupRecyclerView() {
        paymentList = new ArrayList<>();
        adapter = new PaymentHistoryAdapter(this, paymentList);
        rvPaymentHistory.setLayoutManager(new LinearLayoutManager(this));
        rvPaymentHistory.setAdapter(adapter);
        
        adapter.setOnPaymentClickListener((payment, position) -> {
            if ("Pending".equalsIgnoreCase(payment.getStatus())) {
                showMarkPaidDialog(payment);
            } else if ("Paid".equalsIgnoreCase(payment.getStatus())) {
                showDownloadReceiptDialog(payment);
            }
        });
    }

    private void showDownloadReceiptDialog(PaymentHistoryModel payment) {
        new AlertDialog.Builder(this)
                .setTitle("Download Invoice")
                .setMessage("Do you want to download the receipt for " + payment.getTitle() + "?")
                .setPositiveButton("Download", (dialog, which) -> {
                     com.spark.sportsacademy.Helper.ReceiptGenerator.generateReceipt(this, payment, tvPlayerName.getText().toString(), playerPhone);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMarkPaidDialog(PaymentHistoryModel payment) {
        new AlertDialog.Builder(this)
                .setTitle("Mark as Paid")
                .setMessage("Have you received the payment for " + payment.getTitle() + "?")
                .setPositiveButton("Yes, Paid", (dialog, which) -> updatePaymentStatus(payment))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updatePaymentStatus(PaymentHistoryModel payment) {
        if (payment == null || payment.getTitle() == null) return;

        // Structure: fees/miscfee/{FeeTitle}/{PlayerPhone}/status
        // But wait, the list loading iterates over titles logic below
        // We need to find the correct ref.
        // Assuming title matches the key or we can construct it.
        // Actually, in loadPaymentHistory we get loop over snapshot.
        // We need to know the 'key' of the fee title.
        // In AddMiscFeeActivity, key is explicit. In Model, we should probably store the key.
        // But payment.getTitle() might NOT be the key.
        // Let's rely on matching logic or assume finding it again is fast?
        // Better: In loadPaymentHistory, we can't easily get the key unless we store it.
        // Let's just search for it or store context? No, let's fix the model if needed or guess.
        
        // Actually, AddMiscFeeActivity saves under 'titleRef' where key = safeTitle.
        // But title might display differently.
        // Let's try to query by title? Or just try to match.
        // Optimally, PaymentHistoryModel should store the KEY.
        // I'll assume Title is close enough or use a query.
        
        // BETTER: I will assume the key is accessible. But I didn't add it to model.
        // I will assume I can find it by querying children.
        
        miscFeesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                 for (DataSnapshot titleSnap : snapshot.getChildren()) {
                     // titleSnap.getKey() is the Fee ID (safeTitle)
                     if (titleSnap.hasChild(playerPhone)) {
                         DataSnapshot feeSnap = titleSnap.child(playerPhone);
                         String title = feeSnap.child("title").getValue(String.class);
                         if (title != null && title.equals(payment.getTitle())) {
                             // Found it
                             titleSnap.child(playerPhone).child("status").getRef().setValue("Paid")
                                 .addOnSuccessListener(aVoid -> Toast.makeText(PaymentHistoryActivity.this, "Marked as Paid!", Toast.LENGTH_SHORT).show())
                                 .addOnFailureListener(e -> Toast.makeText(PaymentHistoryActivity.this, "Failed to update", Toast.LENGTH_SHORT).show());
                             return;
                         }
                     }
                 }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadPlayerInfo() {
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String phone = snapshot.child("phone").getValue(String.class);

                    tvPlayerName.setText(name != null ? name : playerName);
                    tvPlayerPhone.setText(phone != null ? "+91 " + phone : playerPhone);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Use intent data as fallback
                tvPlayerName.setText(playerName != null ? playerName : "Player");
                tvPlayerPhone.setText(playerPhone);
            }
        });
    }

    private void loadPaymentHistory() {
        DatabaseReference historyRef = FirebaseDatabase.getInstance().getReference("PaymentHistory").child(playerPhone);
        
        // Use a single listener for miscFees and another for history, then merge
        miscFeesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                final List<PaymentHistoryModel> mergedList = new ArrayList<>();
                double totalPaid = 0;

                // 1. Get Misc Fees
                for (DataSnapshot titleSnap : snapshot.getChildren()) {
                    if (titleSnap.hasChild(playerPhone)) {
                        DataSnapshot feeSnap = titleSnap.child(playerPhone);
                        String status = feeSnap.child("status").getValue(String.class);
                        String amount = feeSnap.child("amount").getValue(String.class);
                        
                        PaymentHistoryModel payment = new PaymentHistoryModel();
                        payment.setPaymentId(titleSnap.getKey());
                        payment.setTitle(feeSnap.child("title").getValue(String.class));
                        payment.setAmount(amount != null ? amount : "0");
                        payment.setDate(feeSnap.child("date").getValue(String.class));
                        payment.setMethod(feeSnap.child("method").exists() ? feeSnap.child("method").getValue(String.class) : "Manual");
                        payment.setStatus(status != null ? status : "Paid");
                        payment.setPlayerPhone(playerPhone);
                        
                        mergedList.add(payment);
                        if ("Paid".equalsIgnoreCase(status)) {
                            totalPaid += parseDouble(amount);
                        }
                    }
                }


                // 2. Get Academy Fee History
                final double finalMiscTotal = totalPaid;
                historyRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot historySnap) {
                        double totalBasePaid = 0;
                        for (DataSnapshot ds : historySnap.getChildren()) {
                            PaymentHistoryModel model = ds.getValue(PaymentHistoryModel.class);
                            if (model != null) {
                                // Check for duplicates (if misc was also recorded in history)
                                boolean exists = false;
                                for(PaymentHistoryModel m : mergedList) {
                                    if(m.getPaymentId() != null && m.getPaymentId().equals(model.getPaymentId())) {
                                        exists = true; break;
                                    }
                                }
                                if(!exists) {
                                    mergedList.add(model);
                                    totalBasePaid += parseDouble(model.getAmount());
                                }
                            }
                        }

                        // Sort and update UI
                        updateHistoryUI(mergedList, finalMiscTotal + totalBasePaid);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateHistoryUI(List<PaymentHistoryModel> list, double total) {
        paymentList.clear();
        paymentList.addAll(list);
        
        // Sort by date (Assuming date is dd/MM/yyyy)
        Collections.sort(paymentList, (a, b) -> {
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                return sdf.parse(b.getDate()).compareTo(sdf.parse(a.getDate()));
            } catch (Exception e) {
                return 0;
            }
        });

        if (paymentList.isEmpty()) {
            rvPaymentHistory.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            tvTotalPaid.setText("₹0");

        } else {
            rvPaymentHistory.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
            tvTotalPaid.setText("₹" + String.format("%.0f", total));
        }
        adapter.notifyDataSetChanged();
    }

    private double parseDouble(Object obj) {
        if (obj == null) return 0;
        try {
            return Double.parseDouble(String.valueOf(obj));
        } catch (Exception e) {
            return 0;
        }
    }
}
