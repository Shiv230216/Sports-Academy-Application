package com.spark.sportsacademy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class OnboardActivity2 extends AppCompatActivity {



    private Button btnNext2;
    private TextView tvSkip2;
            @Override
            protected void onCreate(Bundle savedInstanceState) {
                super.onCreate(savedInstanceState);
                setContentView(R.layout.activity_onboard2);

                btnNext2 = findViewById(R.id.btnNext2);
                tvSkip2 = findViewById(R.id.tvSkip2);

                // Next -> Go to Onboard3
                btnNext2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(OnboardActivity2.this, OnboardActivity3.class);
                        startActivity(intent);
                        finish();
                    }
                });

                // Skip -> Go to HomeActivity
                tvSkip2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(OnboardActivity2.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });
            }
        }
