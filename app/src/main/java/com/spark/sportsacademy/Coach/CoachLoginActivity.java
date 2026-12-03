package com.spark.sportsacademy.Coach;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.onesignal.OneSignal;
import com.spark.sportsacademy.R;

public class CoachLoginActivity extends AppCompatActivity {

    private EditText etUserId, etPassword;
    private Button btnSignIn;
    private TextView tvForgotPassword;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coach_login);

        // Initialize Firebase Auth & Database reference
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("academyApp").child("users");

        // Initialize UI
        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnSignIn.setOnClickListener(v -> loginCoach());

        tvForgotPassword.setOnClickListener(v -> sendPasswordReset());
    }

    private void loginCoach() {
        String email = etUserId.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Authenticate using Firebase Auth
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(CoachLoginActivity.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = mAuth.getCurrentUser();
                            if (firebaseUser != null) {
                                checkUserRole(firebaseUser.getUid());
                            }
                        } else {
                            Toast.makeText(CoachLoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void checkUserRole(String uid) {
        usersRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Ensure UI updates run on Main Thread
                runOnUiThread(() -> {
                    if (snapshot.exists()) {
                        String role = snapshot.child("role").getValue(String.class);

                        if ("coach".equalsIgnoreCase(role)) {
                            // OneSignal Tagging
                            try {
                                OneSignal.login(uid);
                                OneSignal.getUser().addTag("role", "staff");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            // Save academyId to SharedPreferences
                            String academyId = snapshot.child("academyId").getValue(String.class);
                            if (academyId != null) {
                                getSharedPreferences("academy_session", MODE_PRIVATE)
                                        .edit()
                                        .putString("academyId", academyId)
                                        .putString("role", "coach")
                                        .putString("userId", uid)
                                        .apply();
                            }

                            Toast.makeText(CoachLoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(CoachLoginActivity.this, CoachDashboardActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(CoachLoginActivity.this, "Access denied! Not a Coach account", Toast.LENGTH_SHORT).show();
                            mAuth.signOut();
                        }
                    } else {
                        Toast.makeText(CoachLoginActivity.this, "User record not found in database", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                runOnUiThread(() -> Toast.makeText(CoachLoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void sendPasswordReset() {
        String email = etUserId.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter your email to reset password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Password reset link sent to email.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to send reset link. Try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
