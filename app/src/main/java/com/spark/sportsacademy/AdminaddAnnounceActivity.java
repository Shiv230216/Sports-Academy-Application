package com.spark.sportsacademy;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import android.view.View;
import android.net.Uri;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.spark.sportsacademy.Model.AnnouncementModel;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

public class AdminaddAnnounceActivity extends AppCompatActivity {

    // ╔══════════════════════════════════════════════════════════
    // ║                YOUR ONESIGNAL KEYS (REPLACE THESE)
    // ╚══════════════════════════════════════════════════════════
    private static final String ONESIGNAL_APP_ID = BuildConfig.ONESIGNAL_APP_ID;
    private static final String ONESIGNAL_REST_API_KEY = BuildConfig.ONESIGNAL_REST_API_KEY;

    // ╔══════════════════════════════════════════════════════════

    private ImageView backButton, doneButton;
    private EditText inputTitle, inputDescription;
    private TextView charCount;
    private MaterialButton publishButton, cancelButton;

    // Image Selection
    private ImageView imgPreview, imgRemove;
    private LinearLayout layoutSelectImagePlaceholder;
    private MaterialCardView cardImageSelection;
    private Uri selectedImageUri;
    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_announceme);

        // Sync Status Bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        // Initialize Views
        inputTitle = findViewById(R.id.editTitle);
        inputDescription = findViewById(R.id.editDescription);
        charCount = findViewById(R.id.tvCharCount);
        publishButton = findViewById(R.id.btnPublish);
        cancelButton = findViewById(R.id.btnCancel);

        // Image Selection Views
        imgPreview = findViewById(R.id.imgPreview);
        imgRemove = findViewById(R.id.imgRemove);
        layoutSelectImagePlaceholder = findViewById(R.id.layoutSelectImagePlaceholder);
        cardImageSelection = findViewById(R.id.cardImageSelection);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarAddAnnouncement);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        
        doneButton = findViewById(R.id.imgCheckmark);

        // Character Counter
        inputDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                charCount.setText(s.length() + " characters");
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Initialize Image Picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        imgPreview.setImageURI(uri);
                        imgPreview.setVisibility(View.VISIBLE);
                        imgRemove.setVisibility(View.VISIBLE);
                        layoutSelectImagePlaceholder.setVisibility(View.GONE);
                    }
                }
        );

        cardImageSelection.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        imgRemove.setOnClickListener(v -> {
            selectedImageUri = null;
            imgPreview.setImageURI(null);
            imgPreview.setVisibility(View.GONE);
            imgRemove.setVisibility(View.GONE);
            layoutSelectImagePlaceholder.setVisibility(View.VISIBLE);
        });

        // Back Button handled by toolbar.setNavigationOnClickListener

        // Cancel Button
        cancelButton.setOnClickListener(v -> finish());

        // Done Button & Publish Button
        doneButton.setOnClickListener(v -> publishAnnouncement());
        publishButton.setOnClickListener(v -> publishAnnouncement());
    }

    private void publishAnnouncement() {

        String title = inputTitle.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();
        String currentDate = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(new Date());

        // ✅ GET academyId
        SharedPreferences prefs = getSharedPreferences("app", MODE_PRIVATE);
        String academyId = prefs.getString("academyId", "");

        if (academyId == null || academyId.isEmpty()) {
            Toast.makeText(this, "Academy ID not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (title.isEmpty()) {
            inputTitle.setError("Title is required");
            return;
        }

        if (description.isEmpty()) {
            inputDescription.setError("Description is required");
            return;
        }

        publishButton.setEnabled(false);
        publishButton.setText("Publishing...");
        if (doneButton != null) doneButton.setEnabled(false);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Notice");
        String id = ref.push().getKey();

        if (id == null) {
            Toast.makeText(this, "Error generating ID", Toast.LENGTH_SHORT).show();
            resetButton();
            return;
        }

        if (selectedImageUri != null) {
            StorageReference storageRef = FirebaseStorage.getInstance()
                    .getReference("Announcement_Images")
                    .child(id + ".jpg");

            storageRef.putFile(selectedImageUri)
                    .addOnSuccessListener(taskSnapshot ->
                            storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                saveAnnouncement(ref, id, title, description, currentDate, uri.toString(), academyId);
                            }))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show();
                        resetButton();
                    });

        } else {
            saveAnnouncement(ref, id, title, description, currentDate, null, academyId);
        }
    }

    private void saveAnnouncement(DatabaseReference ref, String id,
                                  String title, String description,
                                  String date, String imageUrl,
                                  String academyId) {

        AnnouncementModel model = new AnnouncementModel(id, title, description, date, imageUrl);

        ref.child(id).setValue(model).addOnSuccessListener(unused -> {

            // ✅ NOW academyId is available
            sendPushToStudentsAndGuardians(title, description, academyId);

            Toast.makeText(this, "✅ Announcement Published & Sent!", Toast.LENGTH_SHORT).show();
            finish();

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to save: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            resetButton();
        });
    }
    private void resetButton() {
        if (publishButton != null) {
            publishButton.setEnabled(true);
            publishButton.setText("Publish Announcement");
        }
        if (doneButton != null) doneButton.setEnabled(true);
    }

    // ╔══════════════════════════════════════════════════════════
    // ║           SEND NOTIFICATION TO STUDENTS & GUARDIANS
    // ╚══════════════════════════════════════════════════════════
    private void sendPushToStudentsAndGuardians(String title, String message, String academyId) {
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

                // ✅ FILTER BASED ON academy_id
                JSONArray filters = new JSONArray();

                JSONObject academyFilter = new JSONObject();
                academyFilter.put("field", "tag");
                academyFilter.put("key", "academyId");
                academyFilter.put("relation", "=");
                academyFilter.put("value", academyId);

                filters.put(academyFilter);

                json.put("filters", filters);

                // 🔹 Title
                JSONObject headings = new JSONObject();
                headings.put("en", title);
                json.put("headings", headings);

                // 🔹 Message
                JSONObject contents = new JSONObject();
                contents.put("en", message);
                json.put("contents", contents);

                // 🔹 Extra Data (optional)
                JSONObject data = new JSONObject();
                data.put("type", "announcement");
                json.put("data", data);

                byte[] sendBytes = json.toString().getBytes("UTF-8");
                conn.setFixedLengthStreamingMode(sendBytes.length);
                conn.getOutputStream().write(sendBytes);

                int responseCode = conn.getResponseCode();

                BufferedReader br = new BufferedReader(new InputStreamReader(
                        (responseCode >= 200 && responseCode < 300)
                                ? conn.getInputStream()
                                : conn.getErrorStream()
                ));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }

                String responseBody = response.toString();

                runOnUiThread(() -> {
                    if (responseCode == 200 || responseCode == 201) {
                        Toast.makeText(this, "✅ Notification sent to this academy only!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "❌ Error: " + responseBody, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Push failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }}
