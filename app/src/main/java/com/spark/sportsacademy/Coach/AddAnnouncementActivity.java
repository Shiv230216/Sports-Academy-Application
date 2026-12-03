package com.spark.sportsacademy.Coach;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.spark.sportsacademy.Model.AnnouncementModel;
import com.spark.sportsacademy.R;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.net.ssl.HttpsURLConnection;

public class AddAnnouncementActivity extends AppCompatActivity {

    private EditText editTitle, editDescription;
    private TextView tvCharCount;
    private MaterialButton btnPublish, btnCancel;
    private ImageView imgPreview, imgRemove;
    private LinearLayout layoutSelectImagePlaceholder;
    private MaterialCardView cardImageSelection;
    private Uri selectedImageUri;
    private ActivityResultLauncher<String> imagePickerLauncher;

    // ╔══════════════════════════════════════════════════════════
    // ║                YOUR ONESIGNAL KEYS (REPLACE THESE)
    // ╚══════════════════════════════════════════════════════════
    private static final String ONESIGNAL_APP_ID = com.spark.sportsacademy.BuildConfig.ONESIGNAL_APP_ID;
    private static final String ONESIGNAL_REST_API_KEY = com.spark.sportsacademy.BuildConfig.ONESIGNAL_REST_API_KEY;

    // ╔══════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_announcement);

        // Set status bar color to match header
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1C1C1E"));
        }

        // ... all your findViewById and listeners (keep exactly as you have)

        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        tvCharCount = findViewById(R.id.tvCharCount);
        btnPublish = findViewById(R.id.btnPublish);
        btnCancel = findViewById(R.id.btnCancel);
        imgPreview = findViewById(R.id.imgPreview);
        imgRemove = findViewById(R.id.imgRemove);
        layoutSelectImagePlaceholder = findViewById(R.id.layoutSelectImagePlaceholder);
        cardImageSelection = findViewById(R.id.cardImageSelection);

        editDescription.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText(s.length() + " characters");
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                selectedImageUri = uri;
                imgPreview.setImageURI(uri);
                imgPreview.setVisibility(View.VISIBLE);
                imgRemove.setVisibility(View.VISIBLE);
                layoutSelectImagePlaceholder.setVisibility(View.GONE);
            }
        });

        cardImageSelection.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        imgRemove.setOnClickListener(v -> {
            selectedImageUri = null;
            imgPreview.setImageURI(null);
            imgPreview.setVisibility(View.GONE);
            imgRemove.setVisibility(View.GONE);
            layoutSelectImagePlaceholder.setVisibility(View.VISIBLE);
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnPublish.setOnClickListener(v -> publishAnnouncement());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void publishAnnouncement() {
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill title and description", Toast.LENGTH_SHORT).show();
            return;
        }

        btnPublish.setEnabled(false);
        btnPublish.setText("Publishing...");

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Notice");
        String id = ref.push().getKey();

        if (selectedImageUri != null) {
            StorageReference storageRef = FirebaseStorage.getInstance()
                    .getReference("Announcement_Images/" + id + ".jpg");

            storageRef.putFile(selectedImageUri)
                    .addOnSuccessListener(task -> storageRef.getDownloadUrl().addOnSuccessListener(uri ->
                            saveAnnouncement(ref, id, title, description, uri.toString())))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show();
                        resetButton();
                    });
        } else {
            saveAnnouncement(ref, id, title, description, null);
        }
    }

    private void saveAnnouncement(DatabaseReference ref, String id, String title, String description, String imageUrl) {
        String date = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(new Date());
        AnnouncementModel model = new AnnouncementModel(id, title, description, date, imageUrl);

        ref.child(id).setValue(model).addOnSuccessListener(aVoid -> {
            sendPushToStudentsAndGuardians(title, description);
            Toast.makeText(this, "Announcement sent to all students!", Toast.LENGTH_LONG).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show();
            resetButton();
        });
    }

    private void resetButton() {
        btnPublish.setEnabled(true);
        btnPublish.setText("Publish Announcement");
    }

    // ╔══════════════════════════════════════════════════════════
    // ║           SEND NOTIFICATION TO STUDENTS & GUARDIANS
    // ╚══════════════════════════════════════════════════════════
    private void sendPushToStudentsAndGuardians(String title, String message) {
        new Thread(() -> {
            try {
                URL url = new URL("https://onesignal.com/api/v1/notifications");
                HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setRequestProperty("Authorization", "Basic " + ONESIGNAL_REST_API_KEY);
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("app_id", ONESIGNAL_APP_ID);

                // OPTION 1: Send to all subscribed users (Most Common)
                JSONArray segments = new JSONArray();
                segments.put("All");
                json.put("included_segments", segments);


                JSONObject headings = new JSONObject();
                headings.put("en", title);
                json.put("headings", headings);

                JSONObject contents = new JSONObject();
                contents.put("en", message);
                json.put("contents", contents);

                JSONObject data = new JSONObject();
                data.put("type", "announcement");
                json.put("data", data);


                json.put("priority", 10); // High priority

                byte[] sendBytes = json.toString().getBytes("UTF-8");
                conn.setFixedLengthStreamingMode(sendBytes.length);
                conn.getOutputStream().write(sendBytes);

                int responseCode = conn.getResponseCode();

                BufferedReader br = new BufferedReader(new InputStreamReader(
                        (responseCode >= 200 && responseCode < 300) ? conn.getInputStream() : conn.getErrorStream()
                ));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line);
                String responseBody = response.toString();

              Log.d("OneSignalDebug", "Response Code: " + responseCode);
              Log.d("OneSignalDebug", "Response Body: " + responseBody);
              Log.d("OneSignalDebug", "Request: " + json.toString(2));

                runOnUiThread(() -> {
                    if (responseCode == 200 || responseCode == 201) {
                        Toast.makeText(AddAnnouncementActivity.this,
                                "✓ Notification sent: " + responseBody, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(AddAnnouncementActivity.this,
                                "✗ Error " + responseCode + ": " + responseBody, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(AddAnnouncementActivity.this,
                        "Network Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}