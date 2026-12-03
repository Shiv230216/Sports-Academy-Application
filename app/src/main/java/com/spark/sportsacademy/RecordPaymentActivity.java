package com.spark.sportsacademy; // change to your package name

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import java.util.Calendar;

public class RecordPaymentActivity extends AppCompatActivity {

    EditText etPaymentAmount, etPaymentDate, etTransactionId, etReceiptNumber;
    ImageView btnBack, ivDatePicker;
    MaterialButton btnOnline, btnCash, btnCancel, btnConfirm;
    LinearLayout layoutOnlineDetails;
    CardView layoutCashDetails;
    Spinner spinnerStaff;
    CheckBox cbSendConfirmation, cbAutoReceipt, cbLateFee;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_payment); // match your XML filename

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // Initialize views
        btnBack = findViewById(R.id.btnBack);
        etPaymentAmount = findViewById(R.id.etPaymentAmount);
        etPaymentDate = findViewById(R.id.etPaymentDate);
        ivDatePicker = findViewById(R.id.ivDatePicker);
        btnOnline = findViewById(R.id.btnOnline);
        btnCash = findViewById(R.id.btnCash);
        layoutOnlineDetails = findViewById(R.id.layoutOnlineDetails);
        layoutCashDetails = findViewById(R.id.layoutCashDetails);
        etTransactionId = findViewById(R.id.etTransactionId);
        etReceiptNumber = findViewById(R.id.etReceiptNumber);
        spinnerStaff = findViewById(R.id.spinnerStaff);
        cbSendConfirmation = findViewById(R.id.cbSendConfirmation);
        cbAutoReceipt = findViewById(R.id.cbAutoReceipt);
        cbLateFee = findViewById(R.id.cbLateFee);
        btnCancel = findViewById(R.id.btnCancel);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Back button
        btnBack.setOnClickListener(v -> onBackPressed());

        // Spinner options
        String[] staffMembers = {"Select Staff", "Amit", "Priya", "Suresh", "Neha"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, staffMembers);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStaff.setAdapter(adapter);

        // Date picker
        View.OnClickListener dateClickListener = v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(
                    RecordPaymentActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) ->
                            etPaymentDate.setText(selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear),
                    year, month, day);
            datePicker.show();
        };
        ivDatePicker.setOnClickListener(dateClickListener);
        etPaymentDate.setOnClickListener(dateClickListener);

        // Toggle payment method
        btnOnline.setOnClickListener(v -> {
            layoutOnlineDetails.setVisibility(View.VISIBLE);
            layoutCashDetails.setVisibility(View.GONE);
            btnOnline.setBackgroundTintList(getColorStateList(R.color.colorPrimary));
            btnCash.setBackgroundTintList(getColorStateList(R.color.light_gray));
        });

        btnCash.setOnClickListener(v -> {
            layoutCashDetails.setVisibility(View.VISIBLE);
            layoutOnlineDetails.setVisibility(View.GONE);
            btnCash.setBackgroundTintList(getColorStateList(R.color.green_200));
            btnOnline.setBackgroundTintList(getColorStateList(R.color.light_gray));
        });

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());

        // Confirm button
        btnConfirm.setOnClickListener(v -> {
            String amount = etPaymentAmount.getText().toString().trim();
            String date = etPaymentDate.getText().toString().trim();
            boolean isOnline = layoutOnlineDetails.getVisibility() == View.VISIBLE;

            if (amount.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isOnline) {
                String txnId = etTransactionId.getText().toString().trim();
                if (txnId.isEmpty()) {
                    Toast.makeText(this, "Enter Transaction ID", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                String receipt = etReceiptNumber.getText().toString().trim();
                if (receipt.isEmpty()) {
                    Toast.makeText(this, "Enter Receipt Number", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            Toast.makeText(this, "Payment recorded successfully ✅", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}
