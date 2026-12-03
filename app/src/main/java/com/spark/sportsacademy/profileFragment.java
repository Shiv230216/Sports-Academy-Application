package com.spark.sportsacademy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.onesignal.OneSignal;

import java.util.UUID;

public class profileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";

    // UI
    private EditText tvUserName, editPhoneNumber;
    private TextView tvUserEmail, tvUserRoleLabel;
    private View buttonLogout;
    private ImageView profileImage, btnChangePhoto, btnEditProfile,btnEditAccount;

    // Data
    private SharedPreferences sp;
    private DatabaseReference userRef;
    private StorageReference storageRef;

    private String currentEmail, currentPhone, currentRole, academyId;

    // Launchers
    private ActivityResultLauncher<String> imagePickerLauncher;
    private ActivityResultLauncher<Intent> editProfileLauncher;

    public profileFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initViews(view);
        initSession();
        initFirebase();
        setupImagePicker();
        setupClicks();

        loadUserData();

        return view;
    }

    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tv_username);
        editPhoneNumber = view.findViewById(R.id.edit_phone_number);
        tvUserEmail = view.findViewById(R.id.tv_email);
        tvUserRoleLabel = view.findViewById(R.id.tv_user_role_label);

        profileImage = view.findViewById(R.id.profile_image);
        btnChangePhoto = view.findViewById(R.id.btn_change_photo);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        buttonLogout = view.findViewById(R.id.button_logout);

        btnEditAccount = view.findViewById(R.id.btn_edit_account);

    }


    private void initSession() {
        if (getContext() == null) return;

        sp = getContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        currentPhone = sp.getString("phone", "");
        currentRole = sp.getString("role", "user");
        academyId = sp.getString("academyId", "");
        currentEmail = sp.getString("email", "");

        tvUserEmail.setText(currentEmail);
        editPhoneNumber.setText(currentPhone);
    }

    private void initFirebase() {
        storageRef = FirebaseStorage.getInstance().getReference();
        userRef = FirebaseDatabase.getInstance().getReference(getNodePathForRole());
    }

    private void setupImagePicker() {
        imagePickerLauncher =
                registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                    if (uri == null || !isAdded()) return;

                    // Preview immediately
                    Glide.with(this)
                            .load(uri)
                            .circleCrop()
                            .placeholder(R.drawable.ic_profile)
                            .into(profileImage);

                    uploadProfileImage(uri);
                });
    }


    // Trainer object for navigation
    private com.spark.sportsacademy.Model.Trainer currentTrainer;

    private void setupClicks() {

        View.OnClickListener photoClick = v -> imagePickerLauncher.launch("image/*");
        profileImage.setOnClickListener(photoClick);
        btnChangePhoto.setOnClickListener(photoClick);

        // btnEditProfile (Toolbar) -> Opens "The Profile" (TrainerDetailsActivity)
        btnEditProfile.setOnClickListener(v -> {
            if (!isAdded()) return;
            if (currentRole.equals("trainer") && currentTrainer != null) {
                Intent intent = new Intent(getContext(), TrainerDetailsActivity.class);
                intent.putExtra("trainer", currentTrainer);
                startActivity(intent);
            } else {
                 // If not a trainer or data not loaded, fallback to EditProfile or do nothing
                 // For now, let's just open EditProfile if user is not trainer, or Toast
                 if (currentRole.equals("trainer")) {
                     Toast.makeText(getContext(), "Loading profile...", Toast.LENGTH_SHORT).show();
                 } else {
                     // If user is not trainer, maybe they just want to edit profile? 
                     // But user specifically separated "profile edit" and "btn_edit_account".
                     // We will leave this as Trainer specific for now based on context.
                 }
            }
        });

        // btnEditAccount (Account Section) -> Opens EditProfileActivity
        btnEditAccount.setOnClickListener(v -> {
            if (!isAdded()) return;
            Intent intent = new Intent(getContext(), EditProfileActivity.class);
            editProfileLauncher.launch(intent);
        });

        buttonLogout.setOnClickListener(v -> logoutUser());

        editProfileLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                        loadUserData();
                    }
                });
    }


    private void loadUserData() {
        if (currentPhone.isEmpty()) return;

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded() || getContext() == null) return;

                if (!snapshot.exists()) return;



                String name = snapshot.child("name").getValue(String.class);
                String phone = snapshot.child("phone").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);
                String profileUrl = snapshot.child("profileUrl").getValue(String.class);

                if (name != null) tvUserName.setText(name);
                if (phone != null) editPhoneNumber.setText(phone);
                if (email != null) tvUserEmail.setText(email);

                tvUserEmail.setText(currentEmail);
                editPhoneNumber.setText(currentPhone);

                // ✅ SET ROLE LABEL HERE
                tvUserRoleLabel.setText(currentRole);

                if (profileUrl != null && !profileUrl.isEmpty()) {
                    loadProfileImage(profileUrl);
                }

                // If Trainer, parse full object
                if (currentRole.equals("trainer")) {
                    try {
                        currentTrainer = snapshot.getValue(com.spark.sportsacademy.Model.Trainer.class);
                        // Make edit profile button visible for trainers
                        btnEditProfile.setVisibility(View.VISIBLE);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing trainer: " + e.getMessage());
                    }
                } else {
                    btnEditProfile.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, error.getMessage());
            }
        });
    }

    private void loadProfileImage(String url) {
        if (!isAdded()) return;

        Glide.with(this)
                .load(url)
                .circleCrop()
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.btnborder)
                .skipMemoryCache(true)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .into(profileImage);
    }


    private void uploadProfileImage(Uri imageUri) {
        if (!isAdded()) return;

        String fileName = "profile_" + currentPhone + "_" + UUID.randomUUID() + ".jpg";
        StorageReference imageRef = storageRef.child("profile_images/" + fileName);

        imageRef.putFile(imageUri)
                .addOnSuccessListener(task ->
                        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            if (!isAdded()) return;

                            String url = uri.toString();
                            userRef.child("profileUrl").setValue(url);
                            loadProfileImage(url);
                            sp.edit().putString("profileUrl", url).apply();
                        })
                );
    }

    private void logoutUser() {
        if (!isAdded()) return;

        OneSignal.logout();
        sp.edit().clear().apply();

        Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private String getNodePathForRole() {
        switch (currentRole) {
            case "trainer":
                return "Trainers/" + currentPhone;
            case "academy":
                return "academies/" + academyId;
            default:
                return "Users/" + currentPhone;
        }
    }
}
