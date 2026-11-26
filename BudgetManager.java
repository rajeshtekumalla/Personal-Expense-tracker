package com.expensetracker;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages monthly and per-category budget thresholds.
 * Triggers alerts (OK / WARNING / EXCEEDED) after every add/modify operation.
 */
public class BudgetManager {

    private double monthlyBudget = 0;
    private Map<String, Double> categoryBudgets = new HashMap<>();

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setMonthlyBudget(double amount) {
        this.monthlyBudget = amount;
        System.out.printf("%n  ✔ Monthly budget set to Rs.%.2f%n", amount);
    }

    public void setCategoryBudget(String category, double amount) {
        categoryBudgets.put(category, amount);
        System.out.printf("%n  ✔ Budget for '%s' set to Rs.%.2f%n", category, amount);
    }

    // ── Budget Check (called after every add/modify) ───────────────────────

    public void checkBudget(List<Expense> expenses, String category) {
        YearMonth now = YearMonth.now();
        checkMonthlyBudget(expenses, now);
        checkCategoryBudget(expenses, category, now);
    }

    private void checkMonthlyBudget(List<Expense> expenses, YearMonth now) {
        if (monthlyBudget <= 0) return;

        double spent = expenses.stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(now))
                .mapToDouble(Expense::getAmount)
                .sum();

        double pct = (spent / monthlyBudget) * 100;
        String status;
        if (pct < 80)       status = "✔  OK      ";
        else if (pct <= 100) status = "⚠  WARNING ";
        else                 status = "✘  EXCEEDED";

        System.out.println("\n  ┌─ Monthly Budget Alert ───────────────────────────────┐");
        System.out.printf ("  │  Status  : %s (%.1f%% used)%n", status, pct);
        System.out.printf ("  │  Budget  : Rs.%.2f%n", monthlyBudget);
        System.out.printf ("  │  Spent   : Rs.%.2f%n", spent);
        if (spent <= monthlyBudget)
            System.out.printf("  │  Remaining: Rs.%.2f%n", monthlyBudget - spent);
        else
            System.out.printf("  │  Overspent: Rs.%.2f%n", spent - monthlyBudget);
        System.out.println("  └──────────────────────────────────────────────────────┘");
    }

    private void checkCategoryBudget(List<Expense> expenses, String category, YearMonth now) {
        Double catBudget = categoryBudgets.get(category);
        if (catBudget == null || catBudget <= 0) return;

        double spent = expenses.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category)
                          && YearMonth.from(e.getDate()).equals(now))
                .mapToDouble(Expense::getAmount)
                .sum();

        double pct = (spent / catBudget) * 100;
        String status;
        if (pct < 80)        status = "✔  OK      ";
        else if (pct <= 100) status = "⚠  WARNING ";
        else                 status = "✘  EXCEEDED";

        System.out.println("\n  ┌─ Category Budget Alert ──────────────────────────────┐");
        System.out.printf ("  │  Category: %-38s  │%n", category);
        System.out.printf ("  │  Status  : %s (%.1f%% used)%n", status, pct);
        System.out.printf ("  │  Budget  : Rs.%.2f%n", catBudget);
        System.out.printf ("  │  Spent   : Rs.%.2f%n", spent);
        if (spent <= catBudget)
            System.out.printf("  │  Remaining: Rs.%.2f%n", catBudget - spent);
        else
            System.out.printf("  │  Overspent: Rs.%.2f%n", spent - catBudget);
        System.out.println("  └──────────────────────────────────────────────────────┘");
    }

    // ── View Current Budget Status ────────────────────────────────────────────

    public void viewStatus(List<Expense> expenses) {
        System.out.println("\n  ══════════════ BUDGET STATUS ══════════════");
        if (monthlyBudget > 0) {
            System.out.printf("  Monthly Budget : Rs.%.2f%n", monthlyBudget);
        } else {
            System.out.println("  Monthly Budget : Not set");
        }
        if (!categoryBudgets.isEmpty()) {
            System.out.println("\n  Category Budgets:");
            categoryBudgets.forEach((cat, amt) ->
                System.out.printf("    %-20s Rs.%.2f%n", cat + ":", amt));
        }
        checkBudget(expenses, "");
    }
}
