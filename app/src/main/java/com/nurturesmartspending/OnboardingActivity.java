package com.nurturesmartspending;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);
        
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnSignUp = findViewById(R.id.btnSignUp);
        
        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (prefs.getBoolean("is_logged_in", false)) {
            navigateToMain();
            return;
        }
        
        btnLogin.setOnClickListener(v -> {
            navigateToSignIn();
        });
        
        btnSignUp.setOnClickListener(v -> {
            navigateToSignUp();
        });
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(OnboardingActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void navigateToSignIn() {
        Intent intent = new Intent(OnboardingActivity.this, SignInActivity.class);
        startActivity(intent);
        // Don't finish so user can come back
    }
    
    private void navigateToSignUp() {
        Intent intent = new Intent(OnboardingActivity.this, SignUpActivity.class);
        startActivity(intent);
        // Don't finish so user can come back
    }
}
