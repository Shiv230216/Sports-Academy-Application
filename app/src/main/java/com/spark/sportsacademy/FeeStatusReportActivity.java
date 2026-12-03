package com.spark.sportsacademy;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.FeeStatusReportAdapter;
import com.spark.sportsacademy.Model.FeeReportModel;
import com.spark.sportsacademy.Model.PlayerModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FeeStatusReportActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView screenTitle, textMonth, textStatusLabel, textCount;
    private SearchView searchView;
    private RecyclerView rvReport;
    
    private FeeStatusReportAdapter adapter;
    private List<FeeReportModel> reportList = new ArrayList<>();
    private Map<String, PlayerModel> playerMap = new HashMap<>();
    
    private String academyId, selectedMonth, filterStatus;
    private DatabaseReference rootRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fee_status_report);

        // Set status bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        academyId = getIntent().getStringExtra("academyId");
        selectedMonth = getIntent().getStringExtra("selectedMonth");
        filterStatus = getIntent().getStringExtra("filterStatus");

        if (academyId == null || selectedMonth == null || filterStatus == null) {
            Toast.makeText(this, "Missing parameters", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        loadData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        screenTitle = findViewById(R.id.screen_title);
        textMonth = findViewById(R.id.text_report_month);
        textStatusLabel = findViewById(R.id.text_report_status_label);
        textCount = findViewById(R.id.text_student_count);
        searchView = findViewById(R.id.search_view);
        rvReport = findViewById(R.id.rv_fee_report);

        btnBack.setOnClickListener(v -> finish());
        
        // Format month for display
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
            textMonth.setText(displayFormat.format(dbFormat.parse(selectedMonth)));
        } catch (Exception e) {
            textMonth.setText(selectedMonth);
        }

        textStatusLabel.setText(filterStatus.equalsIgnoreCase("Paid") ? "Paid Students" : "Unpaid Students");
        
        // Style SearchView for better visibility
        styleSearchView();
        
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });
    }

    private void styleSearchView() {
        // Get the SearchView's EditText
        int searchEditTextId = androidx.appcompat.R.id.search_src_text;
        android.widget.EditText searchEditText = searchView.findViewById(searchEditTextId);
        
        if (searchEditText != null) {
            searchEditText.setTextColor(getResources().getColor(android.R.color.black));
            searchEditText.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
            searchEditText.setTextSize(16);
            searchEditText.setPadding(8, 8, 8, 8);
        }
        
        // Style the search icon
        android.widget.ImageView searchIcon = searchView.findViewById(androidx.appcompat.R.id.search_mag_icon);
        if (searchIcon != null) {
            searchIcon.setColorFilter(getResources().getColor(android.R.color.darker_gray));
        }
        
        // Style the close icon
        android.widget.ImageView closeIcon = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        if (closeIcon != null) {
            closeIcon.setColorFilter(getResources().getColor(android.R.color.darker_gray));
        }
    }

    private void setupRecyclerView() {
        rvReport.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FeeStatusReportAdapter(this, reportList);
        rvReport.setAdapter(adapter);
    }

    private void loadData() {
        rootRef = FirebaseDatabase.getInstance().getReference();
        
        // 1. Load Players to get names and session dates
        rootRef.child("Players").orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        playerMap.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                             PlayerModel p = ds.getValue(PlayerModel.class);
                             if (p != null) {
                                 playerMap.put(p.getPhone(), p);
                             }
                        }
                        fetchFees();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void fetchFees() {
        rootRef.child("fees").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reportList.clear();
                Map<String, FeeReportModel> consolidatedMap = new java.util.LinkedHashMap<>();
                
                // 1. Process miscfee
                DataSnapshot miscSnap = snapshot.child("miscfee");
                for (DataSnapshot titleSnap : miscSnap.getChildren()) {
                    for (DataSnapshot playerFeeSnap : titleSnap.getChildren()) {
                        String accId = playerFeeSnap.child("academyId").getValue(String.class);
                        String month = playerFeeSnap.child("month").getValue(String.class);
                        String status = playerFeeSnap.child("status").getValue(String.class);
                        String phone = playerFeeSnap.child("playerPhone").getValue(String.class);

                        if (academyId.equals(accId) && selectedMonth.equals(month)) {
                            if (isStatusMatch(status)) {
                                consolidateItem(consolidatedMap, playerFeeSnap, phone);
                            }
                        }
                    }
                }

                // 2. Process earnings
                DataSnapshot earnSnap = snapshot.child("earnings");
                for (DataSnapshot earnItem : earnSnap.getChildren()) {
                    String accId = earnItem.child("academyId").getValue(String.class);
                    String month = earnItem.child("month").getValue(String.class);
                    String status = earnItem.child("status").getValue(String.class);
                    String phone = earnItem.child("playerPhone").getValue(String.class);
                    if (phone == null) phone = earnItem.child("studentPhone").getValue(String.class);

                    if (academyId.equals(accId) && selectedMonth.equals(month) && phone != null) {
                        if (isStatusMatch(status)) {
                            consolidateItem(consolidatedMap, earnItem, phone);
                        }
                    }
                }

                // 3. Fallback for Pending: Show students with only Academic Balance
                if (filterStatus.equalsIgnoreCase("Pending")) {
                    for (Map.Entry<String, PlayerModel> entry : playerMap.entrySet()) {
                        String phone = entry.getKey();
                        PlayerModel p = entry.getValue();

                        if (!consolidatedMap.containsKey(phone)) {
                            try {
                                String remStr = p.getRemainingFees().replaceAll("[^\\d]", "");
                                int remaining = remStr.isEmpty() ? 0 : Integer.parseInt(remStr);

                                if (remaining > 0) {
                                    FeeReportModel model = createBaseModel(p, phone);
                                    model.setFeeTitle("Academic Fee (Balance)");
                                    model.setAmount(String.valueOf(remaining));
                                    model.setStatus("Pending");
                                    model.setDate(p.getRegistrationDate() != null ? p.getRegistrationDate() : "N/A");
                                    model.setMonth(selectedMonth);
                                    consolidatedMap.put(phone, model);
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                }
                
                reportList.addAll(consolidatedMap.values());
                adapter.updateList(reportList);
                textCount.setText(String.valueOf(reportList.size()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private boolean isStatusMatch(String status) {
        if (filterStatus.equalsIgnoreCase("Paid")) {
            return "Paid".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status);
        } else {
            return "Pending".equalsIgnoreCase(status);
        }
    }

    private void consolidateItem(Map<String, FeeReportModel> map, DataSnapshot snap, String phone) {
        PlayerModel p = playerMap.get(phone);
        if (p == null) return;

        String title = snap.child("title").getValue(String.class);
        String rawAmount = snap.child("amount").getValue(String.class);
        String amountStr = (rawAmount != null) ? rawAmount.replaceAll("[^\\d]", "") : "0";
        int amount = amountStr.isEmpty() ? 0 : Integer.parseInt(amountStr);

        if (map.containsKey(phone)) {
            FeeReportModel existing = map.get(phone);
            // Append the new fee with its amount to the title for breakdown
            existing.setFeeTitle(existing.getFeeTitle() + " + " + title + " (₹" + amount + ")");
            try {
                int existingAmt = Integer.parseInt(existing.getAmount());
                existing.setAmount(String.valueOf(existingAmt + amount));
            } catch (Exception ignored) {}
        } else {
            FeeReportModel model = createBaseModel(p, phone);
            // Show the first fee with its amount
            model.setFeeTitle(title + " (₹" + amount + ")");
            model.setAmount(String.valueOf(amount));
            model.setStatus(snap.child("status").getValue(String.class));
            model.setDate(snap.child("date").getValue(String.class));
            model.setMonth(snap.child("month").getValue(String.class));
            map.put(phone, model);
        }
    }

    private FeeReportModel createBaseModel(PlayerModel p, String phone) {
        FeeReportModel model = new FeeReportModel();
        model.setPlayerPhone(phone);
        model.setPlayerName(p.getName());
        model.setProfileUrl(p.getProfileUrl());
        model.setFromDate(p.getFromDate() != null ? p.getFromDate() : "N/A");
        model.setToDate(p.getToDate() != null ? p.getToDate() : "N/A");
        model.setDueDate(p.getFeeDueDate() != null ? p.getFeeDueDate() : "N/A");
        model.setAcademyId(academyId);
        model.setTotalRemaining(p.getRemainingFees());
        return model;
    }
}
