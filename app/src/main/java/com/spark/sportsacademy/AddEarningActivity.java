package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddEarningActivity extends AppCompatActivity {

    private EditText earningTitle, amountText, description, dateText;
    private ImageView arrowBack;
    private MaterialButton cancelButton, submitButton;
    private DatabaseReference earningsRef;
    private Calendar calendar = Calendar.getInstance();
    private String academyId;
    private boolean isEditMode = false;
    private String earningId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_earning);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E);
        }

        // Get academyId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = prefs.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupFirebase();
        initViews();
        setupListeners();

        // Check if we're in edit mode
        if (getIntent().hasExtra("id")) {
            isEditMode = true;
            earningId = getIntent().getStringExtra("id");
            
            // Set title and button text for edit mode
            submitButton.setText("Update");
            
            // Load existing data
            loadEarningData();
        } else {
            // Set title and button text for add mode
            submitButton.setText("Save");
            updateDateDisplay();
        }
    }

    private void initViews() {
        earningTitle = findViewById(R.id.earning_title);
        amountText = findViewById(R.id.amount_text);
        description = findViewById(R.id.description);
        dateText = findViewById(R.id.date_text);
        arrowBack = findViewById(R.id.arrow_back);
        cancelButton = findViewById(R.id.cancel_button);
        submitButton = findViewById(R.id.submit_button);
    }

    private void setupFirebase() {
        // New reference: fees/earnings
        earningsRef = FirebaseDatabase.getInstance().getReference("fees").child("earnings");
    }

    private void setupListeners() {
        arrowBack.setOnClickListener(v -> finish());
        cancelButton.setOnClickListener(v -> finish());

        dateText.setOnClickListener(v -> showDatePicker());

        submitButton.setOnClickListener(v -> saveEarning());
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        dateText.setText(sdf.format(calendar.getTime()));
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateDisplay();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadEarningData() {
        // Correct path for loading: fees/earnings/{id}
        earningsRef.child(earningId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Populate the form with existing data
                    earningTitle.setText(snapshot.child("title").getValue(String.class));
                    amountText.setText(snapshot.child("amount").getValue(String.class));
                    description.setText(snapshot.child("description").getValue(String.class));
                    
                    // Parse and set the date
                    String dateStr = snapshot.child("date").getValue(String.class);
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        java.util.Date date = sdf.parse(dateStr);
                        if (date != null) {
                            calendar.setTime(date);
                            updateDateDisplay();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AddEarningActivity.this, "Failed to load earning data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveEarning() {
        String title = earningTitle.getText().toString().trim();
        String amount = amountText.getText().toString().trim();
        String desc = description.getText().toString().trim();
        String date = dateText.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(title)) {
            earningTitle.setError("Required");
            earningTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(amount)) {
            amountText.setError("Required");
            amountText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get month in yyyy-MM format
        String month = String.format(Locale.getDefault(), "%04d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1);

        long timestamp = System.currentTimeMillis();

        // Use existing ID for update, or generate new one for add
        String safeTitle = isEditMode ? earningId : 
            title.replaceAll("[.#$\\[\\]]", "").trim() + "_" + timestamp;

        // Create earning data map
        Map<String, Object> earningData = new HashMap<>();
        if (!isEditMode) { // Only set these for new records
            earningData.put("id", safeTitle);
            earningData.put("timestamp", timestamp);
            earningData.put("academyId", academyId);
            earningData.put("type", "Earning");
        }
        
        // Common fields (updated for both add and edit)
        earningData.put("title", title);
        earningData.put("subtitle", desc.isEmpty() ? "No description" : desc);
        earningData.put("amount", amount);
        earningData.put("description", desc);
        earningData.put("date", date);
        earningData.put("month", month);
        earningData.put("status", "Completed");

        // Show progress
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(isEditMode ? "Updating..." : "Saving...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Save to Firebase (using updateChildren to preserve other fields if needed, or setValue for full overwrite)
        // Here setValue is safer as we construct the full object we want to persist mostly.
        // But for update we should be careful not to wipe 'id' or 'academyId' if we didn't put them back in map.
        // I put isEditMode check above to only add ID/AcademyId on create.
        // Actually, if we use setValue, we MUST include ALL fields we want to keep.
        // So let's make sure we include them.
        
        if (isEditMode) {
             // For update, we might want to just update specific fields or ensure we carry over keys.
             // Since we don't fetch 'type' or 'timestamp' to put them back in map, let's use UPDATE.
             earningsRef.child(safeTitle).updateChildren(earningData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddEarningActivity.this, "Earning Updated Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddEarningActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        } else {
             // For new, setValue is fine
             earningsRef.child(safeTitle).setValue(earningData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddEarningActivity.this, "Earning Added Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddEarningActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        }
    }
}
