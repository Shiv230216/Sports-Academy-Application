package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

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

public class AddExpenseActivity extends AppCompatActivity {

    private EditText expenseTitle, amountText, description, dateText;
    private ImageView arrowBack;
    private MaterialButton cancelButton, submitButton;

    private DatabaseReference expensesRef;
    private Calendar calendar = Calendar.getInstance();
    private String academyId;
    private boolean isEditMode = false;
    private String expenseId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E);
        }

        // Get academyId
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
        
        // Check edit mode
        if (getIntent().hasExtra("id")) {
             isEditMode = true;
             expenseId = getIntent().getStringExtra("id");
             submitButton.setText("Update");
             loadExpenseData();
        } else {
             submitButton.setText("Save");
             updateDateDisplay();
        }
    }

    private void initViews() {
        expenseTitle = findViewById(R.id.expense_title);
        amountText = findViewById(R.id.amount_text);
        description = findViewById(R.id.description);
        dateText = findViewById(R.id.date_text);
        arrowBack = findViewById(R.id.arrow_back);
        cancelButton = findViewById(R.id.cancel_button);
        submitButton = findViewById(R.id.submit_button);
    }

    private void setupFirebase() {
         // Matching "fees/earnings" pattern -> "fees/expenses"
        expensesRef = FirebaseDatabase.getInstance().getReference("fees").child("expenses");
    }

    private void setupListeners() {
        arrowBack.setOnClickListener(v -> finish());
        cancelButton.setOnClickListener(v -> finish());

        dateText.setOnClickListener(v -> showDatePicker());

        submitButton.setOnClickListener(v -> saveExpense());
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        dateText.setText(sdf.format(calendar.getTime()));
    }
    
    private void loadExpenseData() {
        expensesRef.child(expenseId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    expenseTitle.setText(snapshot.child("title").getValue(String.class));
                    amountText.setText(snapshot.child("amount").getValue(String.class));
                    description.setText(snapshot.child("description").getValue(String.class));
                    
                     String dateStr = snapshot.child("date").getValue(String.class);
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        java.util.Date date = sdf.parse(dateStr);
                        if (date != null) {
                            calendar.setTime(date);
                            updateDateDisplay();
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
            @Override
            public void onCancelled(DatabaseError error) { }
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateDisplay();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveExpense() {
        String title = expenseTitle.getText().toString().trim();
        String amount = amountText.getText().toString().trim();
        String desc = description.getText().toString().trim();
        String date = dateText.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            expenseTitle.setError("Required");
            expenseTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(amount)) {
            amountText.setError("Required");
            amountText.requestFocus();
            return;
        }

        // Generate ID
        long timestamp = System.currentTimeMillis();
        String safeTitle = isEditMode ? expenseId : title.replaceAll("[.#$\\[\\]]", "").trim();
        
        // Month for partitioning/filtering
        String month = String.format(Locale.getDefault(), "%04d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1);

        Map<String, Object> expenseData = new HashMap<>();
        if (!isEditMode) {
             expenseData.put("id", safeTitle);
             expenseData.put("academyId", academyId);
             expenseData.put("timestamp", timestamp);
        }
        expenseData.put("category", "Expense");
        expenseData.put("title", title);
        expenseData.put("amount", amount);
        expenseData.put("description", desc);
        expenseData.put("date", date);
        expenseData.put("month", month);
        expenseData.put("status", "Paid");

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(isEditMode ? "Updating Expense..." : "Saving Expense...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        if (isEditMode) {
             expensesRef.child(safeTitle).updateChildren(expenseData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddExpenseActivity.this, "Expense Updated", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddExpenseActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        } else {
             expensesRef.child(safeTitle).setValue(expenseData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddExpenseActivity.this, "Expense Added", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddExpenseActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        }
    }
}
