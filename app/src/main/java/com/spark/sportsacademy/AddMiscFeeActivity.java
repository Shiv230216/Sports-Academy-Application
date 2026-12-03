package com.spark.sportsacademy;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.PlayerSelectionAdapter;
import com.spark.sportsacademy.Model.MiscFeeModel;
import com.spark.sportsacademy.Model.PlayerModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddMiscFeeActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView btnManage; // Changed to TextView for text button or ImageView if icon
    private EditText editFeeTitle, editFeeAmount, editFeeDescription, editDate;
    private RadioGroup radioGroupPlayerSelection;
    private RadioButton radioAllPlayers, radioSelectPlayers, radioAgeSelection;
    private LinearLayout playerSelectionContainer, ageGroupContainer;
    private Spinner spinnerAgeGroup;
    private RecyclerView rvPlayerSelection;
    private TextView textSelectedCount, screenTitle;
    private Button buttonAddFee, buttonCancel;
    
    private Calendar calendar = Calendar.getInstance();
    private String academyId;
    private List<PlayerModel> playerList;
    private PlayerSelectionAdapter playerSelectionAdapter;
    private DatabaseReference playersRef, feesRef;
    
    // Edit Mode Variables
    private boolean isEditMode = false;
    private String editFeeKey = "";
    private List<String> existingPlayerPhones = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_misc_fee);

        // Sync Status Bar color to carbon black
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black
        }

        // Get academyId
        SharedPreferences prefs = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = prefs.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initViews();
        setupFirebase();
        setupListeners();
        
        // Check for Edit Mode
        isEditMode = getIntent().getBooleanExtra("isEditMode", false);
        if (isEditMode) {
            editFeeKey = getIntent().getStringExtra("feeTitleKey");
            setupEditMode();
        } else {
            updateDateDisplay();
            loadPlayers();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnManage = findViewById(R.id.btn_manage); // Will add this ID to XML
        screenTitle = findViewById(R.id.screen_title);
        
        editFeeTitle = findViewById(R.id.edit_fee_title);
        editFeeAmount = findViewById(R.id.edit_fee_amount);
        editFeeDescription = findViewById(R.id.edit_fee_description);
        editDate = findViewById(R.id.edit_date);
        buttonAddFee = findViewById(R.id.button_add_fee);
        buttonCancel = findViewById(R.id.button_cancel);
        
        radioGroupPlayerSelection = findViewById(R.id.radio_group_player_selection);
        radioAllPlayers = findViewById(R.id.radio_all_players);
        radioSelectPlayers = findViewById(R.id.radio_select_players);
        radioAgeSelection = findViewById(R.id.radio_age_selection);
        playerSelectionContainer = findViewById(R.id.player_selection_container);
        ageGroupContainer = findViewById(R.id.age_group_spinner_container);
        spinnerAgeGroup = findViewById(R.id.spinner_age_group);
        rvPlayerSelection = findViewById(R.id.rv_player_selection);
        textSelectedCount = findViewById(R.id.text_selected_count);
        
        setupAgeSpinner();
        
        // Setup RecyclerView for inline list
        playerList = new ArrayList<>();
        rvPlayerSelection.setLayoutManager(new LinearLayoutManager(this));
        playerSelectionAdapter = new PlayerSelectionAdapter(this, playerList, count -> {
            textSelectedCount.setText(count + " player" + (count != 1 ? "s" : "") + " selected");
        });
        rvPlayerSelection.setAdapter(playerSelectionAdapter);
    }

    private void setupFirebase() {
        playersRef = FirebaseDatabase.getInstance().getReference("Players");
        feesRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        buttonCancel.setOnClickListener(v -> finish());
        
        // Open Manage List
        btnManage.setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, MiscFeeListActivity.class));
        });

        editDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateDisplay();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        radioGroupPlayerSelection.setOnCheckedChangeListener((group, checkedId) -> {
            playerSelectionContainer.setVisibility(checkedId == R.id.radio_select_players ? View.VISIBLE : View.GONE);
            ageGroupContainer.setVisibility(checkedId == R.id.radio_age_selection ? View.VISIBLE : View.GONE);
        });

        buttonAddFee.setOnClickListener(v -> saveMiscFee());
    }

    private void setupAgeSpinner() {
        String[] ageGroups = {"U-10", "U-12", "U-14", "U-16", "U-18", "senior"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this,
                R.layout.spinner_item, ageGroups);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerAgeGroup.setAdapter(adapter);
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editDate.setText(sdf.format(calendar.getTime()));
    }
    
    private void setupEditMode() {
        screenTitle.setText("Edit Miscellaneous Fee");
        buttonAddFee.setText("Update Fee");
        editFeeTitle.setEnabled(false); // Key cannot be changed easily
        
        // Load data
        feesRef.child(editFeeKey).addListenerForSingleValueEvent(new ValueEventListener() {
             @Override
             public void onDataChange(@NonNull DataSnapshot snapshot) {
                 if (!snapshot.exists()) {
                     Toast.makeText(AddMiscFeeActivity.this, "Fee record not found", Toast.LENGTH_SHORT).show();
                     finish();
                     return;
                 }
                 
                 boolean first = true;
                 existingPlayerPhones.clear();
                 
                 for (DataSnapshot child : snapshot.getChildren()) {
                     MiscFeeModel model = child.getValue(MiscFeeModel.class);
                     if (model != null) {
                         if (first) {
                             editFeeTitle.setText(model.getTitle());
                             editFeeAmount.setText(model.getAmount());
                             editFeeDescription.setText(model.getDescription());
                             editDate.setText(model.getDate());
                             try {
                                 calendar.setTime(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(model.getDate()));
                             } catch (Exception e) {}
                             first = false;
                         }
                         existingPlayerPhones.add(model.getPlayerPhone());
                     }
                 }
                 
                 loadPlayers(); // Load and then apply selection
             }

             @Override
             public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadPlayers() {
        playersRef.orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        playerList.clear();

                        for (DataSnapshot ds : snapshot.getChildren()) {

                            PlayerModel player = new PlayerModel();
                            player.setId(ds.child("id").getValue(String.class));
                            player.setName(ds.child("name").getValue(String.class));
                            player.setGuardianName(ds.child("guardianName").getValue(String.class));
                            player.setAgeGroup(ds.child("ageGroup").getValue(String.class));
                            
                            Object phoneObj = ds.child("phone").getValue();
                            if (phoneObj != null) player.setPhone(String.valueOf(phoneObj));
                            
                            // Other fields if needed by adapter...
                            
                            // Edit Mode: Check selection
                            if (isEditMode && existingPlayerPhones.contains(player.getPhone())) {
                                player.setSelected(true);
                            }

                            playerList.add(player);
                        }

                        playerSelectionAdapter.notifyDataSetChanged();
                        
                        // If edit mode and not all players selected, show custom selection
                        if (isEditMode) {
                            if (existingPlayerPhones.size() < playerList.size()) {
                                radioSelectPlayers.setChecked(true);
                                playerSelectionAdapter.updateSelectionCounts(); // Manually trigger count update
                            } else {
                                radioAllPlayers.setChecked(true);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AddMiscFeeActivity.this, "Failed to load players", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void saveMiscFee() {
        String title = editFeeTitle.getText().toString().trim();
        String amount = editFeeAmount.getText().toString().trim();
        String description = editFeeDescription.getText().toString().trim();
        String date = editDate.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            editFeeTitle.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(amount)) {
            editFeeAmount.setError("Required");
            return;
        }

        boolean isForAll = radioAllPlayers.isChecked();
        boolean isByAge = radioAgeSelection.isChecked();
        List<String> targetPhones = new ArrayList<>();

        if (isForAll) {
            for (PlayerModel p : playerList) {
                if (p.getPhone() != null && !p.getPhone().isEmpty()) {
                    targetPhones.add(p.getPhone());
                }
            }
        } else if (isByAge) {
            String selectedAge = spinnerAgeGroup.getSelectedItem().toString();
            for (PlayerModel p : playerList) {
                if (selectedAge.equalsIgnoreCase(p.getAgeGroup()) && p.getPhone() != null && !p.getPhone().isEmpty()) {
                    targetPhones.add(p.getPhone());
                }
            }
            if (targetPhones.isEmpty()) {
                Toast.makeText(this, "No players found in age group: " + selectedAge, Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            targetPhones = playerSelectionAdapter.getSelectedPlayerPhones();
            if (targetPhones.isEmpty()) {
                Toast.makeText(this, "Please select at least one player", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Get month in yyyy-MM format
        String month = String.format(Locale.getDefault(), "%04d-%02d", 
                calendar.get(Calendar.YEAR), 
                calendar.get(Calendar.MONTH) + 1);

        long timestamp = System.currentTimeMillis();
        
        String safeTitle = isEditMode ? editFeeKey : title.replaceAll("[.#$\\[\\]]", "").trim();
        if (safeTitle.isEmpty()) safeTitle = "Untitled_Fee_" + timestamp;

        DatabaseReference titleRef = feesRef.child(safeTitle);

        int totalTargets = targetPhones.size();
        final int[] savedCount = {0};
        
        // Progress
        android.app.ProgressDialog pd = new android.app.ProgressDialog(this);
        pd.setMessage(isEditMode ? "Updating..." : "Saving...");
        pd.show();
        
        // Strategy: CLEAR existing node then re-add. Safest for "Update" involving list changes.
        // Or if we want to preserve unknown child keys? No, this is a controlled structure.
        final List<String> finalTargetPhones = targetPhones;
        final String finalSafeTitle = safeTitle;
        titleRef.removeValue().addOnCompleteListener(task -> {
            
             for (String phone : finalTargetPhones) {
                DatabaseReference userFeeRef = titleRef.child(phone);

                Map<String, Object> feeData = new HashMap<>();
                feeData.put("id", finalSafeTitle + "_" + phone);
                feeData.put("title", title);
                feeData.put("amount", amount);
                feeData.put("description", description);
                feeData.put("date", date);
                feeData.put("month", month);
                feeData.put("academyId", academyId);
                feeData.put("playerPhone", phone);
                feeData.put("timestamp", timestamp);
                feeData.put("type", "Miscellaneous Fee");
                feeData.put("status", "Pending");

                userFeeRef.setValue(feeData)
                        .addOnSuccessListener(aVoid -> {
                            savedCount[0]++;
                            if (savedCount[0] == totalTargets) {
                                pd.dismiss();
                                Toast.makeText(AddMiscFeeActivity.this, 
                                    isEditMode ? "Fee Updated Successfully" : "Fee Added Successfully", 
                                    Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        });
            }
        });
    }
}
