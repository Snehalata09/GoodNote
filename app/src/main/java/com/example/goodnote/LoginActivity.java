package com.example.goodnote;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEdit, passwordEdit;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        emailEdit = findViewById(R.id.loginEmail);
        passwordEdit = findViewById(R.id.loginPassword);
        MaterialButton loginBtn = findViewById(R.id.loginButton);
        TextView registerLink = findViewById(R.id.goToRegister);
        TextView forgotPasswordLink = findViewById(R.id.forgotPasswordLink);

        // Fetch UI elements for animation
        ImageView logo = findViewById(R.id.loginLogo);
        TextView welcomeTitle = findViewById(R.id.loginWelcomeTitle);
        TextView subtitle = findViewById(R.id.loginSubtitle);
        View passwordContainer = emailEdit;
        if (passwordEdit.getParent() instanceof View) {
            passwordContainer = (View) passwordEdit.getParent();
        }

        // Check if there's any status message passed from MainActivity (e.g. after Renew Password)
        String statusMessage = getIntent().getStringExtra("message");
        if (statusMessage != null) {
            Toast.makeText(this, statusMessage, Toast.LENGTH_LONG).show();
            
            // Prefill email if provided
            String prefilledEmail = getIntent().getStringExtra("email");
            if (prefilledEmail != null) {
                emailEdit.setText(prefilledEmail);
            }
        }

        // Apply Entrance Animations (Staggered)
        AnimationHelper.popIn(logo, 100);
        AnimationHelper.slideInFromBottom(welcomeTitle, 200);
        AnimationHelper.slideInFromBottom(subtitle, 300);
        AnimationHelper.slideInFromBottom(emailEdit, 400);
        AnimationHelper.slideInFromBottom(passwordContainer, 500);
        AnimationHelper.slideInFromBottom(forgotPasswordLink, 600);
        AnimationHelper.slideInFromBottom(loginBtn, 700);
        AnimationHelper.slideInFromBottom(registerLink, 800);

        // Apply Tactile Touch Animations
        AnimationHelper.addPressEffect(loginBtn);
        AnimationHelper.addPressEffect(registerLink);
        AnimationHelper.addPressEffect(forgotPasswordLink);

        loginBtn.setOnClickListener(v -> {
            String email = emailEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Simple check if user entered just a name, append domain
            if (!email.contains("@")) {
                email = email.toLowerCase().replace(" ", "") + "@goodnote.com";
            }

            // Interactive state: disable button while logging in
            loginBtn.setEnabled(false);
            loginBtn.setText("Logging in...");

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        loginBtn.setEnabled(true);
                        loginBtn.setText(R.string.login_btn);
                        if (task.isSuccessful()) {
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

        registerLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        forgotPasswordLink.setOnClickListener(v -> {
            String enteredEmail = emailEdit.getText().toString().trim();
            if (!enteredEmail.contains("@") && !enteredEmail.isEmpty()) {
                enteredEmail = enteredEmail.toLowerCase().replace(" ", "") + "@goodnote.com";
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
            builder.setTitle(R.string.reset_password);
            builder.setMessage(R.string.enter_email);

            final EditText input = new EditText(LoginActivity.this);
            input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            input.setText(enteredEmail);
            input.setPadding(50, 30, 50, 30);
            builder.setView(input);

            builder.setPositiveButton(R.string.send, (dialog, which) -> {
                String email = input.getText().toString().trim();
                if (!email.contains("@") && !email.isEmpty()) {
                    email = email.toLowerCase().replace(" ", "") + "@goodnote.com";
                }

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(LoginActivity.this, R.string.email_empty_error, Toast.LENGTH_SHORT).show();
                    return;
                }

                final String finalEmail = email;
                mAuth.sendPasswordResetEmail(finalEmail)
                        .addOnCompleteListener(resetTask -> {
                            if (resetTask.isSuccessful()) {
                                Toast.makeText(LoginActivity.this, "Password reset email sent to " + finalEmail, Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(LoginActivity.this, "Failed: " + resetTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            });
            builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.cancel());
            builder.show();
        });
    }
}