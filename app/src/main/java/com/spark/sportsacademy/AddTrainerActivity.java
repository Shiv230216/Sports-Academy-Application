package com.spark.sportsacademy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.spark.sportsacademy.Model.Trainer;

import java.util.HashMap;
import java.util.Map;

public class AddTrainerActivity extends AppCompatActivity {

    private TextInputEditText editFullName, editPhoneNumber, editEmailAddress,
            editBaseAmount, editHalfDayCoach, editFullDayCoach, editMonthlyAmount, editPerDayAmount;
    private Spinner spinnerSpecialization, spinnerSession;
    private android.widget.RadioGroup rgRateType;
    private android.widget.RadioButton rbPerDay, rbSession, rbMonthly;
    private android.widget.LinearLayout layoutSessionRates, layoutPerDayRates, layoutMonthlyRates;
    private ImageButton buttonClose;
    private MaterialButton buttonCancel, buttonSave;

    private DatabaseReference trainersRef;
    private SharedPreferences sharedPreferences;
    private String academyId;

    private boolean isEditMode = false;
    private Trainer trainerToEdit = null;
    private String originalPhone = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trainer);

        // Sync Status Bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black to match header
        }
        // Ensure light status bar icons for dark background
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(0); // Remove light mode flag for dark status bar
        }

        // === Get academyId ===
        sharedPreferences = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sharedPreferences.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // === Root-level Trainers node ===
        trainersRef = FirebaseDatabase.getInstance().getReference("Trainers");

        // Initialize views
        editFullName = findViewById(R.id.edit_full_name);
        editPhoneNumber = findViewById(R.id.edit_phone_number);
        editEmailAddress = findViewById(R.id.edit_email_address);
        
        editBaseAmount = findViewById(R.id.edit_base_amount);
        editHalfDayCoach = findViewById(R.id.edit_half_day_coach);
        editFullDayCoach = findViewById(R.id.edit_full_day_coach);
        editMonthlyAmount = findViewById(R.id.edit_monthly_amount);
        editPerDayAmount = findViewById(R.id.edit_per_day_amount);

        spinnerSpecialization = findViewById(R.id.spinner_specialization);
        spinnerSession = findViewById(R.id.spinner_session);
        
        rgRateType = findViewById(R.id.rg_rate_type);
        rbPerDay = findViewById(R.id.rb_per_day);
        rbSession = findViewById(R.id.rb_session);
        rbMonthly = findViewById(R.id.rb_monthly);

        layoutSessionRates = findViewById(R.id.layout_session_rates);
        layoutPerDayRates = findViewById(R.id.layout_per_day_rates);
        layoutMonthlyRates = findViewById(R.id.layout_monthly_rates);

        buttonCancel = findViewById(R.id.button_cancel);
        buttonSave = findViewById(R.id.button_save);

        setupSpinners();
        setupRateTypeRadioGroup();

        // Check if we're in edit mode
        Intent intent = getIntent();
        if (intent.hasExtra("isEditMode") && intent.getBooleanExtra("isEditMode", false)) {
            isEditMode = true;
            trainerToEdit = (Trainer) intent.getSerializableExtra("trainer");
            if (trainerToEdit != null) {
                originalPhone = trainerToEdit.getPhone();
                populateFields(trainerToEdit);
                buttonSave.setText("Update Trainer");
            }
        }

        buttonCancel.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveTrainer());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> sportAdapter = ArrayAdapter.createFromResource(this, R.array.sport_options, R.layout.spinner_item_black);
        sportAdapter.setDropDownViewResource(R.layout.spinner_dropdown_black);
        spinnerSpecialization.setAdapter(sportAdapter);

        ArrayAdapter<CharSequence> sessionAdapter = ArrayAdapter.createFromResource(this, R.array.session_options, R.layout.spinner_item_black);
        sessionAdapter.setDropDownViewResource(R.layout.spinner_dropdown_black);
        spinnerSession.setAdapter(sessionAdapter);
    }

    private void setupRateTypeRadioGroup() {
        rgRateType.setOnCheckedChangeListener((group, checkedId) -> {
            layoutPerDayRates.setVisibility(android.view.View.GONE);
            layoutSessionRates.setVisibility(android.view.View.GONE);
            layoutMonthlyRates.setVisibility(android.view.View.GONE);

            if (checkedId == R.id.rb_per_day) {
                layoutPerDayRates.setVisibility(android.view.View.VISIBLE);
            } else if (checkedId == R.id.rb_session) {
                layoutSessionRates.setVisibility(android.view.View.VISIBLE);
            } else if (checkedId == R.id.rb_monthly) {
                layoutMonthlyRates.setVisibility(android.view.View.VISIBLE);
            }
        });
    }


    private void populateFields(Trainer trainer) {
        // Populate text fields
        editFullName.setText(trainer.getName());
        editPhoneNumber.setText(trainer.getPhone());
        editEmailAddress.setText(trainer.getEmail());
        
        editBaseAmount.setText(String.valueOf(trainer.getBaseAmount()));
        editHalfDayCoach.setText(String.valueOf(trainer.getHalfDayAmount()));
        editFullDayCoach.setText(String.valueOf(trainer.getFullDayAmount()));
        editMonthlyAmount.setText(String.valueOf(trainer.getMonthlyAmount()));
        editPerDayAmount.setText(String.valueOf(trainer.getPerDayAmount()));

        // Set spinner selections
        setSpinnerSelectionFromResource(spinnerSpecialization, R.array.sport_options, trainer.getSport());
        setSpinnerSelectionFromResource(spinnerSession, R.array.session_options, trainer.getSessionType());
        
        // Set Rate Type
        String rateType = trainer.getRateType();
        if (rateType != null) {
            if ("Per Day".equalsIgnoreCase(rateType)) {
                rbPerDay.setChecked(true);
            } else if ("Session".equalsIgnoreCase(rateType)) {
                rbSession.setChecked(true);
            } else if ("Monthly".equalsIgnoreCase(rateType)) {
                rbMonthly.setChecked(true);
            }
        }
    }

    private void setSpinnerSelectionFromResource(Spinner spinner, int arrayResourceId, String value) {
        if (value == null) return;
        
        String[] items = getResources().getStringArray(arrayResourceId);
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveTrainer() {
        String name = editFullName.getText().toString().trim();
        String phone = editPhoneNumber.getText().toString().trim();
        String email = editEmailAddress.getText().toString().trim();
        String sport = spinnerSpecialization.getSelectedItem().toString();
        String sessionType = spinnerSession.getSelectedItem().toString();
        
        String rateType = "";
        int selectedId = rgRateType.getCheckedRadioButtonId();
        if (selectedId == R.id.rb_per_day) rateType = "Per Day";
        else if (selectedId == R.id.rb_session) rateType = "Session";
        else if (selectedId == R.id.rb_monthly) rateType = "Monthly";

        // Values
        double base = 0, half = 0, full = 0, monthly = 0, perDay = 0;
        
        // Validation
        if (TextUtils.isEmpty(name)) { editFullName.setError("Required"); return; }
        if (name.matches(".*\\d.*")) { editFullName.setError("Name cannot contain numbers"); return; }
        if (TextUtils.isEmpty(phone) || phone.length() != 10 || !TextUtils.isDigitsOnly(phone)) { editPhoneNumber.setError("Valid 10-digit phone"); return; }
        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { editEmailAddress.setError("Valid email"); return; }
        if (sport.equals("Select Sport") || sessionType.equals("Select Session")) {
            Toast.makeText(this, "Select sport & session", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(rateType)) {
            Toast.makeText(this, "Please select a Rate Type", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            if ("Per Day".equals(rateType)) {
                String pdStr = editPerDayAmount.getText().toString().trim();
                if (TextUtils.isEmpty(pdStr)) { editPerDayAmount.setError("Required"); return; }
                perDay = Double.parseDouble(pdStr);
            } else if ("Session".equals(rateType)) {
                String bStr = editBaseAmount.getText().toString().trim();
                String hStr = editHalfDayCoach.getText().toString().trim();
                String fStr = editFullDayCoach.getText().toString().trim();
                
                if (TextUtils.isEmpty(bStr)) { editBaseAmount.setError("Required"); return; }
                base = Double.parseDouble(bStr);
                
                if (!TextUtils.isEmpty(hStr)) half = Double.parseDouble(hStr);
                if (!TextUtils.isEmpty(fStr)) full = Double.parseDouble(fStr);
            } else if ("Monthly".equals(rateType)) {
                String mStr = editMonthlyAmount.getText().toString().trim();
                if (TextUtils.isEmpty(mStr)) { editMonthlyAmount.setError("Required"); return; }
                monthly = Double.parseDouble(mStr);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Invalid amount format", Toast.LENGTH_SHORT).show();
            return;
        }

        // === Save at Root + academyId ===
        Map<String, Object> trainerData = new HashMap<>();
        trainerData.put("name", name);
        trainerData.put("phone", phone);
        trainerData.put("email", email);
        trainerData.put("sport", sport);
        trainerData.put("sessionType", sessionType);
        
        trainerData.put("rateType", rateType);
        trainerData.put("perDayAmount", perDay);
        trainerData.put("baseAmount", base);
        trainerData.put("halfDayAmount", half);
        trainerData.put("fullDayAmount", full);
        trainerData.put("monthlyAmount", monthly);
        
        // Legacy support or Generic Amount field (using whichever is relevant)
        double genericAmount = 0;
        if (monthly > 0) genericAmount = monthly;
        else if (perDay > 0) genericAmount = perDay;
        else if (base > 0) genericAmount = base;
        trainerData.put("amount", genericAmount);

        trainerData.put("active", true);
        trainerData.put("academyId", academyId);

        // If phone number changed in edit mode, delete old entry
        if (isEditMode && originalPhone != null && !originalPhone.equals(phone)) {
            trainersRef.child(originalPhone).removeValue();
        }

        trainersRef.child(phone).setValue(trainerData)
                .addOnSuccessListener(aVoid -> {
                    if (!isEditMode) {
                        int count = sharedPreferences.getInt("trainerCount", 0);
                        sharedPreferences.edit().putInt("trainerCount", count + 1).apply();
                    }
                    Toast.makeText(this, isEditMode ? "Trainer updated!" : "Trainer added!", Toast.LENGTH_LONG).show();
                    setResult(RESULT_OK, new Intent());
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}