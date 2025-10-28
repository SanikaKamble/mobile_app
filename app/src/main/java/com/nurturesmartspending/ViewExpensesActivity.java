package com.nurturesmartspending;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ViewExpensesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private DatabaseHelper db;
    private Spinner spinnerFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_expenses);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        expenseList = new ArrayList<>();
        adapter = new ExpenseAdapter(expenseList, this);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnAddNew).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddExpenseActivity.class);
            startActivity(intent);
        });

        setupFilterSpinner();
    }

    private void setupFilterSpinner() {
        spinnerFilter = findViewById(R.id.spinnerFilter);
        String[] categories = {"All Categories", "Food & Dining", "Transportation", "Shopping",
                              "Bills & Utilities", "Entertainment", "Healthcare",
                              "Education", "Travel", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(adapter);

        spinnerFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                filterExpenses(position == 0 ? "All" : (String) parent.getItemAtPosition(position));
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                filterExpenses("All");
            }
        });
    }

    private void filterExpenses(String category) {
        expenseList.clear();
        if ("All".equals(category)) {
            expenseList.addAll(db.getAllExpenses());
        } else {
            expenseList.addAll(db.getExpensesByCategory(category));
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String selectedCategory = spinnerFilter.getSelectedItem().toString();
        filterExpenses(selectedCategory);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_expenses, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete_all) {
            // Delete all expenses - you can implement this in DatabaseHelper if needed
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
