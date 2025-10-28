package com.nurturesmartspending;

import android.os.Bundle;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

public class InsightsActivity extends AppCompatActivity {
    private WebView webView;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insights);

        db = new DatabaseHelper(this);
        webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        loadInsightsChart();
    }

    private void loadInsightsChart() {
        Map<String, Double> categoryTotals = db.getCategoryTotals();
        double totalExpenses = db.getTotalExpenses();

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head>");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }");
        html.append(".container { background: white; padding: 20px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
        html.append("h2 { color: #4CAF50; margin-bottom: 20px; }");
        html.append(".category { margin: 15px 0; }");
        html.append(".category-name { font-weight: bold; color: #333; margin-bottom: 5px; }");
        html.append(".bar-container { background: #e0e0e0; border-radius: 10px; overflow: hidden; height: 30px; }");
        html.append(".bar { background: linear-gradient(90deg, #4CAF50, #8BC34A); height: 100%; border-radius: 10px; transition: width 0.5s ease; }");
        html.append(".amount { float: right; font-weight: bold; color: #4CAF50; }");
        html.append(".summary { background: #E8F5E9; padding: 15px; border-radius: 8px; margin-top: 20px; }");
        html.append(".summary-item { padding: 5px 0; }");
        html.append("</style>");
        html.append("</head><body>");
        html.append("<div class='container'>");
        html.append("<h2>💰 Spending Insights</h2>");

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            String category = entry.getKey();
            double amount = entry.getValue();
            double percentage = totalExpenses > 0 ? (amount / totalExpenses) * 100 : 0;

            html.append("<div class='category'>");
            html.append("<div class='category-name'>").append(category)
                .append("<span class='amount'>₹").append(String.format("%.2f", amount)).append("</span></div>");
            html.append("<div class='bar-container'>");
            html.append("<div class='bar' style='width: ").append(percentage).append("%'></div>");
            html.append("</div>");
            html.append("<div style='font-size: 12px; color: #666; margin-top: 5px;'>")
                .append(String.format("%.1f", percentage)).append("% of total spending</div>");
            html.append("</div>");
        }

        html.append("<div class='summary'>");
        html.append("<h3 style='margin-top: 0; color: #2E7D32;'>Summary</h3>");
        html.append("<div class='summary-item'>Total Expenses: ₹").append(String.format("%.2f", totalExpenses)).append("</div>");
        html.append("<div class='summary-item'>Categories: ").append(categoryTotals.size()).append("</div>");
        html.append("</div>");

        html.append("</div></body></html>");

        webView.loadDataWithBaseURL(null, html.toString(), "text/html", "UTF-8", null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInsightsChart();
    }
}
