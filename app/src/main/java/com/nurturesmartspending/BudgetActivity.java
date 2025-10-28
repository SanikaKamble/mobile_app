package com.nurturesmartspending;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {
    private EditText etBudget;
    private TextView tvCurrentBudget, tvSpent, tvRemaining;
    private DatabaseHelper db;
    private String currentMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        db = new DatabaseHelper(this);
        currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        etBudget = findViewById(R.id.etBudget);
        tvCurrentBudget = findViewById(R.id.tvCurrentBudget);
        tvSpent = findViewById(R.id.tvSpent);
        tvRemaining = findViewById(R.id.tvRemaining);

        updateBudgetInfo();

        findViewById(R.id.btnSetBudget).setOnClickListener(v -> setBudget());
    }

    private void updateBudgetInfo() {
        double budget = db.getBudget(currentMonth);
        double spent = db.getTotalExpensesByMonth(currentMonth);
        double remaining = Math.max(0, budget - spent);

        tvCurrentBudget.setText(String.format(Locale.getDefault(), "₹%.2f", budget));
        tvSpent.setText(String.format(Locale.getDefault(), "₹%.2f", spent));
        tvRemaining.setText(String.format(Locale.getDefault(), "₹%.2f", remaining));

        if (budget > 0) {
            double percentage = (spent / budget) * 100;
            if (percentage >= 90) {
                tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else if (percentage >= 70) {
                tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
            } else {
                tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            }
        }
    }

    private void setBudget() {
        String budgetStr = etBudget.getText().toString().trim();
        if (budgetStr.isEmpty()) {
            Toast.makeText(this, "Please enter a budget amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double budget = Double.parseDouble(budgetStr);
            if (budget <= 0) {
                Toast.makeText(this, "Budget must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.updateBudget(budget, currentMonth)) {
                Toast.makeText(this, "Budget set successfully", Toast.LENGTH_SHORT).show();
                etBudget.setText("");
                updateBudgetInfo();
            } else {
                Toast.makeText(this, "Failed to set budget", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid budget amount", Toast.LENGTH_SHORT).show();
        }
    }
}
