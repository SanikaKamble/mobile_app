package com.nurturesmartspending;

import java.io.Serializable;

public class Expense implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String date;
    private double amount;
    private String category;
    private String description;
    private boolean isEco;
    private int ecoPoints;

    public Expense(int id, String date, double amount, String category, String description) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.isEco = false;
        this.ecoPoints = 0;
    }

    public Expense(int id, String date, double amount, String category, String description, boolean isEco, int ecoPoints) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.isEco = isEco;
        this.ecoPoints = ecoPoints;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEco() {
        return isEco;
    }

    public void setEco(boolean eco) {
        isEco = eco;
    }

    public int getEcoPoints() {
        return ecoPoints;
    }

    public void setEcoPoints(int ecoPoints) {
        this.ecoPoints = ecoPoints;
    }
}
