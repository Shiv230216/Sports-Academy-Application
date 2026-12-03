package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.ExpenseAdapter;
import com.spark.sportsacademy.Model.ExpenseModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TotalExpensesActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView textTotalExpenseValue, textFromMonth, textToMonth, textUpToMonth;
    private ExtendedFloatingActionButton fabAdd;
    private RecyclerView rvExpenses;
    private ExpenseAdapter expenseAdapter;
    private List<ExpenseModel> expenseList;
    private View layoutFromMonth, layoutToMonth;

    private static final int ADD_EXPENSE_REQUEST = 1002;

    private DatabaseReference expensesRef;
    private String academyId;
    private Calendar calendarFrom = Calendar.getInstance();
    private Calendar calendarTo = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_total_expenses);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // Get academyId
        SharedPreferences prefs = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = prefs.getString("academyId", null);

        // Initialize views
        btnBack = findViewById(R.id.btn_back);
        textTotalExpenseValue = findViewById(R.id.text_total_expense_value);
        textFromMonth = findViewById(R.id.text_from_month);
        textToMonth = findViewById(R.id.text_to_month);
        textUpToMonth = findViewById(R.id.text_up_to_month);
        layoutFromMonth = findViewById(R.id.layout_from_month);
        layoutToMonth = findViewById(R.id.layout_to_month);
        fabAdd = findViewById(R.id.fab_add);
        rvExpenses = findViewById(R.id.rv_earnings);

        // Updated reference
        expensesRef = FirebaseDatabase.getInstance().getReference("fees").child("expenses");

        // Initialize list and adapter
        expenseList = new ArrayList<>();
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        expenseAdapter = new ExpenseAdapter(this, expenseList);
        rvExpenses.setAdapter(expenseAdapter);

        // Default month range = current month
        calendarFrom.set(Calendar.DAY_OF_MONTH, 1);
        calendarTo.set(Calendar.DAY_OF_MONTH, 1);
        updateMonthDisplay();

        // Load current month data
        loadExpensesFromFirebase();

        // Month pickers
        layoutFromMonth.setOnClickListener(v -> showMonthPicker(true));
        layoutToMonth.setOnClickListener(v -> showMonthPicker(false));

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Add expense
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(TotalExpensesActivity.this, AddExpenseActivity.class);
            startActivityForResult(intent, ADD_EXPENSE_REQUEST);
        });
    }

    private void updateMonthDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM yyyy", Locale.getDefault());
        String fromText = sdf.format(calendarFrom.getTime());
        String toText = sdf.format(calendarTo.getTime());

        textFromMonth.setText(fromText);
        textToMonth.setText(toText);

        if (textUpToMonth != null) {
            textUpToMonth.setText("(" + fromText + " - " + toText + ")");
        }
    }

    private void showMonthPicker(boolean isFrom) {
        Calendar current = isFrom ? calendarFrom : calendarTo;
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    if (isFrom) {
                        calendarFrom.set(Calendar.YEAR, year);
                        calendarFrom.set(Calendar.MONTH, month);
                        calendarFrom.set(Calendar.DAY_OF_MONTH, 1);

                        // Ensure 'To' is not before 'From'
                        if (calendarTo.before(calendarFrom)) {
                            calendarTo.setTime(calendarFrom.getTime());
                        }
                    } else {
                        calendarTo.set(Calendar.YEAR, year);
                        calendarTo.set(Calendar.MONTH, month);
                        calendarTo.set(Calendar.DAY_OF_MONTH, 1);

                        // Ensure 'From' is not after 'To'
                        if (calendarFrom.after(calendarTo)) {
                            calendarFrom.setTime(calendarTo.getTime());
                        }
                    }
                    updateMonthDisplay();
                    loadExpensesFromFirebase();
                },
                current.get(Calendar.YEAR),
                current.get(Calendar.MONTH),
                current.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private boolean isMonthInRange(String monthStr) {
        if (monthStr == null || monthStr.isEmpty()) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            Date date = sdf.parse(monthStr);
            Date fromDate = sdf.parse(sdf.format(calendarFrom.getTime()));
            Date toDate = sdf.parse(sdf.format(calendarTo.getTime()));

            return !date.before(fromDate) && !date.after(toDate);
        } catch (Exception e) {
            return false;
        }
    }

    private void loadExpensesFromFirebase() {
        if (academyId == null) return;

        expensesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                expenseList.clear();
                int total = 0;
                for (DataSnapshot data : snapshot.getChildren()) {
                    String accId = data.child("academyId").getValue(String.class);
                    String month = data.child("month").getValue(String.class);

                    if (accId != null && accId.equals(academyId) && isMonthInRange(month)) {
                        ExpenseModel model = data.getValue(ExpenseModel.class);
                        if (model != null) {
                            expenseList.add(model);
                            try {
                                if (model.getAmount() != null) {
                                    String amt = model.getAmount().replaceAll("[^\\d]", "");
                                    if (!amt.isEmpty()) {
                                        total += Integer.parseInt(amt);
                                    }
                                }
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }

                expenseAdapter.notifyDataSetChanged();
                textTotalExpenseValue.setText("₹ " + total);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TotalExpensesActivity.this, "Failed to load: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ADD_EXPENSE_REQUEST && resultCode == RESULT_OK) {
            // Just reload data from Firebase
            loadExpensesFromFirebase();
        }
    }
}
