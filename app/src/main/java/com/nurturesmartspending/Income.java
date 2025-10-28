package com.nurturesmartspending;

public class Income {
    private int id;
    private String date;
    private double amount;
    private String source;
    private String description;
    
    public Income(int id, String date, double amount, String source, String description) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.source = source;
        this.description = description;
    }
    
    public int getId() { return id; }
    public String getDate() { return date; }
    public double getAmount() { return amount; }
    public String getSource() { return source; }
    public String getDescription() { return description; }
}

