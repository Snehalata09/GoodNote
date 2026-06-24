package com.example.goodnote;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Ensure user is logged in
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Find Views for Animation & Press Effects
        View headerLayout = findViewById(R.id.mainHeaderLayout);
        View subtitle = findViewById(R.id.mainSubtitle);
        View eduCard = findViewById(R.id.eduction);
        View busCard = findViewById(R.id.business);
        View socCard = findViewById(R.id.social);
        View artCard = findViewById(R.id.Articles);
        View logoutBtn = findViewById(R.id.logoutButton);

        // Apply Entry Animations (Staggered)
        AnimationHelper.slideInFromBottom(headerLayout, 100);
        AnimationHelper.slideInFromBottom(subtitle, 200);
        AnimationHelper.popIn(eduCard, 300);
        AnimationHelper.popIn(busCard, 450);
        AnimationHelper.popIn(socCard, 600);
        AnimationHelper.popIn(artCard, 750);

        // Apply Tactile Touch Effects
        AnimationHelper.addPressEffect(eduCard);
        AnimationHelper.addPressEffect(busCard);
        AnimationHelper.addPressEffect(socCard);
        AnimationHelper.addPressEffect(artCard);
        AnimationHelper.addPressEffect(logoutBtn);

        // Education Click
        eduCard.setOnClickListener(v -> openNotes("Education"));

        // Business Click
        busCard.setOnClickListener(v -> openNotes("Business"));

        // Social Click
        socCard.setOnClickListener(v -> openNotes("Social"));

        // Articles Click
        artCard.setOnClickListener(v -> openNotes("Articles"));

        // Logout Button Click (In front of title)
        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_renew_password) {
            com.google.firebase.auth.FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                String email = user.getEmail();
                if (email != null) {
                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                            .addOnCompleteListener(task -> {
                                FirebaseAuth.getInstance().signOut();
                                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                                intent.putExtra("message", "Password reset email sent to " + email + ". Please check your email to renew your password.");
                                intent.putExtra("email", email);
                                startActivity(intent);
                                finish();
                            });
                }
            }
            return true;
        } else if (item.getItemId() == R.id.action_share) {
            shareApp();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_message));
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void openNotes(String category) {
        Intent intent = new Intent(MainActivity.this, NotesActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }
}