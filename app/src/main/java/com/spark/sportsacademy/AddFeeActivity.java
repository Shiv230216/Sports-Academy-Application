package com.spark.sportsacademy;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddFeeActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView screenTitle;
    private EditText etFeeTitle, etFeeDescription, etSearchPlayer;
    private TextView tvFeeAmount, tvDueDate;
    private Button btnAddFee;
    private LinearLayout dueDateLayout; // Fixed type

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_fee);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // Initialize views
        btnBack = findViewById(R.id.btn_back);
        screenTitle = findViewById(R.id.screen_title);
        etFeeTitle = findViewById(R.id.et_fee_title);
        etFeeDescription = findViewById(R.id.et_fee_description);
        tvFeeAmount = findViewById(R.id.et_fee_amount);
        tvDueDate = findViewById(R.id.tv_due_date);
        btnAddFee = findViewById(R.id.btn_add_fee);
        etSearchPlayer = findViewById(R.id.et_search_player);
        dueDateLayout = findViewById(R.id.layout_due_date); // Fixed

        // Back button click
        btnBack.setOnClickListener(v -> finish());

        // Due date click → open DatePicker
        dueDateLayout.setOnClickListener(v -> openDatePicker());

        // Add Fee button click
        btnAddFee.setOnClickListener(v -> addFee());
    }

    // Open date picker dialog
    private void openDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedMonth += 1; // Months are 0-indexed
                    String formattedDate = String.format("%02d/%02d/%04d", selectedMonth, selectedDay, selectedYear);
                    tvDueDate.setText(formattedDate);
                },
                year, month, day
        );
        datePicker.show();
    }

    // Validate and add fee
    private void addFee() {
        String feeTitle = etFeeTitle.getText().toString().trim();
        String feeAmount = tvFeeAmount.getText().toString().trim();
        String feeDescription = etFeeDescription.getText().toString().trim();
        String dueDate = tvDueDate.getText().toString().trim();

        if (TextUtils.isEmpty(feeTitle)) {
            Toast.makeText(this, "Please enter fee title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(feeAmount) || feeAmount.equals("0")) {
            Toast.makeText(this, "Please enter fee amount", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(dueDate)) {
            Toast.makeText(this, "Please select due date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fee added successfully (here you can save to database)
        Toast.makeText(this, "Fee Added Successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
