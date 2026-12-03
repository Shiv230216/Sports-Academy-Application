package com.spark.sportsacademy;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.onesignal.OneSignal;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class SignUpActivity extends AppCompatActivity {

    private EditText etAdminName, etAdminEmail, etAdminPhone, etAcademyId, etOtp;
    private TextInputLayout otpLayout;
    private Button btnSignUp;

    private DatabaseReference academiesRef, usersRef;
    private SharedPreferences sp;

    private String generatedOtp;
    private boolean isOtpSent = false;
    private String academyId;

    // 🔐 FIXED SENDER (APP EMAIL – MUST BE CONSTANT)
    private static final String APP_SENDER_EMAIL = "kalibyte.official@gmail.com";
    private static final String APP_SENDER_PASSWORD = "ukqt bzbo cscr ertb";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        etAcademyId = findViewById(R.id.etAcademyId);
        etAdminName = findViewById(R.id.etAdminName);
        etAdminEmail = findViewById(R.id.etAdminEmail);
        etAdminPhone = findViewById(R.id.etAdminPhone);
        etOtp = findViewById(R.id.etOtp);
        otpLayout = findViewById(R.id.otpLayout);
        btnSignUp = findViewById(R.id.btnSignUp);

        academiesRef = FirebaseDatabase.getInstance().getReference("academies");
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        sp = getSharedPreferences("academy_session", MODE_PRIVATE);

        academyId = generateRandomAcademyId();
        etAcademyId.setText(academyId);

        etAcademyId.setEnabled(false);

        btnSignUp.setOnClickListener(v -> {
            if (!isOtpSent) {
                sendOtp();
            } else {
                verifyOtpAndCreateAccount();
            }
        });
    }

    private String generateOtp() {
        return String.valueOf(100000 + new Random().nextInt(900000));
    }

    // ✉️ SEND OTP (EMAIL TAKEN FROM USER INPUT)
    private void sendOtp() {
        String name = etAdminName.getText().toString().trim();
        String userEmail = etAdminEmail.getText().toString().trim(); // 👈 USER EMAIL
        String phone = etAdminPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etAdminName.setError("Required");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
            etAdminEmail.setError("Valid email");
            return;
        }
        if (phone.length() != 10) {
            etAdminPhone.setError("10 digit number");
            return;
        }

        generatedOtp = generateOtp();

        // ✅ OTP SENT TO USER ENTERED EMAIL
        sendOtpEmail(userEmail, generatedOtp);

        otpLayout.setVisibility(View.VISIBLE);
        btnSignUp.setText("Verify OTP");
        isOtpSent = true;
    }

    // 📧 EMAIL METHOD (FROM APP → TO USER)
    private void sendOtpEmail(String userEmail, String otp) {

        new Thread(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");

                Session session = Session.getInstance(props,
                        new Authenticator() {
                            @Override
                            protected PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(
                                        APP_SENDER_EMAIL,
                                        APP_SENDER_PASSWORD
                                );
                            }
                        });

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(APP_SENDER_EMAIL)); // 👈 APP EMAIL
                message.setRecipients(
                        Message.RecipientType.TO,
                        InternetAddress.parse(userEmail) // 👈 USER EMAIL
                );
                message.setSubject("Sports Academy OTP Verification");
                message.setText(
                        "Hello,\n\n" +
                                "Your OTP is: " + otp + "\n\n" +
                                "Do not share this OTP.\n\n" +
                                "Thanks,\nSports Academy Team"
                );

                Transport.send(message);

                runOnUiThread(() ->
                        Toast.makeText(this,
                                "OTP sent to " + userEmail,
                                Toast.LENGTH_LONG).show()
                );

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Email failed: Check App Password",
                                Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private void verifyOtpAndCreateAccount() {
        if (!etOtp.getText().toString().trim().equals(generatedOtp)) {
            etOtp.setError("Invalid OTP");
            return;
        }

        createAcademyAndUser(
                academyId,
                etAdminName.getText().toString(),
                etAdminEmail.getText().toString(),
                etAdminPhone.getText().toString()
        );
    }

    private String generateRandomAcademyId() {
        return "ACADEMY_" + (100000 + new Random().nextInt(900000));
    }

    private void createAcademyAndUser(String academyId, String name, String email, String phone) {

        DatabaseReference academyRef = academiesRef.child(academyId);
        DatabaseReference userRef = usersRef.child(phone);

        Map<String, Object> academyData = new HashMap<>();
        academyData.put("name", name + "'s Academy");
        academyData.put("adminEmail", email);
        academyData.put("adminPhone", phone);

        Map<String, Object> userData = new HashMap<>();
        userData.put("name", name);
        userData.put("email", email);
        userData.put("phone", phone);
        userData.put("academyId", academyId);
        userData.put("role", "admin");

        academyRef.setValue(academyData).addOnSuccessListener(aVoid ->
                userRef.setValue(userData).addOnSuccessListener(aVoid1 -> {

                    SharedPreferences.Editor ed = sp.edit();
                    ed.putString("academyId", academyId);
                    ed.putString("userId", phone);
                    ed.putString("email", email);
                    ed.putString("phone", phone);
                    ed.putString("role", "admin");
                    ed.apply();

                    try {
                        OneSignal.login(phone);
                        OneSignal.getUser().addTag("role", "admin");
                    } catch (Exception ignored) {}

                    Toast.makeText(this,
                            "Account Created Successfully",
                            Toast.LENGTH_LONG).show();

                    startActivity(new Intent(this, Dashboard.class)
                            .putExtra("academyId", academyId));
                    finish();
                })
        );
    }
}
