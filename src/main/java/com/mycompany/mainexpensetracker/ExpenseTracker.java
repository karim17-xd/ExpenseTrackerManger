package com.mycompany.mainexpensetracker;

import java.time.LocalDate;

public class ExpenseTracker {
    private int id;
    private String date; 
    private String description;
    private double amount;
    private String category;

    public ExpenseTracker(int id, String description, double amount, String category) {
        this.id = id;
        this.date = LocalDate.now().toString();
        this.description = description;
        this.amount = amount;
        this.category = (category == null || category.isBlank()) ? "General" : category;
    }

    public ExpenseTracker(int id, String date, String description, double amount, String category) {
        this.id = id;
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.category = (category == null || category.isBlank()) ? "General" : category;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }

    public void setDescription(String description) { this.description = description; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }

    public String toJson() {
        String safeDesc = description.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeCat = category.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"id\":" + id
                + ",\"date\":\"" + date + "\""
                + ",\"description\":\"" + safeDesc + "\""
                + ",\"amount\":" + amount
                + ",\"category\":\"" + safeCat + "\"}";
    }

    public String toCsvRow() {
        String safeDesc = "\"" + description.replace("\"", "\"\"") + "\"";
        String safeCat = "\"" + category.replace("\"", "\"\"") + "\"";
        return id + "," + date + "," + safeDesc + "," + amount + "," + safeCat;
    }
}