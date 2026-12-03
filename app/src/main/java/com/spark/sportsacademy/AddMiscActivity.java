package com.spark.sportsacademy;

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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddMiscActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etFeeTitle, etFeeAmount, etFeeDescription;
    private TextView tvDate;
    private LinearLayout layoutDate;
    private Button btnAddMisc;
    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_misc);

        initViews();
        setupListeners();
        updateDateDisplay();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        etFeeTitle = findViewById(R.id.et_fee_title);
        etFeeAmount = findViewById(R.id.et_fee_amount);
        etFeeDescription = findViewById(R.id.et_fee_description);
        tvDate = findViewById(R.id.tv_date);
        layoutDate = findViewById(R.id.layout_date);
        btnAddMisc = findViewById(R.id.btn_add_misc);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        layoutDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateDisplay();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnAddMisc.setOnClickListener(v -> saveMiscFee());
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        tvDate.setText(sdf.format(calendar.getTime()));
    }

    private void saveMiscFee() {
        String title = etFeeTitle.getText().toString().trim();
        String amount = etFeeAmount.getText().toString().trim();
        String description = etFeeDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etFeeTitle.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(amount)) {
            etFeeAmount.setError("Required");
            return;
        }

        // Logic to save to Firebase would go here
        
        Toast.makeText(this, "Miscellaneous Fee Added Successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
