package com.nurturesmartspending;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class EditExpenseActivity extends AppCompatActivity {
    private EditText etDate, etAmount, etDescription;
    private Spinner spinnerCategory;
    private DatabaseHelper db;
    private int expenseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense);

        db = new DatabaseHelper(this);

        etDate = findViewById(R.id.etDate);
        etAmount = findViewById(R.id.etAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etDescription = findViewById(R.id.etDescription);

        String[] categories = {"Food & Dining", "Transportation", "Shopping",
                              "Bills & Utilities", "Entertainment", "Healthcare",
                              "Education", "Travel", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Get expense data from intent
        Expense expense = (Expense) getIntent().getSerializableExtra("expense");
        if (expense != null) {
            expenseId = expense.getId();
            etDate.setText(expense.getDate());
            etAmount.setText(String.format(Locale.getDefault(), "%.2f", expense.getAmount()));
            etDescription.setText(expense.getDescription());
            
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(expense.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }

        findViewById(R.id.btnUpdate).setOnClickListener(v -> updateExpense());
    }

    private void updateExpense() {
        String date = etDate.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String description = etDescription.getText().toString().trim();

        if (date.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get existing eco data
            Expense existingExpense = (Expense) getIntent().getSerializableExtra("expense");
            boolean isEco = (existingExpense != null && existingExpense.isEco());
            int ecoPoints = (existingExpense != null) ? existingExpense.getEcoPoints() : 0;

            if (db.updateExpense(expenseId, date, amount, category, description, isEco, ecoPoints)) {
                Toast.makeText(this, "Expense updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update expense", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
        }
    }
}
