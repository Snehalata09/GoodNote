package com.example.goodnote;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameEdit, emailEdit, passwordEdit, confirmPasswordEdit;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        nameEdit = findViewById(R.id.regName);
        emailEdit = findViewById(R.id.regEmail);
        passwordEdit = findViewById(R.id.regPassword);
        confirmPasswordEdit = findViewById(R.id.regConfirmPassword);
        MaterialButton regBtn = findViewById(R.id.registerButton);
        TextView loginLink = findViewById(R.id.goToLogin);

        // Fetch views for animation
        android.widget.ImageView logo = findViewById(R.id.registerLogo);
        android.widget.TextView title = findViewById(R.id.registerTitle);
        android.widget.TextView subtitle = findViewById(R.id.registerSubtitle);
        android.view.View passContainer = passwordEdit;
        if (passwordEdit.getParent() instanceof android.view.View) {
            passContainer = (android.view.View) passwordEdit.getParent();
        }
        android.view.View confirmPassContainer = confirmPasswordEdit;
        if (confirmPasswordEdit.getParent() instanceof android.view.View) {
            confirmPassContainer = (android.view.View) confirmPasswordEdit.getParent();
        }

        // Apply Entrance Animations (Staggered)
        AnimationHelper.popIn(logo, 100);
        AnimationHelper.slideInFromBottom(title, 200);
        AnimationHelper.slideInFromBottom(subtitle, 300);
        AnimationHelper.slideInFromBottom(nameEdit, 400);
        AnimationHelper.slideInFromBottom(emailEdit, 500);
        AnimationHelper.slideInFromBottom(passContainer, 600);
        AnimationHelper.slideInFromBottom(confirmPassContainer, 700);
        AnimationHelper.slideInFromBottom(regBtn, 800);
        AnimationHelper.slideInFromBottom(loginLink, 900);

        // Apply Press Animation
        AnimationHelper.addPressEffect(regBtn);
        AnimationHelper.addPressEffect(loginLink);

        regBtn.setOnClickListener(v -> {
            String name = nameEdit.getText().toString().trim();
            String email = emailEdit.getText().toString().trim();
            String pass = passwordEdit.getText().toString().trim();
            String confirmPass = confirmPasswordEdit.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidPassword(pass)) {
                Toast.makeText(this, getString(R.string.password_criteria_error), Toast.LENGTH_LONG).show();
                return;
            }

            // Interactive state: disable button while registering
            regBtn.setEnabled(false);
            regBtn.setText("Registering...");

            mAuth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String userId = mAuth.getCurrentUser().getUid();
                            Map<String, Object> user = new HashMap<>();
                            user.put("name", name);
                            user.put("email", email);

                            db.collection("users").document(userId).set(user)
                                    .addOnCompleteListener(dbTask -> {
                                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                        finish();
                                    });
                        } else {
                            regBtn.setEnabled(true);
                            regBtn.setText(R.string.register_btn);
                            String errorMsg = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                            if (errorMsg.contains("CONFIGURATION_NOT_FOUND")) {
                                Toast.makeText(this, "Firebase Configuration Error: Please check SHA-1 in Firebase Console and ensure Android Device Check/Recaptcha is enabled.", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        });

        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private boolean isValidPassword(String password) {
        // Regex for: at least one letter, one number, and one special character
        String passwordPattern = "^(?=.*[a-zA-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).+$";
        return password.matches(passwordPattern);
    }
}