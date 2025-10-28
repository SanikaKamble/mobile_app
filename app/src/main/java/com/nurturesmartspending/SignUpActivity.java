package com.nurturesmartspending;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.EditText;

public class SignUpActivity extends AppCompatActivity {
    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnSignUp;
    private TextView tvSignIn;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvSignIn = findViewById(R.id.tvSignIn);
        
        btnSignUp.setOnClickListener(v -> handleSignUp());
        
        tvSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
            startActivity(intent);
        });
    }
    
    private void handleSignUp() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        
        // Validation
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        
        if (!isValidEmail(email)) {
            etEmail.setError("Invalid email format");
            return;
        }
        
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            return;
        }
        
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }
        
        // Simulate successful signup
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        // Store user info but don't set as logged in yet
        editor.putString("user_name", name);
        editor.putString("user_email", email);
        editor.putBoolean("account_created", true);
        editor.apply();
        
        Toast.makeText(this, "Account created successfully! Please sign in.", Toast.LENGTH_SHORT).show();
        navigateToSignIn(email);
    }
    
    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    private void navigateToSignIn(String email) {
        Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
        // Pass email to pre-fill the sign in form
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}

