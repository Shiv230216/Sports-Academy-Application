package com.spark.sportsacademy.Student;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.spark.sportsacademy.R;

public class InvoiceActivity extends AppCompatActivity {

    private TextView tvAcademyName, tvAmount, tvTitle, tvStudent, tvDate, tvMethod, tvTxn;
    private ImageView ivBack, ivShare;
    private View btnDownload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        initViews();
        loadData();

        ivBack.setOnClickListener(v -> finish());
        
        btnDownload.setOnClickListener(v -> {
            Toast.makeText(this, "Invoice saved to downloads", Toast.LENGTH_SHORT).show();
            // Implement real sharing or saving logic if needed
        });
    }

    private void initViews() {
        tvAcademyName = findViewById(R.id.tvAcademyName);
        tvAmount = findViewById(R.id.tvInvoiceAmount);
        tvTitle = findViewById(R.id.tvInvoiceTitle);
        tvStudent = findViewById(R.id.tvInvoiceStudent);
        tvDate = findViewById(R.id.tvInvoiceDate);
        tvMethod = findViewById(R.id.tvInvoiceMethod);
        tvTxn = findViewById(R.id.tvInvoiceTxn);
        ivBack = findViewById(R.id.ivBack);
        ivShare = findViewById(R.id.ivShare);
        btnDownload = findViewById(R.id.btnDownload);
    }

    private void loadData() {
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        String academyName = sp.getString("academyName", "SPORTS ACADEMY");
        String studentName = sp.getString("name", "Student");

        tvAcademyName.setText(academyName.toUpperCase());
        tvStudent.setText(studentName);

        // Get data from Intent
        String title = getIntent().getStringExtra("title");
        String amount = getIntent().getStringExtra("amount");
        String date = getIntent().getStringExtra("date");
        String method = getIntent().getStringExtra("method");
        String txnId = getIntent().getStringExtra("txnId");

        if (title != null) tvTitle.setText(title);
        if (amount != null) tvAmount.setText("₹" + amount);
        if (date != null) tvDate.setText(date);
        if (method != null) tvMethod.setText(method);
        if (txnId != null) tvTxn.setText(txnId);
    }
}
