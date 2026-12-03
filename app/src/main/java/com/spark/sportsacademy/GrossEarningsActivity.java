package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.SharedPreferences;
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

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.EarningsAdapter;
import com.spark.sportsacademy.Model.EarningModel;
import com.spark.sportsacademy.Model.MiscFeeModel;
import com.spark.sportsacademy.Model.PaymentHistoryModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GrossEarningsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView textTotalEarningValue, textDateRangeLabel;
    private TextView textAcademicTotal, textMiscTotal, textOtherTotal;
    private LinearLayout layoutFromDate, layoutToDate;
    private TextView textFromMonth, textToMonth;
    private TextView textNoTransactions;
    private TabLayout tabLayout;
    private RecyclerView rvEarnings;
    private ExtendedFloatingActionButton fabAdd;
    private ProgressDialog progressDialog;

    // Data lists
    private List<EarningModel> academicList = new ArrayList<>();
    private List<EarningModel> miscList = new ArrayList<>();
    private List<EarningModel> otherList = new ArrayList<>();
    private List<EarningModel> displayList = new ArrayList<>();
    private java.util.Set<String> processedIds = new java.util.HashSet<>();
    private java.util.Set<String> processedSignatures = new java.util.HashSet<>();
    private EarningsAdapter adapter;

    // Filters
    private Calendar fromCal = Calendar.getInstance();
    private Calendar toCal = Calendar.getInstance();
    private SimpleDateFormat monthFormat = new SimpleDateFormat("MMM yyyy", Locale.getDefault());
    
    // Supported Date Formats for Parsing
    private SimpleDateFormat sdfStandard = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat sdfLegacy1 = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
    private SimpleDateFormat sdfLegacy2 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // Firebase
    private DatabaseReference playersRef, earningsRef, miscFeesRef, paymentHistoryRef;
    private String academyId;
    
    private Map<String, String> playerNamesMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gross_earnings);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        SharedPreferences prefs = getSharedPreferences("academy_session", MODE_PRIVATE);
        academyId = prefs.getString("academyId", null);

        if (getIntent().hasExtra("academyId")) {
            String intentId = getIntent().getStringExtra("academyId");
            if (intentId != null && !intentId.isEmpty()) {
                academyId = intentId;
            }
        }

        initViews();
        setupFirebase();
        setupListeners();
        
        // Default to current month
        fromCal.set(Calendar.DAY_OF_MONTH, 1);
        toCal.set(Calendar.DAY_OF_MONTH, toCal.getActualMaximum(Calendar.DAY_OF_MONTH));
        
        updateDateLabels();
        
        if (academyId == null) {
            Toast.makeText(this, "Session Error: Academy ID is missing.", Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        textTotalEarningValue = findViewById(R.id.text_total_earning_value);
        textDateRangeLabel = findViewById(R.id.text_date_range_label);
        
        textAcademicTotal = findViewById(R.id.text_academic_total);
        textMiscTotal = findViewById(R.id.text_misc_total);
        textOtherTotal = findViewById(R.id.text_other_total);
        
        layoutFromDate = findViewById(R.id.layout_from_date);
        layoutToDate = findViewById(R.id.layout_to_date);
        textFromMonth = findViewById(R.id.text_from_month);
        textToMonth = findViewById(R.id.text_to_month);
        
        textNoTransactions = findViewById(R.id.text_no_transactions);
        
        tabLayout = findViewById(R.id.tab_layout);
        rvEarnings = findViewById(R.id.rv_earnings);
        fabAdd = findViewById(R.id.fab_add);
        
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        tabLayout.addTab(tabLayout.newTab().setText("Academic"));
        tabLayout.addTab(tabLayout.newTab().setText("Miscellaneous"));
        tabLayout.addTab(tabLayout.newTab().setText("Others"));

        rvEarnings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EarningsAdapter(this, displayList);
        rvEarnings.setAdapter(adapter);
    }

    private void setupFirebase() {
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        playersRef = db.getReference("Players");
        earningsRef = db.getReference("fees").child("earnings");
        miscFeesRef = db.getReference("fees").child("miscfee");
        paymentHistoryRef = db.getReference("PaymentHistory");
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        layoutFromDate.setOnClickListener(v -> showMonthPicker(true));
        layoutToDate.setOnClickListener(v -> showMonthPicker(false));
        
        fabAdd.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, AddEarningActivity.class);
            if (academyId != null) intent.putExtra("academyId", academyId);
            startActivity(intent);
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                updateListForTab(tab.getPosition());
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void showMonthPicker(boolean isFrom) {
        Calendar target = isFrom ? fromCal : toCal;
        DatePickerDialog pd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            target.set(Calendar.YEAR, year);
            target.set(Calendar.MONTH, month);
            target.set(Calendar.DAY_OF_MONTH, 1);
            
            if (!isFrom) {
                target.set(Calendar.DAY_OF_MONTH, target.getActualMaximum(Calendar.DAY_OF_MONTH));
            }
            
            updateDateLabels();
            loadAllData();
        }, target.get(Calendar.YEAR), target.get(Calendar.MONTH), target.get(Calendar.DAY_OF_MONTH));
        
        pd.show();
    }

    private void updateDateLabels() {
        textFromMonth.setText(monthFormat.format(fromCal.getTime()));
        textToMonth.setText(monthFormat.format(toCal.getTime()));
        
        textDateRangeLabel.setText("Gross Earning (" + 
            monthFormat.format(fromCal.getTime()) + " - " + 
            monthFormat.format(toCal.getTime()) + ")");
    }

    private void loadAllData() {
        if (academyId == null) return;
        
        academicList.clear();
        miscList.clear();
        otherList.clear();
        processedIds.clear();
        processedSignatures.clear();

        // 1. Fetch Players -> 2. Academic -> 3. Misc -> 4. Other
        playersRef.orderByChild("academyId").equalTo(academyId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<String> playerPhones = new ArrayList<>();
                    playerNamesMap.clear();

                    for (DataSnapshot ds : snapshot.getChildren()) {
                        String phone = ds.child("phone").getValue(String.class);
                        String name = ds.child("name").getValue(String.class);
                        if (phone != null) {
                            playerPhones.add(phone);
                            playerNamesMap.put(phone, name != null ? name : "Unknown");
                        }
                    }
                    fetchAcademicFees(playerPhones);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                     fetchOtherEarnings();
                }
            });
    }

    private void fetchAcademicFees(List<String> playerPhones) {
        if (playerPhones.isEmpty()) {
            fetchMiscFees(playerPhones);
            return;
        }

        final int[] completed = {0};
        for (String phone : playerPhones) {
            paymentHistoryRef.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot ps : snapshot.getChildren()) {
                        PaymentHistoryModel pm = ps.getValue(PaymentHistoryModel.class);
                        if (pm != null && isWithinRange(pm.getDate())) {
                            String id = pm.getPaymentId() != null ? pm.getPaymentId() : ps.getKey();
                            
                            // Signature Check (Phone + Amount + Date) to prevent dups
                            String signature = phone + "_" + pm.getAmount() + "_" + pm.getDate();
                            if (processedIds.contains(id) || processedSignatures.contains(signature)) continue;

                            EarningModel model = new EarningModel();
                            model.setId(id);
                            
                            String name = playerNamesMap.get(phone);
                            model.setTitle(name != null ? name : "Student");
                            
                            String subtitle = pm.getTitle() != null ? pm.getTitle() : "Academic Fee";
                            model.setSubtitle(subtitle);
                            model.setAmount("₹ " + pm.getAmount());
                            model.setDate(pm.getDate());
                            model.setStatus("Paid"); 
                            model.setStudentPhone(phone);
                            model.setAcademyId(academyId); 
                            
                            // Keep 'Academic' type so deletion targets PaymentHistory
                            model.setType("Academic"); 

                            // Categorization Logic:
                            // If title indicates Misc (e.g. Uniform, Tournament), separate it to miscList
                            if (isMiscTitle(subtitle)) {
                                miscList.add(model);
                            } else {
                                academicList.add(model);
                            }
                            processedIds.add(id);
                            processedSignatures.add(signature);
                        }
                    }
                    checkDone(playerPhones, ++completed[0]);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    checkDone(playerPhones, ++completed[0]);
                }
            });
        }
    }
    
    private void checkDone(List<String> phones, int count) {
        if (count == phones.size()) {
            fetchMiscFees(phones);
        }
    }

    private void fetchMiscFees(List<String> playerPhones) {
        miscFeesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Snapshot structure: fees/miscfee/{Category}/{Phone}/..
                for (DataSnapshot categoryNode : snapshot.getChildren()) {
                     String categoryKey = categoryNode.getKey(); // e.g. "Uniform"
                     
                     for (DataSnapshot playerFeeNode : categoryNode.getChildren()) {
                         try {
                             String phoneKey = playerFeeNode.getKey();
                             MiscFeeModel mm = playerFeeNode.getValue(MiscFeeModel.class);

                             if (mm != null) {
                                 boolean isMyAcademy = false;
                                 
                                 if (academyId.equals(mm.getAcademyId())) {
                                     isMyAcademy = true; // Primary Check
                                 } else if (mm.getAcademyId() == null && playerPhones.contains(phoneKey)) {
                                     isMyAcademy = true; // Legacy Fallback
                                 }

                                 // Check for both "Paid" and "Completed" statuses
                                 String status = mm.getStatus();
                                 boolean isPaid = "Paid".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status);

                                 if (isMyAcademy && isPaid && isWithinRange(mm.getDate())) {
                                     
                                     // ID Check
                                     String id = mm.getId() != null ? mm.getId() : (categoryKey + "_" + phoneKey); 
                                     if (processedIds.contains(id)) continue;
                                     
                                     // Signature Check
                                     String signature = phoneKey + "_" + mm.getAmount() + "_" + mm.getDate();
                                     if (processedSignatures.contains(signature)) continue;

                                     EarningModel model = new EarningModel();
                                     model.setId(id);
                                     
                                     String name = playerNamesMap.get(phoneKey);
                                     model.setTitle(name != null ? name : "Student: " + phoneKey);
                                     
                                     String subtitle = mm.getTitle() != null ? mm.getTitle() : categoryKey;
                                     model.setSubtitle(subtitle);
                                     model.setAmount("₹ " + mm.getAmount());
                                     model.setDate(mm.getDate());
                                     model.setStatus("Paid");
                                     model.setStudentPhone(phoneKey);
                                     model.setCategory(categoryKey);
                                     model.setAcademyId(academyId);
                                     
                                     // Keep 'Misc' type so deletion targets fees/miscfee
                                     model.setType("Misc");

                                     // Categorization Logic:
                                     // If specifically explicitly purely academic, move to academicList
                                     if (isAcademicTitle(categoryKey) || isAcademicTitle(subtitle)) {
                                         academicList.add(model);
                                     } else {
                                         miscList.add(model);
                                     }

                                     processedIds.add(id);
                                     processedSignatures.add(signature);
                                 }
                             }
                         } catch (Exception e) {
                             e.printStackTrace();
                         }
                     }
                }
                
                fetchOtherEarnings();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                fetchOtherEarnings();
            }
        });
    }

    private void fetchOtherEarnings() {
        // Query strictly this Academy's earnings
        Query query = earningsRef.orderByChild("academyId").equalTo(academyId);
        
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot ds : snapshot.getChildren()) {
                    try {
                         EarningModel em = ds.getValue(EarningModel.class);
                         if (em != null) {
                             String id = em.getId() != null ? em.getId() : ds.getKey();
                             if (processedIds.contains(id)) continue;

                             if (isWithinRange(em.getDate())) {
                                     // Skip "Fee Payment" as it's already fetched from PaymentHistory (Academic/Misc)
                                     // Skip "Expense" as it should only be in fees/expenses
                                     if ("Fee Payment".equalsIgnoreCase(em.getType()) || "Expense".equalsIgnoreCase(em.getType())) {
                                         continue;
                                     }

                                     // Check against processed IDs
                                     if (processedIds.contains(id)) continue;
                                     
                                     // Check against processed Signatures (Phone check here is tricky as 'Other' might not have phone)
                                     // But for the duplicate Misc case, it likely has phone or student info in title? 
                                     // EarningModel often has studentPhone field too if saved properly.
                                     String phone = em.getStudentPhone() != null ? em.getStudentPhone() : "";
                                     
                                     // If phone is missing, maybe extract from title? or just skip phone in signature?
                                     // The duplicate issue is specifically "Misc Fee: feename" vs "feename" for SAME student.
                                     if (!phone.isEmpty()) {
                                         String signature = phone + "_" + em.getAmount() + "_" + em.getDate();
                                         if (processedSignatures.contains(signature)) continue;
                                     }
                                 
                                     if (em.getAmount() != null && !em.getAmount().contains("₹")) {
                                         em.setAmount("₹ " + em.getAmount());
                                     }
                                     em.setType("Other"); 
                                     em.setId(id);
                                     
                                     otherList.add(em);
                                     processedIds.add(id);
                             }
                         }
                    } catch (Exception e) { e.printStackTrace(); }
                }
                
                updateUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                updateUI();
            }
        });
    }
    
    // Helpers to categorise logic
    private boolean isMiscTitle(String title) {
        if (title == null) return false;
        String lower = title.toLowerCase();
        return lower.contains("uniform") || lower.contains("kit") || 
               lower.contains("tournament") || lower.contains("transport") || 
               lower.contains("misc") || lower.contains("fine") ||
               lower.contains("registration") || lower.contains("book") ||
               lower.contains("id card") || lower.contains("stationery");
    }

    private boolean isAcademicTitle(String title) {
        if (title == null) return false;
        String lower = title.toLowerCase();
        return lower.contains("academic") || lower.contains("monthly") || lower.contains("tuition") || lower.contains("admission");
    }

    private boolean isWithinRange(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return false;
        Date d = parseDate(dateStr);
        if (d == null) return false;
        
        return !d.before(getStartOfDay(fromCal)) && !d.after(getEndOfDay(toCal));
    }
    
    private Date parseDate(String dateStr) {
        try { return sdfStandard.parse(dateStr); } catch (ParseException e) {}
        try { return sdfLegacy1.parse(dateStr); } catch (ParseException e) {}
        try { return sdfLegacy2.parse(dateStr); } catch (ParseException e) {}
        return null;
    }
    
    private Date getStartOfDay(Calendar cal) {
        Calendar c = (Calendar) cal.clone();
        c.set(Calendar.HOUR_OF_DAY, 0); 
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }
    
    private Date getEndOfDay(Calendar cal) {
        Calendar c = (Calendar) cal.clone();
        c.set(Calendar.HOUR_OF_DAY, 23); 
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTime();
    }

    private void updateUI() {
        // Sorting
        Comparator<EarningModel> comparator = (o1, o2) -> {
            Date d1 = parseDate(o1.getDate());
            Date d2 = parseDate(o2.getDate());
            if (d1 == null || d2 == null) return 0;
            return d2.compareTo(d1);
        };
        
        try {
            Collections.sort(academicList, comparator);
            Collections.sort(miscList, comparator);
            Collections.sort(otherList, comparator);
        } catch (Exception e) {}

        // Calculate Totals
        double totalAcademic = calculateTotal(academicList);
        double totalMisc = calculateTotal(miscList);
        double totalOther = calculateTotal(otherList);
        double grandTotal = totalAcademic + totalMisc + totalOther;
        
        textTotalEarningValue.setText("₹ " + formatAmount(grandTotal));
        textAcademicTotal.setText("₹ " + formatAmount(totalAcademic));
        textMiscTotal.setText("₹ " + formatAmount(totalMisc));
        textOtherTotal.setText("₹ " + formatAmount(totalOther));
        
        updateListForTab(tabLayout.getSelectedTabPosition());
    }
    
    private double calculateTotal(List<EarningModel> list) {
        double sum = 0;
        for (EarningModel m : list) {
            try {
                if (m.getAmount() != null) {
                    // Remove currency, spaces, commas, etc
                    String amt = m.getAmount().replaceAll("[^\\d.]", "");
                    if (!amt.isEmpty()) {
                        // Handle multiple dots if present (e.g. 1.200.50 -> 1200.50)
                        if (amt.indexOf('.') != amt.lastIndexOf('.')) {
                             // Simple heuristic: Remove all but last dot? Or just fail safely.
                             // Let's iterate
                             sum += Double.parseDouble(amt);
                        } else {
                             sum += Double.parseDouble(amt);
                        }
                    }
                }
            } catch (Exception e) {}
        }
        return sum;
    }
    
    private String formatAmount(double amount) {
        return String.valueOf((int) amount); 
    }

    private void updateListForTab(int tabIndex) {
        displayList.clear();
        switch (tabIndex) {
            case 0: displayList.addAll(academicList); break;
            case 1: displayList.addAll(miscList); break;
            case 2: displayList.addAll(otherList); break;
        }
        
        adapter.notifyDataSetChanged();
        
        if (displayList.isEmpty()) {
             textNoTransactions.setVisibility(View.VISIBLE);
             rvEarnings.setVisibility(View.GONE);
        } else {
             textNoTransactions.setVisibility(View.GONE);
             rvEarnings.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (academyId != null) loadAllData();
    }
}
