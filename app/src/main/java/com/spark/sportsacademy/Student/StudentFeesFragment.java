package com.spark.sportsacademy.Student;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.PaymentHistoryAdapter;
import com.spark.sportsacademy.Model.MiscFeeModel;
import com.spark.sportsacademy.Model.PaymentHistoryModel;
import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StudentFeesFragment extends Fragment {

    private TextView tvTotalPending, tvBaseRemaining, tvMiscRemaining;
    private TextView tvPlayerName, tvPlayerPhone, tvTotalPaidSummary;
    private RecyclerView rvPaymentHistory;

    private List<PaymentHistoryModel> paymentHistoryList;
    private PaymentHistoryAdapter historyAdapter;

    private String studentPhone, studentName;
    private double currentBaseRemaining = 0;
    private double currentMiscPending = 0;
    private double currentBasePaid = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_fees, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Views (Unified Dashboard)
        tvTotalPending = view.findViewById(R.id.tvTotalPending);
        tvBaseRemaining = view.findViewById(R.id.tvBaseRemaining);
        tvMiscRemaining = view.findViewById(R.id.tvMiscRemaining);
        
        tvPlayerName = view.findViewById(R.id.tv_player_name);
        tvPlayerPhone = view.findViewById(R.id.tv_player_phone);
        tvTotalPaidSummary = view.findViewById(R.id.tv_total_paid_count);
        
        rvPaymentHistory = view.findViewById(R.id.rvPaymentHistory);

        // Setup RecyclerView
        paymentHistoryList = new ArrayList<>();
        historyAdapter = new com.spark.sportsacademy.Adapter.PaymentHistoryAdapter(requireContext(), paymentHistoryList);
        rvPaymentHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPaymentHistory.setAdapter(historyAdapter);

        // Timeline interaction
        historyAdapter.setOnPaymentClickListener((payment, position) -> {
            if ("Paid".equalsIgnoreCase(payment.getStatus())) {
                com.spark.sportsacademy.Helper.ReceiptGenerator.generateReceipt(requireContext(), payment, studentName, studentPhone);
            } else if ("Pending".equalsIgnoreCase(payment.getStatus())) {
                Toast.makeText(requireContext(), "Outstanding dues for: " + payment.getTitle(), Toast.LENGTH_SHORT).show();
            }
        });

        // Session Data
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        studentPhone = sp.getString("userId", null);
        studentName = sp.getString("name", "Student");

        if (studentPhone != null) {
            tvPlayerName.setText(studentName);
            tvPlayerPhone.setText("+91 " + studentPhone);
            loadFeeOverview();
        }
    }

    private void loadFeeOverview() {
        // 1. Load Base Fees (Registration/Annual)
        DatabaseReference playersRef = FirebaseDatabase.getInstance().getReference("Players");
        playersRef.child(studentPhone).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentBaseRemaining = parseDouble(snapshot.child("remainingFees").getValue());
                    currentBasePaid = parseDouble(snapshot.child("paidFees").getValue());
                    updateDashboardUI();
                    // Load other data after base is ready
                    loadPaymentData();
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadPaymentData() {
        DatabaseReference miscRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");
        DatabaseReference historyRef = FirebaseDatabase.getInstance().getReference("PaymentHistory").child(studentPhone);

        miscRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                final List<PaymentHistoryModel> allMiscEntries = new ArrayList<>();
                currentMiscPending = 0;
                double miscTotalPaidValue = 0;

                for (DataSnapshot titleSnap : snapshot.getChildren()) {
                    if (titleSnap.hasChild(studentPhone)) {
                        DataSnapshot studentFeeSnap = titleSnap.child(studentPhone);
                        String status = studentFeeSnap.child("status").getValue(String.class);
                        MiscFeeModel misc = studentFeeSnap.getValue(MiscFeeModel.class);
                        
                        if (misc != null) {
                            PaymentHistoryModel model = new PaymentHistoryModel();
                            model.setPaymentId(titleSnap.getKey());
                            model.setTitle(misc.getTitle());
                            model.setAmount(misc.getAmount());
                            model.setDate(misc.getDate());
                            model.setStatus(status != null ? status : "Paid");
                            model.setMethod(studentFeeSnap.child("method").exists() ? studentFeeSnap.child("method").getValue(String.class) : "Manual");
                            model.setPlayerPhone(studentPhone);

                            allMiscEntries.add(model);
                            
                            if (!"Paid".equalsIgnoreCase(status)) {
                                currentMiscPending += parseDouble(misc.getAmount());
                            } else {
                                miscTotalPaidValue += parseDouble(misc.getAmount());
                            }
                        }
                    }
                }

                final double finalMiscPaid = miscTotalPaidValue;
                historyRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot historySnap) {
                        List<PaymentHistoryModel> mergedList = new ArrayList<>();
                        Set<String> processedFingerprints = new HashSet<>();
                        // We use currentBasePaid for the summary, not the list sum
                        
                        // 1. Process History First (Academy Fee Records + Online)
                        for (DataSnapshot ds : historySnap.getChildren()) {
                            PaymentHistoryModel model = ds.getValue(PaymentHistoryModel.class);
                            if (model != null) {
                                mergedList.add(model);
                                processedFingerprints.add(getFingerprint(model.getAmount(), model.getDate()));
                            }
                        }

                        // 2. Add Misc Fees (Only if not already covered by History)
                        for (PaymentHistoryModel misc : allMiscEntries) {
                            if (!"Paid".equalsIgnoreCase(misc.getStatus())) {
                                mergedList.add(misc);
                            } else {
                                String fingerprint = getFingerprint(misc.getAmount(), misc.getDate());
                                if (!processedFingerprints.contains(fingerprint)) {
                                    mergedList.add(misc);
                                    processedFingerprints.add(fingerprint);
                                }
                            }
                        }

                        // Update Total Paid Summary: Actual Base Paid + Paid Misc Subtotal
                        tvTotalPaidSummary.setText(String.format("₹%.0f", currentBasePaid + finalMiscPaid));

                        Collections.sort(mergedList, (a, b) -> {
                            try {
                                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                                return sdf.parse(b.getDate()).compareTo(sdf.parse(a.getDate()));
                            } catch (Exception e) { return 0; }
                        });

                        paymentHistoryList.clear();
                        paymentHistoryList.addAll(mergedList);
                        historyAdapter.notifyDataSetChanged();
                        updateDashboardUI();
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private String getFingerprint(String amount, String date) {
        if (amount == null) amount = "0";
        if (date == null) date = "";
        double amtVal = 0;
        try { amtVal = Double.parseDouble(amount); } catch (Exception e) {}
        String nAmount = String.format("%.0f", amtVal);
        String nDate = date.trim().split(" ")[0]; 
        return nAmount + "_" + nDate;
    }

    private void updateDashboardUI() {
        tvTotalPending.setText(String.format("₹%.0f", currentBaseRemaining + currentMiscPending));
        tvBaseRemaining.setText(String.format("₹%.0f", currentBaseRemaining));
        tvMiscRemaining.setText(String.format("₹%.0f", currentMiscPending));
    }

    private double parseDouble(Object obj) {
        if (obj == null) return 0;
        try { return Double.parseDouble(String.valueOf(obj)); } catch (Exception e) { return 0; }
    }
}
