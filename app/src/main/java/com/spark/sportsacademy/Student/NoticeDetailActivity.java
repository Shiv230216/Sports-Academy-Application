package com.spark.sportsacademy.Student;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.spark.sportsacademy.R;

public class NoticeDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvDate, tvDesc;
    private ImageView imgDetail;
    private MaterialCardView cardImage;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice_detail);

        // Sync Status Bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black to match header
        }
        // Ensure light status bar icons for dark background
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(0); // Remove light mode flag for dark status bar
        }

        // Initialize views
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvDate = findViewById(R.id.tvDetailDate);
        tvDesc = findViewById(R.id.tvDetailDesc);
        imgDetail = findViewById(R.id.imgDetail);
        cardImage = findViewById(R.id.cardImage);
        btnBack = findViewById(R.id.btnBack);

        // Get data from intent
        String title = getIntent().getStringExtra("title");
        String date = getIntent().getStringExtra("date");
        String desc = getIntent().getStringExtra("description");
        String imageUrl = getIntent().getStringExtra("imageUrl");

        // Set data to views
        tvTitle.setText(title != null ? title : "No Title");
        tvDate.setText(date != null ? date : "");
        tvDesc.setText(desc != null ? desc : "No Description");

        if (imageUrl != null && !imageUrl.isEmpty()) {
            cardImage.setVisibility(View.VISIBLE);
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.logoo)
                    .error(R.drawable.ic_announcement)
                    .into(imgDetail);
        } else {
            cardImage.setVisibility(View.GONE);
        }

        // Click listeners
        findViewById(R.id.back_button_layout).setOnClickListener(v -> finish());
        btnBack.setOnClickListener(v -> finish());
    }
}
