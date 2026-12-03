package com.spark.sportsacademy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText editCurrentPassword, editNewPassword, editConfirmPassword;
    private Button buttonSavePassword;
    private TextView textForgotPassword;
    private ImageView ivToolbarBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // Set status bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        // Initialize views

        editCurrentPassword = findViewById(R.id.edit_current_password);
        editNewPassword = findViewById(R.id.edit_new_password);
        editConfirmPassword = findViewById(R.id.edit_confirm_password);
        buttonSavePassword = findViewById(R.id.button_save_password);
        textForgotPassword = findViewById(R.id.text_forgot_password);
        ivToolbarBack = findViewById(R.id.iv_toolbar_back);

        // Toolbar back button
        ivToolbarBack.setOnClickListener(v -> finish());

        // Save password button
        buttonSavePassword.setOnClickListener(v -> {
            String current = editCurrentPassword.getText().toString().trim();
            String newPass = editNewPassword.getText().toString().trim();
            String confirm = editConfirmPassword.getText().toString().trim();

            if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPass.length() < 8) {
                Toast.makeText(this, "New password must be at least 8 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirm)) {
                Toast.makeText(this, "New password and confirm password do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "✅ Password changed successfully!", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Forgot Password click
        textForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(ChangePasswordActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }
}
