package com.nurturesmartspending;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.EditText;

public class SignInActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnSignIn;
    private TextView tvSignUp;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);
        
        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (prefs.getBoolean("is_logged_in", false)) {
            navigateToMain();
            return;
        }
        
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvSignUp = findViewById(R.id.tvSignUp);
        
        // Check if email was passed from SignUp activity
        String emailFromIntent = getIntent().getStringExtra("email");
        if (emailFromIntent != null && !emailFromIntent.isEmpty()) {
            etEmail.setText(emailFromIntent);
        }
        
        btnSignIn.setOnClickListener(v -> handleSignIn());
        
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(SignInActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }
    
    private void handleSignIn() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            return;
        }
        
        // Simple validation - in production, use proper authentication
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        
        // Simulate successful login - only now set as logged in
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String existingName = prefs.getString("user_name", "");
        String existingEmail = prefs.getString("user_email", "");
        
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("is_logged_in", true);
        editor.putString("user_email", email);
        
        // Only set name if it doesn't exist or if logging in with a different email (new session)
        if (existingName.isEmpty() || !existingEmail.equals(email)) {
            String nameFromEmail = email.split("@")[0];
            nameFromEmail = nameFromEmail.substring(0, 1).toUpperCase() + nameFromEmail.substring(1);
            editor.putString("user_name", nameFromEmail);
        } else {
            // Keep the existing name for this user
            editor.putString("user_name", existingName);
        }
        editor.apply();
        
        Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
        navigateToMain();
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(SignInActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}

