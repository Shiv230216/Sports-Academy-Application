package com.spark.sportsacademy;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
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
import com.spark.sportsacademy.Adapter.MiscFeeListAdapter;
import com.spark.sportsacademy.Model.MiscFeeModel;

import java.util.ArrayList;
import java.util.List;

public class MiscFeeListActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvMiscFeeList;
    private MiscFeeListAdapter adapter;
    private List<MiscFeeModel> feeList;
    private DatabaseReference feesRef;
    private String academyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_misc_fee_list);

        // Sync Status Bar color to carbon black
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black
        }

        // Get academyId
        SharedPreferences prefs = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = prefs.getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnBack = findViewById(R.id.btn_back);
        rvMiscFeeList = findViewById(R.id.rvMiscFeeList);

        btnBack.setOnClickListener(v -> finish());

        feeList = new ArrayList<>();
        adapter = new MiscFeeListAdapter(this, feeList, new MiscFeeListAdapter.OnActionClickListener() {
            @Override
            public void onEdit(MiscFeeModel fee) {
                // Open AddMiscFeeActivity in edit mode
                Intent intent = new Intent(MiscFeeListActivity.this, AddMiscFeeActivity.class);
                intent.putExtra("isEditMode", true);
                intent.putExtra("feeTitleKey", fee.getId()); // Using ID field to store the Title Key
                startActivity(intent);
            }

            @Override
            public void onDelete(MiscFeeModel fee) {
                confirmDelete(fee);
            }
        });

        rvMiscFeeList.setLayoutManager(new LinearLayoutManager(this));
        rvMiscFeeList.setAdapter(adapter);

        feesRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");

        loadFees();
    }

    private void loadFees() {
        feesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                feeList.clear();
                // Structure: fees/miscfee/{TitleKey}/{PlayerPhone}/...
                // We want to list unique TitleKeys.
                // We'll take the first child of each TitleKey to get display details.

                for (DataSnapshot titleSnap : snapshot.getChildren()) {
                    String titleKey = titleSnap.getKey();
                    if (titleKey == null) continue;

                    // Get first child to check academyId and details
                    for (DataSnapshot playerSnap : titleSnap.getChildren()) {
                        MiscFeeModel model = playerSnap.getValue(MiscFeeModel.class);
                        if (model != null) {
                            // Check Academy ID filter
                            if (academyId.equals(model.getAcademyId())) {
                                // Use the titleKey as the ID for our list item so we know what to edit/delete
                                model.setId(titleKey); 
                                feeList.add(model);
                                break; // Only need one representative per TitleKey
                            }
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MiscFeeListActivity.this, "Failed to load fees", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(MiscFeeModel fee) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Fee")
                .setMessage("Are you sure you want to delete '" + fee.getTitle() + "'? This will remove it for ALL assigned players.")
                .setPositiveButton("Delete", (dialog, which) -> deleteFee(fee.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteFee(String titleKey) {
        if (titleKey == null) return;
        feesRef.child(titleKey).removeValue()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Fee Deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show());
    }
}
