package com.spark.sportsacademy.Coach;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.text.InputFilter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.spark.sportsacademy.Model.PlayerModel;
import com.spark.sportsacademy.R;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.provider.MediaStore;
import android.app.ProgressDialog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class AddStudentActivity extends AppCompatActivity {

    EditText etFullName, etPhone, etDob, etAadhar;
    EditText etGuardianName, etGuardianPhone, etGuardianEmail, etGuardianAddress;
    EditText etTotalFees;
    Spinner spGender, spAgeGroup, spSport, spSession, spRelationship, spFeeType;
    Button btnAddPlayer;
    TextView btnCancel, tvAcademyName;
    ImageView btnBack;

    private DatabaseReference playersRef;
    private String academyId;
    
    // Edit mode variables
    private boolean isEditMode = false;
    private PlayerModel playerToEdit = null;
    private String originalPhone = null;

    private Uri adharUri;
    private StorageReference storageRef;
    private ProgressDialog progressDialog;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    adharUri = result.getData().getData();
                    etAadhar.setText("Aadhar Selected");
                    Toast.makeText(this, "Aadhar Card Image Selected", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        // Sync Status Bar color to carbon black
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black
        }

        // Get academy ID from SharedPreferences
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Academy ID Missing! Please Login Again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Firebase
        playersRef = FirebaseDatabase.getInstance().getReference("Players");
        storageRef = FirebaseStorage.getInstance().getReference("AadharDocuments");

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading data...");
        progressDialog.setCancelable(false);

        initViews();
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
        } else {
            // Set default fees for new player
            etTotalFees.setText("20000");
        }

        // Prevent numbers in Name field
        etFullName.setFilters(new InputFilter[]{(source, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                if (Character.isDigit(source.charAt(i))) {
                    return "";
                }
            }
            return null;
        }});
        
        setupListeners();
    }

    private void initViews() {
        tvAcademyName = findViewById(R.id.tvAcademyName);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etDob = findViewById(R.id.etDob);
        etAadhar = findViewById(R.id.etAadhar);

        spGender = findViewById(R.id.spGender);
        spAgeGroup = findViewById(R.id.spAgeGroup);
        spSport = findViewById(R.id.spSport);
        spSession = findViewById(R.id.spSession);

        etGuardianName = findViewById(R.id.etGuardianName);
        etGuardianPhone = findViewById(R.id.etGuardianPhone);
        etGuardianEmail = findViewById(R.id.etGuardianEmail);
        etGuardianAddress = findViewById(R.id.etGuardianAddress);

        spRelationship = findViewById(R.id.spRelationship);
        spFeeType = findViewById(R.id.spFeeType);
        etTotalFees = findViewById(R.id.etTotalFees);

        btnCancel = findViewById(R.id.btnCancel);
        btnAddPlayer = findViewById(R.id.btnAddPlayer);
        btnBack = findViewById(R.id.btnBack);

    }

    private void setupSpinners() {
        // Gender
        ArrayList<String> genders = new ArrayList<>();
        genders.add("Select Gender");
        genders.add("Male");
        genders.add("Female");
        genders.add("Other");
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, 
                R.layout.spinner_item, genders);
        genderAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spGender.setAdapter(genderAdapter);

        // Age Group
        ArrayList<String> ageGroups = new ArrayList<>();
        ageGroups.add("Select Age Group");
        ageGroups.add("U-10");
        ageGroups.add("U-12");
        ageGroups.add("U-14");
        ageGroups.add("U-16");
        ageGroups.add("U-19");
        ageGroups.add("Senior");
        ArrayAdapter<String> ageAdapter = new ArrayAdapter<>(this, 
                R.layout.spinner_item, ageGroups);
        ageAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spAgeGroup.setAdapter(ageAdapter);

        // Sport
        ArrayList<String> sports = new ArrayList<>();
        sports.add("Select Sport");
        sports.add("Cricket");
        sports.add("Football");

        ArrayAdapter<String> sportAdapter = new ArrayAdapter<>(this, 
                R.layout.spinner_item, sports);
        sportAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spSport.setAdapter(sportAdapter);

        // Session
        ArrayList<String> sessions = new ArrayList<>();
        sessions.add("Select Session");
        sessions.add("Morning");
        sessions.add("Evening");
        sessions.add("Night");
        ArrayAdapter<String> sessionAdapter = new ArrayAdapter<>(this, 
                R.layout.spinner_item, sessions);
        sessionAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spSession.setAdapter(sessionAdapter);

        // Relationship
        ArrayList<String> relationships = new ArrayList<>();
        relationships.add("Select Relationship");
        relationships.add("Father");
        relationships.add("Mother");
        relationships.add("Brother");
        relationships.add("Sister");
        relationships.add("Guardian");
        ArrayAdapter<String> relationAdapter = new ArrayAdapter<>(this, 
                R.layout.spinner_item, relationships);
        relationAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spRelationship.setAdapter(relationAdapter);

        // Fee Type
        ArrayList<String> feeTypes = new ArrayList<>();
        feeTypes.add("Select Fee Type");
        feeTypes.add("Monthly");
        feeTypes.add("Quarterly");
        feeTypes.add("Yearly");
        ArrayAdapter<String> feeTypeAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item, feeTypes);
        feeTypeAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spFeeType.setAdapter(feeTypeAdapter);


    }

    private void populateFields(PlayerModel player) {
        // Populate text fields
        etFullName.setText(player.getName());
        etPhone.setText(player.getPhone());
        etDob.setText(player.getDob());
        etGuardianName.setText(player.getGuardianName());
        etGuardianPhone.setText(player.getGuardianPhone());
        etGuardianEmail.setText(player.getGuardianEmail());
        etGuardianAddress.setText(player.getAddress());
        etTotalFees.setText(player.getTotalFees());


        // Set spinner selections
        setSpinnerSelection(spGender, player.getGender());
        setSpinnerSelection(spAgeGroup, player.getAgeGroup());
        setSpinnerSelection(spSport, player.getSport());
        setSpinnerSelection(spSession, player.getSession());
        setSpinnerSelection(spRelationship, player.getGuardianRelation());
        setSpinnerSelection(spFeeType, player.getFeeType());
        
        if (player.getAdhar() != null && !player.getAdhar().isEmpty()) {
            etAadhar.setText("Aadhar Uploaded");
        }
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null || value.isEmpty()) return;
        
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void setupListeners() {
        // Back button
        btnBack.setOnClickListener(v -> onBackPressed());

        // Date Picker for DOB
        etDob.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(AddStudentActivity.this,
                    (DatePicker view, int selectedYear, int selectedMonth, int selectedDay) ->
                            etDob.setText(selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear),
                    year, month, day);
            datePickerDialog.show();
        });



        // Upload Aadhar
        etAadhar.setOnClickListener(v -> openImagePicker());

        // Cancel button
        btnCancel.setOnClickListener(v -> {
            Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Add/Update Player button
        btnAddPlayer.setOnClickListener(v -> addPlayer());
    }



    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void addPlayer() {
        // Validate all required fields
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String gender = spGender.getSelectedItem().toString();
        String ageGroup = spAgeGroup.getSelectedItem().toString();
        String sport = spSport.getSelectedItem().toString();
        String session = spSession.getSelectedItem().toString();


        String guardianName = etGuardianName.getText().toString().trim();
        String guardianPhone = etGuardianPhone.getText().toString().trim();
        String guardianEmail = etGuardianEmail.getText().toString().trim();
        String guardianRelation = spRelationship.getSelectedItem().toString();
        String feeType = spFeeType.getSelectedItem().toString();
        String guardianAddress = etGuardianAddress.getText().toString().trim();

        String totalFees = etTotalFees.getText().toString().trim();

        // Validation
        if (name.isEmpty() || !name.matches("^[a-zA-Z\\s]+$")) {
            etFullName.setError("Enter valid name (Letters only)");
            etFullName.requestFocus();
            return;
        }

        if (phone.isEmpty() || phone.length() < 10) {
            etPhone.setError("Enter valid phone (10 digits)");
            etPhone.requestFocus();
            return;
        }

        if (dob.isEmpty()) {
            etDob.setError("Select date of birth");
            etDob.requestFocus();
            return;
        }

        if (gender.equals("Select Gender")) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        if (session.equals("Select Session")) {
            Toast.makeText(this, "Please select session", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sport.equals("Select Sport")) {
            Toast.makeText(this, "Please select sport", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create player data map
        HashMap<String, Object> playerData = new HashMap<>();
        playerData.put("name", name);
        playerData.put("phone", phone);
        playerData.put("dob", dob);
        playerData.put("gender", gender);
        playerData.put("ageGroup", ageGroup.equals("Select Age Group") ? "" : ageGroup);
        playerData.put("sport", sport);
        playerData.put("session", session);
        playerData.put("academyId", academyId);
        playerData.put("active", true);

        // Guardian details
        playerData.put("guardianName", guardianName);
        playerData.put("guardianPhone", guardianPhone);
        playerData.put("guardianEmail", guardianEmail);
        playerData.put("guardianRelation", guardianRelation.equals("Select Relationship") ? "" : guardianRelation);
        playerData.put("address", guardianAddress);
        // Fees details, Registration & Due Date
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        String registrationDate = sdf.format(calendar.getTime());

        // Calculate Due/To Date based on Fee Type
        Calendar dueCal = Calendar.getInstance();
        if ("Yearly".equalsIgnoreCase(feeType)) {
            dueCal.add(Calendar.YEAR, 1);
        } else if ("Quarterly".equalsIgnoreCase(feeType)) {
            dueCal.add(Calendar.MONTH, 3);
        } else {
            // Default to Monthly
            dueCal.add(Calendar.MONTH, 1);
        }
        String calculatedToDate = sdf.format(dueCal.getTime());

        if (isEditMode && playerToEdit != null) {
            // Update 'From Date' to Current Date (Start of new period on Update)
            playerData.put("fromDate", registrationDate);
            
            // Update 'To Date' and 'Due Date' based on Selected Fee Type (from Today)
            playerData.put("toDate", calculatedToDate);
            playerData.put("feeDueDate", calculatedToDate);

            playerData.put("totalFees", totalFees.isEmpty() ? "0" : totalFees);
            playerData.put("registrationDate", playerToEdit.getRegistrationDate());
            
            // Calculate remaining fees based on modification
            try {
                long total = Long.parseLong(totalFees.replace("₹", "").trim());
                long paid = Long.parseLong(playerToEdit.getPaidFees());
                playerData.put("remainingFees", String.valueOf(total - paid));
            } catch (Exception e) {
                playerData.put("remainingFees", "0");
            }
        } else {
            // NEW PLAYER: Set fees and calculate dates
            // Set From Date as Current Date
            playerData.put("fromDate", registrationDate);
            // Set To Date as Calculated Due Date
            playerData.put("toDate", calculatedToDate);

            String finalTotal = totalFees.isEmpty() ? "20000" : totalFees;
            playerData.put("totalFees", finalTotal);
            playerData.put("remainingFees", finalTotal);
            playerData.put("paidFees", "0");
            playerData.put("registrationDate", registrationDate);
            playerData.put("feeDueDate", calculatedToDate);
        }

        playerData.put("feeType", feeType.equals("Select Fee Type") ? "" : feeType);

        // Default attendance percentage
        playerData.put("attendance", "0");

        // Handle Aadhar Upload
        progressDialog.show();
        if (adharUri != null) {
            StorageReference fileRef = storageRef.child(phone + "_adhar.jpg");
            fileRef.putFile(adharUri)
                    .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        playerData.put("adhar", uri.toString());
                        saveToDatabase(phone, playerData);
                    }))
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Aadhar upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            // If editing and no new image, keep existing adhar URL
            if (isEditMode && playerToEdit != null) {
                playerData.put("adhar", playerToEdit.getAdhar());
            }
            saveToDatabase(phone, playerData);
        }
    }

    private void saveToDatabase(String phone, HashMap<String, Object> playerData) {
        // If phone number changed in edit mode, delete old entry
        if (isEditMode && originalPhone != null && !originalPhone.equals(phone)) {
            playersRef.child(originalPhone).removeValue();
        }

        // Save to Firebase using phone as key
        playersRef.child(phone)
                .setValue(playerData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddStudentActivity.this,
                            isEditMode ? "✅ Player Updated Successfully!" : "✅ Player Added Successfully!",
                            Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(AddStudentActivity.this,
                            "❌ Failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
