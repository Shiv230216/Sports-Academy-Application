package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.spark.sportsacademy.Coach.PlayerssActivity;
import com.spark.sportsacademy.Model.PlayerModel;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddPlayerActivity extends AppCompatActivity {

    EditText etFullName, etPhone, etDob, etGuardianName, etGuardianPhone,
            etGuardianEmail, etAddress, etTotalFees, etPaidFees, etRemainingFees;
    
    // START: Added for Aadhar Upload
    EditText etAadhar;
    ImageView ivAadharPreview;
    private Uri aadharUri;
    private static final int PICK_IMAGE_REQUEST = 1;
    // END: Added for Aadhar Upload

    Spinner spGender, spAgeGroup, spSport, spSession, spRelation, spFeeType;
    Button btnCancel, btnAddPlayer;

    DatabaseReference playersRef;
    StorageReference storageRef; // Added storage reference
    SharedPreferences sharedPreferences;
    String academyId;
    
    // Edit mode variables
    private boolean isEditMode = false;
    private PlayerModel playerToEdit = null;
    private String originalPhone = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_player);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // === Get academyId from session ===
        sharedPreferences = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sharedPreferences.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // === Root-level Players node & Storage ===
        playersRef = FirebaseDatabase.getInstance().getReference("Players");
        storageRef = FirebaseStorage.getInstance().getReference("AadharImages");

        // Initialize views
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etDob = findViewById(R.id.etDob);
        
        // Aadhar
        etAadhar = findViewById(R.id.etAadhar);
        ivAadharPreview = findViewById(R.id.ivAadharPreview);

        etGuardianName = findViewById(R.id.etGuardianName);
        etGuardianPhone = findViewById(R.id.etGuardianPhone);
        etGuardianEmail = findViewById(R.id.etGuardianEmail);
        etAddress = findViewById(R.id.etAddress);
        etTotalFees = findViewById(R.id.etTotalFees);
        etPaidFees = findViewById(R.id.etPaidFees);
        etRemainingFees = findViewById(R.id.etRemainingFees);

        spGender = findViewById(R.id.spGender);
        spAgeGroup = findViewById(R.id.spAgeGroup);
        spSport = findViewById(R.id.spSport);
        spSession = findViewById(R.id.spSession);
        spRelation = findViewById(R.id.spRelation);
        spFeeType = findViewById(R.id.spFeeType);

        btnCancel = findViewById(R.id.btnCancel);
        btnAddPlayer = findViewById(R.id.btnAddPlayer);

        setupSpinners();

        // Check if we're in edit mode
        Intent intent = getIntent();
        if (intent.hasExtra("isEditMode") && intent.getBooleanExtra("isEditMode", false)) {
            isEditMode = true;
            playerToEdit = (PlayerModel) intent.getSerializableExtra("player");
            if (playerToEdit != null) {
                originalPhone = playerToEdit.getPhone();
                populateFields(playerToEdit);
                btnAddPlayer.setText("Update Player");
            }
        }

        etDob.setOnClickListener(v -> showDatePicker());
        
        // Aadhar Click Listener
        etAadhar.setOnClickListener(v -> openFileChooser());

        btnCancel.setOnClickListener(v -> finish());
        btnAddPlayer.setOnClickListener(v -> savePlayer());
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK 
                && data != null && data.getData() != null) {
            aadharUri = data.getData();
            ivAadharPreview.setVisibility(View.VISIBLE);
            ivAadharPreview.setImageURI(aadharUri);
            etAadhar.setText("Image Selected"); // Visual feedback in text field
        }
    }

    private void setupSpinners() {
        spGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select", "Male", "Female"}));

        spAgeGroup.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select", "Under 10", "Under 12", "Under 14", "Under 16", "Under 18"}));

        spSport.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select", "Cricket", "Football", "Hockey"}));

        spSession.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select", "Morning", "Evening"}));

        spRelation.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select", "Father", "Mother", "Guardian"}));

        spFeeType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Monthly", "Quarterly", "Yearly"}));
    }

    private void populateFields(PlayerModel player) {
        // Populate text fields
        etFullName.setText(player.getName());
        etPhone.setText(player.getPhone());
        etDob.setText(player.getDob());
        etGuardianName.setText(player.getGuardianName());
        etGuardianPhone.setText(player.getGuardianPhone());
        etGuardianEmail.setText(player.getGuardianEmail());
        etAddress.setText(player.getAddress());
        etTotalFees.setText(player.getTotalFees());
        etPaidFees.setText(player.getPaidFees());
        etRemainingFees.setText(player.getRemainingFees());

        // Set spinner selections
        setSpinnerSelection(spGender, new String[]{"Select", "Male", "Female"}, 
                player.getGender());
        setSpinnerSelection(spAgeGroup, new String[]{"Select", "Under 10", "Under 12", "Under 14", "Under 16", "Under 18"}, 
                player.getAgeGroup());
        setSpinnerSelection(spSport, new String[]{"Select", "Cricket", "Football", "Hockey"}, 
                player.getSport());
        setSpinnerSelection(spSession, new String[]{"Select", "Morning", "Evening"}, 
                player.getSession());
        setSpinnerSelection(spRelation, new String[]{"Select", "Father", "Mother", "Guardian"}, 
                player.getGuardianRelation());
        setSpinnerSelection(spFeeType, new String[]{"Monthly", "Quarterly", "Yearly"}, 
                player.getFeeType());

        // Aadhar Pre-fill (if available) - Note: Loading image from URL needs Glide/Picasso, 
        // but sticking to standard android for now or just ignoring preview for edit mode unless requested.
        // If we wanted to show existing: 
        if (player.getAadharUrl() != null && !player.getAadharUrl().isEmpty()) {
             etAadhar.setText("Image Uploaded");
             // Ideally load image here with Glide.
        }
    }

    private void setSpinnerSelection(Spinner spinner, String[] items, String value) {
        if (value == null) return;
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                etDob.setText(String.format("%02d/%02d/%d", d, m + 1, y)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void savePlayer() {
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etFullName.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(phone) || phone.length() != 10 || !phone.matches("\\d+")) {
            etPhone.setError("Valid 10-digit phone");
            return;
        }

        String gender = spGender.getSelectedItem().toString();
        String ageGroup = spAgeGroup.getSelectedItem().toString();
        String sport = spSport.getSelectedItem().toString();
        String session = spSession.getSelectedItem().toString();

        if (gender.equals("Select") || ageGroup.equals("Select") || sport.equals("Select") || session.equals("Select")) {
            Toast.makeText(this, "Please select all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // === Safe Fee Handling ===
        int totalFees = 0, paidFees = 0, remainingFees = 0;
        String totalStr = etTotalFees.getText().toString().trim();
        String paidStr = etPaidFees.getText().toString().trim();

        if (!TextUtils.isEmpty(totalStr)) {
            try {
                totalFees = Integer.parseInt(totalStr);
                if (totalFees < 0) {
                    etTotalFees.setError("Cannot be negative");
                    return;
                }
            } catch (NumberFormatException e) {
                etTotalFees.setError("Invalid number");
                return;
            }
        }

        if (!TextUtils.isEmpty(totalStr) && !TextUtils.isEmpty(paidStr)) {
            remainingFees = totalFees - paidFees;
            if (remainingFees < 0) {
                etPaidFees.setError("Paid > Total");
                return;
            }
            etRemainingFees.setText(String.valueOf(remainingFees));
        } else {
            etRemainingFees.setText("0");
        }
        
        // Prepare Data
        Map<String, Object> playerData = new HashMap<>();
        playerData.put("name", name);
        playerData.put("phone", phone);
        playerData.put("dob", etDob.getText().toString());
        playerData.put("gender", gender);
        playerData.put("ageGroup", ageGroup);
        playerData.put("sport", sport);
        playerData.put("session", session);
        playerData.put("guardianName", etGuardianName.getText().toString().trim());
        playerData.put("guardianPhone", etGuardianPhone.getText().toString().trim());
        playerData.put("guardianEmail", etGuardianEmail.getText().toString().trim());
        playerData.put("address", etAddress.getText().toString().trim());
        playerData.put("totalFees", totalFees);
        playerData.put("paidFees", paidFees);
        playerData.put("remainingFees", remainingFees);

        playerData.put("feeType", spFeeType.getSelectedItem().toString());
        playerData.put("guardianRelation", spRelation.getSelectedItem().toString());
        playerData.put("active", true);
        playerData.put("academyId", academyId);

         // Calculate Fee Due Date (31 days from today)
        String feeDueDate;
        if (isEditMode && playerToEdit != null && playerToEdit.getFeeDueDate() != null) {
            feeDueDate = playerToEdit.getFeeDueDate();
        } else {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR, 31);
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int month = calendar.get(Calendar.MONTH) + 1;
            int year = calendar.get(Calendar.YEAR);
            feeDueDate = String.format("%02d/%02d/%d", day, month, year);
        }
        playerData.put("feeDueDate", feeDueDate);

        // Upload Logic
        if (aadharUri != null) {
            Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show();
            StorageReference fileRef = storageRef.child(phone + ".jpg"); // Use phone as unique ID
            fileRef.putFile(aadharUri)
                    .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        playerData.put("aadharUrl", uri.toString());
                        saveDataToDb(phone, playerData);
                    }))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Image Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        // Save without image if upload fails? Or return? 
                        // Let's save without image for robustness, or block. 
                        // Decision: block and let user retry or cancel.
                    });
        } else {
            // Keep existing URL if editing
            if (isEditMode && playerToEdit != null && playerToEdit.getAadharUrl() != null) {
                playerData.put("aadharUrl", playerToEdit.getAadharUrl());
            }
            saveDataToDb(phone, playerData);
        }
    }

    private void saveDataToDb(String phone, Map<String, Object> playerData) {
        // If phone number changed in edit mode, delete old entry
        if (isEditMode && originalPhone != null && !originalPhone.equals(phone)) {
            playersRef.child(originalPhone).removeValue();
        }

        playersRef.child(phone).setValue(playerData)
                .addOnSuccessListener(aVoid -> {
                    if (!isEditMode) {
                        int count = sharedPreferences.getInt("playerCount", 0);
                        sharedPreferences.edit()
                                .putInt("playerCount", count + 1)
                                .putString("lastAddedPlayerPhone", phone)
                                .apply();
                    }

                    Toast.makeText(this, isEditMode ? "Player updated!" : "Player added!", Toast.LENGTH_LONG).show();

                    if (!isEditMode) {
                        Intent intent = new Intent(this, PlayerssActivity.class);
                        intent.putExtra("studentName", (String)playerData.get("name"));
                        intent.putExtra("studentId", phone);
                        intent.putExtra("studentSport", (String)playerData.get("sport"));
                        intent.putExtra("studentAge", (String)playerData.get("ageGroup"));
                        intent.putExtra("studentAttendance", "0%");
                        intent.putExtra("academyId", academyId);
                        startActivity(intent);
                    }
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}