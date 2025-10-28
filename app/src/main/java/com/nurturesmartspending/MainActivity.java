package com.nurturesmartspending;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextView tvTotalExpenses, tvTotalIncome, tvNetBalance, tvBudgetAlert, tvUserName, tvUserEmail;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        setContentView(R.layout.activity_main);
        
        // Check if user is logged in
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (!prefs.getBoolean("is_logged_in", false)) {
            navigateToOnboarding();
            return;
        }

        db = new DatabaseHelper(this);
        
        // Initialize challenges for this user if not already done
        db.initializeDefaultChallengesForUser();

        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvNetBalance = findViewById(R.id.tvNetBalance);
        tvBudgetAlert = findViewById(R.id.tvBudgetAlert);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        Button btnSignOut = findViewById(R.id.btnSignOut);

        // Load and display user profile info
        loadUserProfile();

        // Sign out button
        btnSignOut.setOnClickListener(v -> showSignOutDialog());

        findViewById(R.id.btnAddExpense).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnAddIncome).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddIncomeActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnViewExpenses).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewExpensesActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnBudget).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BudgetActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnInsights).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InsightsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnEcoDashboard).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EcoDashboardActivity.class);
            startActivity(intent);
        });
        
        findViewById(R.id.btnChallenges).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChallengesActivity.class);
            startActivity(intent);
        });
    }
    
    private void loadUserProfile() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String userName = prefs.getString("user_name", "User");
        String userEmail = prefs.getString("user_email", "user@example.com");
        
        tvUserName.setText(userName);
        tvUserEmail.setText(userEmail);
    }
    
    private void showSignOutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Sign Out")
            .setMessage("Are you sure you want to sign out?")
            .setPositiveButton("Sign Out", (dialog, which) -> signOut())
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void signOut() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("is_logged_in", false);
        editor.apply();
        
        Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();
        navigateToOnboarding();
    }
    
    private void navigateToOnboarding() {
        Intent intent = new Intent(MainActivity.this, OnboardingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
    }

    private void updateDashboard() {
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        double totalExpenses = db.getTotalExpensesByMonth(currentMonth);
        double totalIncome = db.getTotalIncomeByMonth(currentMonth);
        double netBalance = totalIncome - totalExpenses;

        tvTotalExpenses.setText(String.format(Locale.getDefault(), "₹%.2f", totalExpenses));
        tvTotalIncome.setText(String.format(Locale.getDefault(), "₹%.2f", totalIncome));
        
        // Set net balance color based on positive/negative
        if (netBalance >= 0) {
            tvNetBalance.setTextColor(getResources().getColor(R.color.primary_green));
            tvNetBalance.setText(String.format(Locale.getDefault(), "₹%.2f", netBalance));
        } else {
            tvNetBalance.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            tvNetBalance.setText(String.format(Locale.getDefault(), "-₹%.2f", Math.abs(netBalance)));
        }

        // Budget alert logic
        if (totalIncome > 0) {
            double budgetPercentage = (totalExpenses / totalIncome) * 100;
            if (budgetPercentage >= 90) {
                tvBudgetAlert.setText("⚠️ You've spent " + String.format(Locale.getDefault(), "%.0f", budgetPercentage) + "% of your income!");
                tvBudgetAlert.setVisibility(View.VISIBLE);
            } else {
                tvBudgetAlert.setVisibility(View.GONE);
            }
        } else {
            tvBudgetAlert.setText("Start tracking your income!");
            tvBudgetAlert.setVisibility(View.VISIBLE);
        }
    }
}
