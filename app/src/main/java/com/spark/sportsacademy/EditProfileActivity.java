package com.spark.sportsacademy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView editProfileImage, btnBack;
    private FloatingActionButton btnChangePhoto;
    private EditText etName, etEmail, etPhone, etSport;
    private LinearLayout layoutSport;
    private MaterialButton btnSave;
    private ProgressBar progressBar;

    private Uri imageUri;
    private String currentPhone, currentRole, academyId, currentEmail;
    private SharedPreferences sp;
    private DatabaseReference userRef;
    private StorageReference storageRef;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    Glide.with(this).load(imageUri).circleCrop().into(editProfileImage);
                }
            }

    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Sync Status Bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black to match header
        }
        // Ensure light status bar icons for dark background
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(0); // Remove light mode flag for dark status bar
        }

        initViews();
        initFirebase();
        loadCurrentData();

        btnBack.setOnClickListener(v -> finish());
        btnChangePhoto.setOnClickListener(v -> openImagePicker());
        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void initViews() {
        editProfileImage = findViewById(R.id.edit_profile_image);
        btnBack = findViewById(R.id.btn_back);
        btnChangePhoto = findViewById(R.id.btn_change_photo);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etSport = findViewById(R.id.et_sport);
        layoutSport = findViewById(R.id.layout_sport);
        btnSave = findViewById(R.id.btn_save);
        progressBar = findViewById(R.id.progress_bar);

        sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        currentPhone = sp.getString("phone", "");
        currentRole = sp.getString("role", "user");
        academyId = sp.getString("academyId", "");
        currentEmail = sp.getString("email", "");
    }

    private void initFirebase() {
        String nodePath = getNodePathForRole();
        userRef = FirebaseDatabase.getInstance().getReference(nodePath);
        storageRef = FirebaseStorage.getInstance().getReference("ProfileImages");
    }

    private void loadCurrentData() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String phone = snapshot.child("phone").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String profileUrl = snapshot.child("profileUrl").getValue(String.class);

                    if (name != null) etName.setText(name);
                    if (phone != null) etPhone.setText(phone);
                    if (email != null) etEmail.setText(email);

                    if ("student".equalsIgnoreCase(currentRole) || "player".equalsIgnoreCase(currentRole)) {
                        if (layoutSport != null) layoutSport.setVisibility(View.VISIBLE);
                        String sport = snapshot.child("sport").getValue(String.class);
                        if (sport != null && etSport != null) etSport.setText(sport);
                        
                        // Disable phone editing for students as it's the DB key
                        if (etPhone != null) {
                            etPhone.setEnabled(false);
                            etPhone.setAlpha(0.7f);
                        }
                    }

                    if (profileUrl != null && !profileUrl.isEmpty()) {
                        Glide.with(EditProfileActivity.this)
                                .load(profileUrl)
                                .placeholder(R.drawable.ic_profile)
                                .circleCrop()
                                .into(editProfileImage);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void saveChanges() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        if (imageUri != null) {
            uploadImageAndSaveData(name, email, phone, etSport.getText().toString().trim());
        } else {
            saveDataToFirebase(name, email, phone, etSport.getText().toString().trim(), null);
        }
    }

    private void uploadImageAndSaveData(String name, String email, String phone, String sport) {
        StorageReference fileRef = storageRef.child(currentPhone + "_" + System.currentTimeMillis() + ".jpg");
        fileRef.putFile(imageUri).addOnSuccessListener(taskSnapshot ->
            fileRef.getDownloadUrl().addOnSuccessListener(uri ->
                saveDataToFirebase(name, email, phone, sport, uri.toString())
            )
        ).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            btnSave.setEnabled(true);
            Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void saveDataToFirebase(String name, String email, String phone, String sport, String profileUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("email", email);
        updates.put("phone", phone);
        if (sport != null && !sport.isEmpty()) {
            updates.put("sport", sport);
        }
        if (profileUrl != null) {
            updates.put("profileUrl", profileUrl);
        }

        userRef.updateChildren(updates).addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            btnSave.setEnabled(true);
            if (task.isSuccessful()) {
                sp.edit()
                        .putString("name", name)
                        .putString("email", email)
                        .putString("phone", phone)
                        .apply();

                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getNodePathForRole() {
        switch (currentRole) {
            case "user":
                return "Users/" + currentPhone;
            case "trainer":
                return "Trainers/" + currentPhone;
            case "student":
            case "player":
                return "Players/" + currentPhone;
            case "academy":
                return "academies/" + academyId;
            default:
                return "Users/" + currentPhone;
        }
    }
}
