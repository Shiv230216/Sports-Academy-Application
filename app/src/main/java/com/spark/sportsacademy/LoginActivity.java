package com.spark.sportsacademy;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.onesignal.OneSignal;
import com.spark.sportsacademy.Coach.CoachDashboardActivity;
import com.spark.sportsacademy.Helper.TCFormGenerator;
import com.spark.sportsacademy.utils.SignatureView;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import android.graphics.Bitmap;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPhone;
    private Button btnLogin;
    private TextView tvSignUp, tvError;
    private SharedPreferences sp;
    private CheckBox cbTerms;
    private SignatureView signatureView;
    private TextView btnClearSign, tvSelectedRoleTitle, btnBackToRole;
    private LinearLayout layoutTerms, layoutRoleSelection;
    private androidx.cardview.widget.CardView layoutLoginForm;
    private MaterialCardView cardAdmin, cardCoach, cardStudent;
    private String currentRole = "student";
    private Bitmap tempSignatureBitmap;
    private String tempStudentName, tempGuardianName;

    private DatabaseReference usersRef, trainersRef, academiesRef;

    // Allowed phone numbers that can see the Sign Up link
    private final Set<String> allowedSignUpPhones = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Status bar color - warm ivory to match background
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFFF5F0EB); // Warm ivory background
        }
        // Dark status bar icons for light background
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            );
        }

        // Initialize allowed phones (add your test numbers here)
        allowedSignUpPhones.add("7058779785");
        allowedSignUpPhones.add("7057586005");
        allowedSignUpPhones.add("9923923492");

        etEmail = findViewById(R.id.etUserId);
        etPhone = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);
        tvError = findViewById(R.id.tvError);
        cbTerms = findViewById(R.id.cbTerms);
        signatureView = findViewById(R.id.signatureView);
        btnClearSign = findViewById(R.id.btnClearSign);
        layoutTerms = findViewById(R.id.layoutTerms);

        layoutRoleSelection = findViewById(R.id.layoutRoleSelection);
        layoutLoginForm = findViewById(R.id.layoutLoginForm);
        cardAdmin = findViewById(R.id.cardAdmin);
        cardCoach = findViewById(R.id.cardCoach);
        cardStudent = findViewById(R.id.cardStudent);
        tvSelectedRoleTitle = findViewById(R.id.tvSelectedRoleTitle);
        btnBackToRole = findViewById(R.id.btnBackToRole);

        FirebaseDatabase db = FirebaseDatabase.getInstance();
        usersRef = db.getReference("Users");
        trainersRef = db.getReference("Trainers");
        academiesRef = db.getReference("academies");

        // Role selection listeners
        cardAdmin.setOnClickListener(v -> selectRole("admin"));
        cardCoach.setOnClickListener(v -> selectRole("coach"));
        cardStudent.setOnClickListener(v -> selectRole("student"));

        btnBackToRole.setOnClickListener(v -> {
            layoutLoginForm.setVisibility(View.GONE);
            layoutRoleSelection.setVisibility(View.VISIBLE);
        });

        sp = getSharedPreferences("academy_session", MODE_PRIVATE);

        // Initially hide sign up (will be shown dynamically)
        tvSignUp.setVisibility(View.GONE);
        if (tvError != null) tvError.setVisibility(View.GONE);

        checkIfAlreadyLoggedIn();

        btnClearSign.setOnClickListener(v -> signatureView.clear());

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class))
        );

        // Dynamically show/hide Sign Up link based on entered phone number
        etPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String phone = s.toString().trim();
                if (allowedSignUpPhones.contains(phone)) {
                    tvSignUp.setVisibility(View.VISIBLE);
                } else {
                    tvSignUp.setVisibility(View.GONE);
                }
            }
        });
    }

    private void checkIfAlreadyLoggedIn() {
        String academyId = sp.getString("academy_id", null);
        String role = sp.getString("role", null);
        String userId = sp.getString("userId", null);

        if (academyId != null && role != null && userId != null) {
            syncOneSignal(userId, role, academyId);
            openDashboard(academyId, role);
        }
    }

    private void selectRole(String role) {
        this.currentRole = role;
        layoutRoleSelection.setVisibility(View.GONE);
        layoutLoginForm.setVisibility(View.VISIBLE);

        if ("student".equals(role)) {
            tvSelectedRoleTitle.setText("Student Login");
            layoutTerms.setVisibility(View.VISIBLE);
        } else if ("coach".equals(role)) {
            tvSelectedRoleTitle.setText("Coach Login");
            layoutTerms.setVisibility(View.GONE);
        } else {
            tvSelectedRoleTitle.setText("Admin Login");
            layoutTerms.setVisibility(View.GONE);
        }

        // Re-evaluate sign-up visibility when role changes (in case phone already entered)
        String currentPhone = etPhone.getText().toString().trim();
        if (allowedSignUpPhones.contains(currentPhone)) {
            tvSignUp.setVisibility(View.VISIBLE);
        } else {
            tvSignUp.setVisibility(View.GONE);
        }
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Required");
            return;
        }

        if (phone.length() != 10 || !phone.matches("\\d+")) {
            etPhone.setError("Enter valid 10-digit phone");
            return;
        }

        if ("student".equals(currentRole)) {
            if (!cbTerms.isChecked()) {
                Toast.makeText(this, "Please accept Terms and Conditions to login", Toast.LENGTH_SHORT).show();
                return;
            }
            if (signatureView.isEmpty()) {
                Toast.makeText(this, "Please provide your digital signature", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        hideError();

        if ("admin".equals(currentRole)) {
            checkUserNode(email, phone);
            Log.d("TEST", "App Started");
        } else if ("coach".equals(currentRole)) {
            checkTrainerNode(email, phone);
        } else {
            checkPlayerNode(email, phone);
        }
    }


    private void checkUserNode(String email, String phone) {
        usersRef.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String dbEmail = String.valueOf(snapshot.child("email").getValue());
                    String dbAcademyId = String.valueOf(snapshot.child("academyId").getValue());
                    String role = String.valueOf(snapshot.child("role").getValue());

                    if (email.equalsIgnoreCase(dbEmail)) {
                        String name = String.valueOf(snapshot.child("name").getValue());
                        saveSessionAndOpenDashboard(
                                dbAcademyId,
                                phone,
                                email,
                                phone,
                                role != null ? role : "user",
                                name,
                                name
                        );
                        return;
                    }
                }
                checkTrainerNode(email, phone);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast(error.getMessage());
            }
        });
    }

    private boolean validatePlayer(DataSnapshot ds, String inputEmail, String inputPhone) {
        String dbPhone = String.valueOf(ds.child("phone").getValue());
        String dbGuardianPhone = String.valueOf(ds.child("guardianPhone").getValue());

        String dbEmail = String.valueOf(ds.child("email").getValue());
        String dbGuardianEmail = String.valueOf(ds.child("guardianEmail").getValue());

        String academyId = String.valueOf(ds.child("academyId").getValue());

        boolean phoneMatch = inputPhone.equals(dbPhone) || inputPhone.equals(dbGuardianPhone);
        boolean emailMatch = inputEmail.equalsIgnoreCase(dbGuardianEmail) ||
                (ds.hasChild("email") && inputEmail.equalsIgnoreCase(dbEmail));

        if (phoneMatch && emailMatch) {
            String dbName = String.valueOf(ds.child("name").getValue());
            String dbGuardianName = ds.hasChild("guardianName") ?
                    String.valueOf(ds.child("guardianName").getValue()) : dbName;

            saveSessionAndOpenDashboard(
                    academyId,
                    dbPhone,
                    inputEmail,
                    inputPhone,
                    "student",
                    dbName,
                    dbGuardianName
            );
            return true;
        }
        return false;
    }

    private void checkTrainerNode(String email, String phone) {
        trainersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot trainerSnap : snapshot.getChildren()) {
                    String dbPhone = String.valueOf(trainerSnap.child("phone").getValue());
                    String dbEmail = String.valueOf(trainerSnap.child("email").getValue());
                    String dbAcademyId = String.valueOf(trainerSnap.child("academyId").getValue());

                    if (phone.equals(dbPhone) && email.equalsIgnoreCase(dbEmail)) {
                        String name = String.valueOf(trainerSnap.child("name").getValue());
                        saveSessionAndOpenDashboard(
                                dbAcademyId,
                                phone,
                                email,
                                phone,
                                "trainer",
                                name,
                                name
                        );
                        return;
                    }
                }
                checkAcademyNode(email, phone);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast(error.getMessage());
            }
        });
    }

    private void checkAcademyNode(String email, String phone) {
        academiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot academySnap : snapshot.getChildren()) {
                    String dbPhone = String.valueOf(academySnap.child("phone").getValue());
                    String dbEmail = String.valueOf(academySnap.child("email").getValue());
                    String academyId = academySnap.getKey();

                    if (phone.equals(dbPhone) && email.equalsIgnoreCase(dbEmail)) {
                        String name = String.valueOf(academySnap.child("academyName").getValue());
                        saveSessionAndOpenDashboard(
                                academyId,
                                phone,
                                email,
                                phone,
                                "academy",
                                name,
                                name
                        );
                        return;
                    }
                }
                checkPlayerNode(email, phone);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast(error.getMessage());
            }
        });
    }

    private void checkPlayerNode(String email, String phone) {
        DatabaseReference playersRef = FirebaseDatabase.getInstance().getReference("Players");

        playersRef.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    if (validatePlayer(snapshot, email, phone)) return;
                }
                checkPlayerByTraversal(playersRef, email, phone);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast(error.getMessage());
            }
        });
    }

    private void checkPlayerByTraversal(DatabaseReference playersRef, String inputEmail, String inputPhone) {
        playersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;
                for (DataSnapshot ds : snapshot.getChildren()) {
                    if (validatePlayer(ds, inputEmail, inputPhone)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    showSignUp("Invalid credentials.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast(error.getMessage());
            }
        });
    }

    private void showSignUp(String msg) {
        if (tvError != null) {
            tvError.setText(msg);
            tvError.setVisibility(View.VISIBLE);
        }
        // Note: We no longer force tvSignUp visible here — it's controlled by phone number only
    }

    private void hideError() {
        if (tvError != null) tvError.setVisibility(View.GONE);
    }

    private void saveSessionAndOpenDashboard(String academyId, String userId,
                                             String email, String phone, String role, String name, String guardianName) {

        if ("student".equals(role)) {
            this.tempStudentName = name;
            this.tempGuardianName = guardianName;
            if (signatureView.isEmpty()) {
                Toast.makeText(this, "Please provide your signature", Toast.LENGTH_SHORT).show();
                return;
            }

            Bitmap signatureBitmap = signatureView.getSignatureBitmap();
            this.tempSignatureBitmap = signatureBitmap;
            if (signatureBitmap == null) {
                Toast.makeText(this, "Could not capture signature image", Toast.LENGTH_SHORT).show();
                completeSessionSaving(academyId, userId, email, phone, role, false);
                return;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            signatureBitmap.compress(Bitmap.CompressFormat.PNG, 80, baos);
            byte[] data = baos.toByteArray();

            Toast.makeText(this, "Verifying... Please wait.", Toast.LENGTH_SHORT).show();

            StorageReference signRef = FirebaseStorage.getInstance().getReference()
                    .child("signatures/" + userId + ".png");

            signRef.putBytes(data)
                    .addOnSuccessListener(taskSnapshot -> signRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        String signUrl = uri.toString();
                        saveFullTCForm(academyId, userId, email, phone, role, name, guardianName, signUrl);
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Error getting URL: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        completeSessionSaving(academyId, userId, email, phone, role, false);
                    }))
                    .addOnFailureListener(e -> {
                        String base64Signature = bitmapToBase64(signatureBitmap);
                        if (base64Signature != null && !base64Signature.isEmpty()) {
                            saveFullTCForm(academyId, userId, email, phone, role, name, guardianName, "data:image/jpeg;base64," + base64Signature);
                        } else {
                            saveFullTCForm(academyId, userId, email, phone, role, name, guardianName, "Upload Failed");
                        }
                    });
        } else {
            completeSessionSaving(academyId, userId, email, phone, role, true);
        }
    }

    private void saveFullTCForm(String academyId, String userId, String email, String phone,
                                String role, String studentName, String parentName, String signUrl) {

        if (userId == null || userId.isEmpty() || "null".equals(userId)) {
            Toast.makeText(this, "Error: Invalid User ID", Toast.LENGTH_SHORT).show();
            completeSessionSaving(academyId, userId, email, phone, role, false);
            return;
        }

        String safeAcademyId = (academyId == null || academyId.isEmpty() || "null".equals(academyId)) ? "DEFAULT_ACADEMY" : academyId;

        long timestamp = System.currentTimeMillis();
        String tcText = "1. Payment Terms: Non-refundable coaching fee.\n2. Code of Conduct: Respectful behavior expected.\n3. Injury: Academy not responsible.\n4. Transportation: Parental responsibility.";

        Map<String, Object> formMap = new HashMap<>();
        formMap.put("studentName", studentName);
        formMap.put("parentName", parentName);
        formMap.put("studentPhone", userId);
        formMap.put("academyId", safeAcademyId);
        formMap.put("tcAccepted", true);
        formMap.put("tcDate", timestamp);
        formMap.put("signature", signUrl);
        formMap.put("tcContent", tcText);

        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players").child(userId);
        Map<String, Object> playerUpdates = new HashMap<>();
        playerUpdates.put("tcAccepted", true);
        playerUpdates.put("tcAcceptedName", parentName);
        playerUpdates.put("tcDate", timestamp);
        playerUpdates.put("signature", signUrl);
        playerRef.updateChildren(playerUpdates);

        DatabaseReference formsRef = FirebaseDatabase.getInstance().getReference("SignedForms")
                .child(safeAcademyId).child(userId);

        formsRef.setValue(formMap).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "T&C Form saved successfully!", Toast.LENGTH_SHORT).show();
                completeSessionSaving(safeAcademyId, userId, email, phone, role, true);
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                Toast.makeText(this, "Form sync failed: " + error, Toast.LENGTH_LONG).show();
                completeSessionSaving(safeAcademyId, userId, email, phone, role, true);
            }
        });
    }

    private void completeSessionSaving(String academyId, String userId, String email,
                                       String phone, String role, boolean success) {

        SharedPreferences.Editor ed = sp.edit();
        ed.putString("academyId", academyId);
        ed.putString("userId", userId);
        ed.putString("email", email);
        ed.putString("phone", phone);
        ed.putString("role", role);
        ed.putBoolean("tc_accepted_session", success);
        ed.apply();

        syncOneSignal(userId, role, academyId);

        runOnUiThread(() -> {
            try {
                if ("student".equals(role) && success) {
                    showDownloadSuccessDialog(academyId, role, phone);
                } else {
                    openDashboard(academyId, role);
                }
            } catch (Exception e) {
                Log.e("LoginActivity", "Navigation Error: " + e.getMessage());
                openDashboard(academyId, role);
            }
        });
    }

    private void syncOneSignal(String userId, String role, String academyId) {
        if (userId == null) return;

        try {
            OneSignal.login(userId);

            if ("student".equalsIgnoreCase(role)) {
                OneSignal.getUser().addTag("role", "student");
                OneSignal.getUser().addTag("student_id", userId);
                if (academyId != null) {
                    OneSignal.getUser().addTag("academyId", academyId);
                }
                OneSignal.getUser().addTag("receives_for_student", userId);
            } else {
                OneSignal.getUser().addTag("role", "staff");
            }
        } catch (Exception e) {
            Log.e("OneSignal", "Error syncing tags: " + e.getMessage());
        }
    }

    private void showDownloadSuccessDialog(String academyId, String role, String phone) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Login Successful")
                .setMessage("Your Terms & Conditions have been signed and saved. Would you like to download a copy?")
                .setPositiveButton("Download PDF", (dialog, which) -> {
                    TCFormGenerator.generateTCForm(this, tempStudentName, tempGuardianName, phone, tempSignatureBitmap);
                    openDashboard(academyId, role);
                })
                .setNegativeButton("Maybe Later", (dialog, which) -> openDashboard(academyId, role))
                .setCancelable(false)
                .show();
    }

    private void openDashboard(String academyId, String role) {
        Intent i;
        if ("trainer".equals(role)) {
            i = new Intent(this, CoachDashboardActivity.class);
        } else if ("student".equals(role) || "user".equals(role)) {
            i = new Intent(this, com.spark.sportsacademy.Student.StudentDashboardActivity.class);
        } else {
            i = new Intent(this, Dashboard.class);
        }
        i.putExtra("academyId", academyId);
        startActivity(i);
        finish();
    }

    private String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return null;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos);
            byte[] bytes = baos.toByteArray();
            return android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}