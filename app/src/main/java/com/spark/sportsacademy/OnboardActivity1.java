package com.spark.sportsacademy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class OnboardActivity1 extends AppCompatActivity {


        private Button btnNext1;
        private TextView tvSkip1;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_onboard1);

            btnNext1 = findViewById(R.id.btnNext1);
            tvSkip1 = findViewById(R.id.tvSkip1);

            // When user clicks "Next"
            btnNext1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(OnboardActivity1.this, OnboardActivity2.class);
                    startActivity(intent);
                    finish(); // optional: finish this screen

                }
            });

            // When user clicks "Skip"
            tvSkip1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(OnboardActivity1.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                }
            });
        }
    }
