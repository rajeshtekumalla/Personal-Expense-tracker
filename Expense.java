package com.expensetracker;

import java.time.LocalDate;

/**
 * Represents a single expense entry.
 */
public class Expense {

    private int id;
    private LocalDate date;
    private String category;
    private String description;
    private double amount;

    public Expense(int id, LocalDate date, String category, String description, double amount) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int getId()            { return id; }
    public LocalDate getDate()    { return date; }
    public String getCategory()   { return category; }
    public String getDescription(){ return description; }
    public double getAmount()     { return amount; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setDate(LocalDate date)          { this.date = date; }
    public void setCategory(String category)     { this.category = category; }
    public void setDescription(String description){ this.description = description; }
    public void setAmount(double amount)         { this.amount = amount; }

    // ── Serialization (for file storage) ─────────────────────────────────────

    /**
     * Converts expense to a pipe-delimited string for file storage.
     * Format: id|date|category|description|amount
     */
    public String toFileString() {
        return id + "|" + date + "|" + category + "|" + description + "|" + amount;
    }

    /**
     * Parses a pipe-delimited line back into an Expense object.
     */
    public static Expense fromFileString(String line) {
        String[] parts = line.split("\\|", 5);
        int id          = Integer.parseInt(parts[0].trim());
        LocalDate date  = LocalDate.parse(parts[1].trim());
        String category = parts[2].trim();
        String desc     = parts[3].trim();
        double amount   = Double.parseDouble(parts[4].trim());
        return new Expense(id, date, category, desc, amount);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %-15s | %-30s | Rs.%.2f",
                id, date, category, description, amount);
    }
}
