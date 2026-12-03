package com.spark.sportsacademy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
public class OnboardActivity3 extends AppCompatActivity {

        private Button btnGetStarted;
        private TextView tvSkip3;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_onboard3);

            btnGetStarted = findViewById(R.id.btnGetStarted);
            tvSkip3 = findViewById(R.id.tvSkip3);

            // When user clicks "Get Started" or "Skip"
            View.OnClickListener goHome = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(OnboardActivity3.this, HomeActivity.class);
                    startActivity(intent);
                    finish(); // Close onboarding flow
                }
            };

            btnGetStarted.setOnClickListener(goHome);
            tvSkip3.setOnClickListener(goHome);
        }
    }
