package com.spark.sportsacademy;

import com.spark.sportsacademy.R;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import java.util.HashMap;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Model.MiscFeeModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlayerDetailsActivity extends AppCompatActivity {

    private static final String TAG = "PlayerDetailsActivity";

    private TextView toolbarTitle, tvToolbarAge, tvToolbarStatus, attendanceText, statusText;
    private TextView tvPaidFees, tvRemainingFees, tvFromDate, tvToDate;
    private ImageView toolbarProfileImage;
    private LinearLayout backButtonLayout;
    private ProgressBar attendanceProgressBar;
    private LinearLayout performanceLayout;
    private LinearLayout miscFeesContainer;
    private Switch statusSwitch;
    private View statusDot;
    private MaterialButton btnAddMiscFee, paymentHistoryButton, btnPayCashBase, btnDownloadTC;
    private ImageView btnWhatsAppReminder;
    private String academyId;
    private String feeDueDate = "N/A";
    private String guardianPhone = "";

    private DatabaseReference playerRef;
    private DatabaseReference studentAttendanceRef;
    private DatabaseReference miscFeesRef;
    private String playerPhone; // Firebase key
    private String playerName;
    private double currentPaid = 0, currentRemaining = 0, currentTotal = 0;
    private double totalMiscPending = 0;
    private List<MiscFeeModel> playerFees = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_details);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // Get player phone (Firebase key)
        playerPhone = getIntent().getStringExtra("playerPhone");

        if (playerPhone == null || playerPhone.isEmpty()) {
            Toast.makeText(this, "Player phone not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Firebase reference
        playerRef = FirebaseDatabase.getInstance().getReference("Players").child(playerPhone);
        studentAttendanceRef = FirebaseDatabase.getInstance().getReference("StudentAttendance");
        miscFeesRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");

        // Initialize views
        initViews();

        // Load player data
        loadPlayerData();
        
        // Load misc fees
        loadMiscFees();

        // Listeners
        setupListeners();
    }

    private void initViews() {
        toolbarTitle = findViewById(R.id.toolbar_title);
        tvToolbarAge = findViewById(R.id.tvToolbarAge);
        tvToolbarStatus = findViewById(R.id.tvToolbarStatus);
        attendanceText = findViewById(R.id.attendanceText);
        toolbarProfileImage = findViewById(R.id.toolbarProfileImage);
        attendanceProgressBar = findViewById(R.id.attendanceProgressBar);
        performanceLayout = findViewById(R.id.performanceLayout);
        miscFeesContainer = findViewById(R.id.misc_fees_container);
        backButtonLayout = findViewById(R.id.back_button_layout);
        statusText = findViewById(R.id.statusText);
        statusSwitch = findViewById(R.id.statusSwitch);
        statusDot = findViewById(R.id.statusDot);
        tvPaidFees = findViewById(R.id.tvPaidFees);
        tvRemainingFees = findViewById(R.id.tvRemainingFees);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        
        btnAddMiscFee = findViewById(R.id.btnAddMiscFee);
        paymentHistoryButton = findViewById(R.id.paymentHistoryButton);
        btnPayCashBase = findViewById(R.id.btnPayCashBase);
        btnDownloadTC = findViewById(R.id.btnDownloadTC);
        btnWhatsAppReminder = findViewById(R.id.btnWhatsAppReminder);
    }

    private void setupListeners() {
        // Back button
        backButtonLayout.setOnClickListener(v -> finish());

        // Switch listener
        statusSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateStatusUI(isChecked);
            updateStatusInFirebase(isChecked);
        });
        
        // Add Misc Fee Button
        btnAddMiscFee.setOnClickListener(v -> {
            Intent intent = new Intent(PlayerDetailsActivity.this, AddMiscFeeActivity.class);
            // Optionally pass player phone if AddMiscFeeActivity supported specific player selection
            startActivity(intent);
        });

        // History Button
        paymentHistoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(PlayerDetailsActivity.this, PaymentHistoryActivity.class);
            intent.putExtra("playerPhone", playerPhone);
            intent.putExtra("playerName", toolbarTitle.getText().toString());
            startActivity(intent);
        });

        // Pay Cash for Academy Base Fee
        btnPayCashBase.setOnClickListener(v -> showCashPaymentDialog("Academy Base Fee", currentRemaining, true, confirmedAmount -> {
            processAcademyCashPayment(confirmedAmount);
        }));

        // Download T&C Form
        btnDownloadTC.setOnClickListener(v -> downloadSignedForm());

        // WhatsApp Reminder
        btnWhatsAppReminder.setOnClickListener(v -> sendWhatsAppReminder());
    }

    private void loadPlayerData() {
        playerRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(PlayerDetailsActivity.this, "Player not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String name = snapshot.child("name").getValue(String.class);
                playerName = name;
                String dob = snapshot.child("dob").getValue(String.class);
                String profileUrl = snapshot.child("profileUrl").getValue(String.class);
                
                currentPaid = parseDouble(snapshot.child("paidFees").getValue());
                currentRemaining = parseDouble(snapshot.child("remainingFees").getValue());
                currentTotal = parseDouble(snapshot.child("totalFees").getValue());
                academyId = snapshot.child("academyId").getValue(String.class);
                
                String fromDate = snapshot.child("fromDate").getValue(String.class);
                String toDate = snapshot.child("toDate").getValue(String.class);
                
                tvFromDate.setText(fromDate != null ? fromDate : "N/A");
                tvToDate.setText(toDate != null ? toDate : "N/A");
                feeDueDate = snapshot.child("feeDueDate").getValue(String.class);
                if (feeDueDate == null) feeDueDate = "N/A";
                
                Object gPhone = snapshot.child("guardianPhone").getValue();
                guardianPhone = gPhone != null ? String.valueOf(gPhone) : "";

                // Get active status (boolean)
                Boolean isActive = snapshot.child("active").getValue(Boolean.class);
                if (isActive == null) isActive = false;

                toolbarTitle.setText(name != null ? name : "N/A");
                
                // Load profile image into toolbar
                if (profileUrl != null && !profileUrl.isEmpty()) {
                    Glide.with(PlayerDetailsActivity.this)
                            .load(profileUrl)
                            .placeholder(R.drawable.ic_player)
                            .circleCrop()
                            .into(toolbarProfileImage);
                } else {
                    toolbarProfileImage.setImageResource(R.drawable.ic_player);
                }
                
                // Calculate and set age in toolbar
                if (dob != null && !dob.isEmpty()) {
                    tvToolbarAge.setText("Age: " + calculateAge(dob));
                } else {
                    tvToolbarAge.setText("Age: N/A");
                }
                
                tvPaidFees.setText("₹" + (int)currentPaid);
                tvRemainingFees.setText("₹" + (int)currentRemaining);

                // Set switch and status UI
                statusSwitch.setChecked(isActive);
                updateStatusUI(isActive);

                // Attendance calculation
                calculateAttendancePercentage();

                // Load performance
                loadPerformance(snapshot.child("performance"));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PlayerDetailsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMiscFees() {
        miscFeesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                miscFeesContainer.removeAllViews();
                playerFees.clear();
                totalMiscPending = 0;

                // Structure: fees/miscfee/{FeeTitle}/{PlayerPhone}/...
                for (DataSnapshot titleSnap : snapshot.getChildren()) {
                    if (titleSnap.hasChild(playerPhone)) {
                         DataSnapshot feeSnap = titleSnap.child(playerPhone);
                         MiscFeeModel fee = feeSnap.getValue(MiscFeeModel.class);
                         if (fee != null) {
                             fee.setKey(titleSnap.getKey()); // Store key for payment reference
                             playerFees.add(fee);
                             if (!"Paid".equalsIgnoreCase(fee.getStatus())) {
                                 totalMiscPending += parseDouble(fee.getAmount());
                             }
                         }
                    }
                }

                if (playerFees.isEmpty()) {
                    TextView noFee = new TextView(PlayerDetailsActivity.this);
                    noFee.setText("No miscellaneous fees.");
                    noFee.setTextColor(Color.parseColor("#9CA3AF"));
                    noFee.setTextSize(14f);
                    miscFeesContainer.addView(noFee);
                } else {
                    for (MiscFeeModel fee : playerFees) {
                        addFeeView(fee);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Ignore
            }
        });
    }

    private void addFeeView(MiscFeeModel fee) {
        // Building view programmatically
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 16);
        row.setLayoutParams(params);
        row.setGravity(Gravity.CENTER_VERTICAL);
        
        // Fee Title/Date Container
        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textContainer.setLayoutParams(textParams);

        TextView title = new TextView(this);
        title.setText(fee.getTitle());
        title.setTextColor(Color.parseColor("#E2E8F0"));
        title.setTextSize(14f);
        
        TextView date = new TextView(this);
        date.setText(fee.getDate() + (fee.getStatus() != null ? " (" + fee.getStatus() + ")" : ""));
        date.setTextColor(Color.parseColor("#94A3B8"));
        date.setTextSize(12f);

        textContainer.addView(title);
        textContainer.addView(date);

        // Amount and Status Action
        LinearLayout actionContainer = new LinearLayout(this);
        actionContainer.setOrientation(LinearLayout.VERTICAL);
        actionContainer.setGravity(Gravity.END);

        TextView amount = new TextView(this);
        amount.setText("₹" + fee.getAmount());
        amount.setTextColor(Color.WHITE);
        amount.setTextSize(14f);
        amount.setTypeface(null, android.graphics.Typeface.BOLD);
        actionContainer.addView(amount);

        if (!"Paid".equalsIgnoreCase(fee.getStatus())) {
            MaterialButton btnCash = new MaterialButton(this);
            btnCash.setText("Record Cash");
            btnCash.setAllCaps(false);
            btnCash.setTextSize(10f);
            btnCash.setPadding(30, 0, 30, 0);
            btnCash.setTextColor(Color.WHITE);
            btnCash.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#10B981")));
            btnCash.setCornerRadius((int)(8 * getResources().getDisplayMetrics().density));
            
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                (int)(34 * getResources().getDisplayMetrics().density));
            btnCash.setLayoutParams(btnParams);

            btnCash.setOnClickListener(v -> {
                showCashPaymentDialog("Misc Fee: " + fee.getTitle(), parseDouble(fee.getAmount()), false, confirmedAmount -> {
                    recordMiscCashPayment(fee, confirmedAmount);
                });
            });
            actionContainer.addView(btnCash);
        } else {
            TextView method = new TextView(this);
            method.setText(fee.getMethod() != null ? "Method: " + fee.getMethod() : "Status: Paid");
            method.setTextColor(Color.parseColor("#10B981"));
            method.setTextSize(10);
            actionContainer.addView(method);
        }

        row.addView(textContainer);
        row.addView(actionContainer);

        miscFeesContainer.addView(row);
    }

    private interface CashDialogCallback {
        void onConfirmed(double amount);
    }

    private void showCashPaymentDialog(String title, double maxAmount, boolean isAmountEditable, CashDialogCallback callback) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_cash_payment, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvSubtitle = dialogView.findViewById(R.id.tvDialogSubtitle);
        TextView tvMaxAmount = dialogView.findViewById(R.id.tvDialogMaxAmount);
        EditText etAmount = dialogView.findViewById(R.id.etCashAmount);
        View btnFull = dialogView.findViewById(R.id.btnPayFull);
        View btnCancel = dialogView.findViewById(R.id.btnCancelDialog);
        View btnConfirm = dialogView.findViewById(R.id.btnConfirmCash);

        tvSubtitle.setText(title);
        tvMaxAmount.setText(String.format("₹%.0f", maxAmount));
        etAmount.setText(String.valueOf((int)maxAmount));
        
        // Handle Editability for Misc Fees
        if (!isAmountEditable) {
            etAmount.setEnabled(false);
            etAmount.setAlpha(0.7f);
            btnFull.setVisibility(View.GONE);
        }

        btnFull.setOnClickListener(v -> etAmount.setText(String.valueOf((int)maxAmount)));
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnConfirm.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (!amountStr.isEmpty()) {
                double amount = Double.parseDouble(amountStr);
                if (amount > 0 && amount <= maxAmount) {
                    // Safety Confirmation
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Payment")
                            .setMessage("Are you sure you want to record ₹" + (int)amount + " as received in CASH for " + title + "?")
                            .setPositiveButton("Yes, Record", (d, w) -> {
                                callback.onConfirmed(amount);
                                dialog.dismiss();
                            })
                            .setNegativeButton("No", null)
                            .show();
                } else {
                    Toast.makeText(this, "Amount exceeds pending dues", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }



    private void processAcademyCashPayment(double amount) {
        double newPaid = currentPaid + amount;
        double newRemaining = currentTotal - newPaid;

        Map<String, Object> update = new HashMap<>();
        update.put("paidFees", newRemaining <= 0 ? (int)currentTotal : (int)newPaid);
        update.put("remainingFees", newRemaining <= 0 ? 0 : (int)newRemaining);

        playerRef.updateChildren(update).addOnSuccessListener(unused -> {
            recordInHistoryAndEarnings("Academy Fee Payment", String.valueOf((int)amount), "Cash");
            Toast.makeText(this, "Cash Payment Recorded!", Toast.LENGTH_SHORT).show();
        });
    }

    private void recordMiscCashPayment(MiscFeeModel fee, double confirmedAmount) {
        DatabaseReference specificMiscRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee").child(fee.getKey()).child(playerPhone);

        Map<String, Object> miscUpdate = new HashMap<>();
        miscUpdate.put("status", "Paid");
        miscUpdate.put("method", "Cash");

        specificMiscRef.updateChildren(miscUpdate).addOnSuccessListener(unused -> {
            recordInHistoryAndEarnings("Misc Fee: " + fee.getTitle(), String.valueOf((int)confirmedAmount), "Cash");
            Toast.makeText(this, "Misc Fee Paid (Cash)!", Toast.LENGTH_SHORT).show();
        });
    }

    private void processTotalMiscPayment(double amount) {
        // Method no longer used as we focus on particular fees
    }



    private void recordInHistoryAndEarnings(String title, String amount, String method) {
        DatabaseReference historyRef = FirebaseDatabase.getInstance().getReference("PaymentHistory").child(playerPhone);
        DatabaseReference earningsRef = FirebaseDatabase.getInstance().getReference("fees").child("earnings");

        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        String month = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        long timestampMillis = System.currentTimeMillis();
        String timestamp = String.valueOf(timestampMillis);

        // 1. History
        Map<String, Object> history = new HashMap<>();
        history.put("paymentId", "CASH_" + timestamp);
        history.put("title", title);
        history.put("amount", amount);
        history.put("date", date);
        history.put("status", "Paid");
        history.put("method", method);
        history.put("timestamp", timestamp);
        history.put("playerPhone", playerPhone);
        historyRef.child(timestamp).setValue(history);

        // 2. Earnings
        String earningId = "FEE_" + playerPhone + "_" + timestamp;
        Map<String, Object> earningData = new HashMap<>();
        earningData.put("id", earningId);
        earningData.put("title", title + " (" + playerName + ")");
        earningData.put("subtitle", "Collected by Admin (" + method + ")");
        earningData.put("amount", amount);
        earningData.put("description", "Manual Fee Recording");
        earningData.put("date", date);
        earningData.put("month", month);
        earningData.put("status", "Completed");
        earningData.put("type", "Fee Payment");
        earningData.put("timestamp", timestamp);
        earningsRef.child(earningId).setValue(earningData);
    }

    private double parseDouble(Object obj) {
        if (obj == null) return 0;
        try {
            return Double.parseDouble(String.valueOf(obj));
        } catch (Exception e) {
            return 0;
        }
    }


    private void calculateAttendancePercentage() {
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);

        String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String monthMMM = monthAbbreviations[currentMonth];
        String year = String.valueOf(currentYear);

        studentAttendanceRef.child(playerPhone)
                .child(year)
                .child(monthMMM)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalDays = 0;
                        int presentDays = 0;
                        int holidayDays = 0;

                        for (DataSnapshot daySnapshot : snapshot.getChildren()) {
                            String status = daySnapshot.getValue(String.class);
                            if (status != null) {
                                totalDays++;
                                if ("Present".equals(status)) {
                                    presentDays++;
                                } else if ("Holiday".equals(status)) {
                                    holidayDays++;
                                }
                            }
                        }

                        int workingDays = totalDays - holidayDays;
                        int attendancePercentage = 0;
                        if (workingDays > 0) {
                            attendancePercentage = (int) ((presentDays * 100.0) / workingDays);
                        }

                        attendanceText.setText(attendancePercentage + "% this month");
                        attendanceProgressBar.setProgress(attendancePercentage);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to load attendance: " + error.getMessage());
                    }
                });
    }

    private int calculateAge(String dob) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date birthDate = sdf.parse(dob);
            Calendar birth = Calendar.getInstance();
            birth.setTime(birthDate);
            Calendar today = Calendar.getInstance();
            
            int age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
            if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }
            return age;
        } catch (ParseException e) {
            return 0;
        }
    }

    private void updateStatusUI(boolean isActive) {
        String status = isActive ? "Active" : "Inactive";
        tvToolbarStatus.setText(status);
        statusText.setText(status + " Status");
        
        if (isActive) {
            statusDot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#10B981")));
        } else {
            statusDot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#EF4444")));
        }
    }

    private void updateStatusInFirebase(boolean isActive) {
        playerRef.child("active").setValue(isActive).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPerformance(DataSnapshot performanceSnap) {
        performanceLayout.removeAllViews();

        if (!performanceSnap.exists()) {
            TextView noData = new TextView(this);
            noData.setText("No performance metrics available.");
            noData.setTextColor(Color.GRAY);
            noData.setGravity(Gravity.CENTER);
            noData.setPadding(0, 20, 0, 20);
            performanceLayout.addView(noData);
            return;
        }

        int count = 0;
        LinearLayout currentRow = null;

        for (DataSnapshot field : performanceSnap.getChildren()) {
            String key = field.getKey();
            Object valObj = field.getValue();
            String value = valObj != null ? String.valueOf(valObj) : "0";
            if (key == null) continue;

            // Create a new row for every 3 items
            if (count % 3 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setWeightSum(3);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                currentRow.setLayoutParams(rowParams);
                performanceLayout.addView(currentRow);
            }

            CardView cardView = new CardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            cardParams.setMargins(6, 6, 6, 6);
            cardView.setLayoutParams(cardParams);
            cardView.setRadius(12f);
            cardView.setCardElevation(2f);
            cardView.setCardBackgroundColor(Color.parseColor("#F9FAFB"));

            LinearLayout innerLayout = new LinearLayout(this);
            innerLayout.setOrientation(LinearLayout.VERTICAL);
            innerLayout.setPadding(8, 16, 8, 16);
            innerLayout.setGravity(Gravity.CENTER);

            TextView title = new TextView(this);
            title.setText(capitalizeFirstLetter(key));
            title.setTextColor(Color.parseColor("#6B7280"));
            title.setTextSize(11f);
            title.setGravity(Gravity.CENTER);

            TextView valueView = new TextView(this);
            valueView.setText(value);
            valueView.setTextSize(18f);
            valueView.setTextColor(Color.parseColor("#111827"));
            valueView.setTypeface(null, android.graphics.Typeface.BOLD);
            valueView.setGravity(Gravity.CENTER);
            valueView.setPadding(0, 4, 0, 0);

            innerLayout.addView(title);
            innerLayout.addView(valueView);
            cardView.addView(innerLayout);

            if (currentRow != null) {
                currentRow.addView(cardView);
            }
            count++;
        }
    }

    private String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void downloadSignedForm() {
        if (academyId == null || academyId.isEmpty()) {
            Toast.makeText(this, "Academy ID not found for this player", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference formsRef = FirebaseDatabase.getInstance().getReference("SignedForms")
                .child(academyId).child(playerPhone);

        formsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(PlayerDetailsActivity.this, "No signed T&C form found for this student", Toast.LENGTH_LONG).show();
                    return;
                }

                String sName = snapshot.child("studentName").getValue(String.class);
                String pName = snapshot.child("parentName").getValue(String.class);
                String phone = snapshot.child("studentPhone").getValue(String.class);
                String signatureStr = snapshot.child("signature").getValue(String.class);

                android.graphics.Bitmap signBitmap = null;
                if (signatureStr != null && signatureStr.startsWith("data:image")) {
                    try {
                        String base64Data = signatureStr.substring(signatureStr.indexOf(",") + 1);
                        byte[] decodedString = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT);
                        signBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    } catch (Exception e) {
                        Log.e(TAG, "Signature decode failed", e);
                    }
                }

                com.spark.sportsacademy.Helper.TCFormGenerator.generateTCForm(
                        PlayerDetailsActivity.this,
                        sName,
                        pName,
                        phone,
                        signBitmap
                );
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PlayerDetailsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void sendWhatsAppReminder() {
        if (playerPhone == null || playerPhone.isEmpty()) return;

        String message = "Hello " + playerName + ",\n\nThis is a reminder regarding your academy fees. The last date for payment is " + feeDueDate + ". Please ensure the payment is made on time.\n\nThank you!";
        
        // Use guardian phone if available, otherwise use player phone
        String targetPhone = (guardianPhone != null && !guardianPhone.isEmpty()) ? guardianPhone : playerPhone;
        
        // Ensure targetPhone has country code (assuming 91 for India if 10 digits)
        if (targetPhone.length() == 10) {
            targetPhone = "91" + targetPhone;
        }

        try {
            String url = "https://api.whatsapp.com/send?phone=" + targetPhone + "&text=" + java.net.URLEncoder.encode(message, "UTF-8");
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(android.net.Uri.parse(url));
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp not installed or error occurred", Toast.LENGTH_SHORT).show();
        }
    }
}
