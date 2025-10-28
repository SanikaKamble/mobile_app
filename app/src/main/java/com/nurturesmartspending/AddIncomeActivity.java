package com.nurturesmartspending;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddIncomeActivity extends AppCompatActivity {
    private EditText etDate, etAmount, etDescription;
    private Spinner spinnerSource;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        db = new DatabaseHelper(this);

        etDate = findViewById(R.id.etDate);
        etAmount = findViewById(R.id.etAmount);
        spinnerSource = findViewById(R.id.spinnerSource);
        etDescription = findViewById(R.id.etDescription);

        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        etDate.setText(todayDate);

        String[] sources = {"Salary", "Freelance", "Investment", "Business", 
                            "Rental Income", "Gift", "Bonus", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, sources);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSource.setAdapter(adapter);

        findViewById(R.id.btnSave).setOnClickListener(v -> saveIncome());
    }

    private void saveIncome() {
        String date = etDate.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String source = spinnerSource.getSelectedItem().toString();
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

            if (db.addIncome(date, amount, source, description)) {
                Toast.makeText(this, "Income added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add income", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
        }
    }
}

