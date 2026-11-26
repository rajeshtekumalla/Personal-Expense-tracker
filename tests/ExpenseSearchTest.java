package com.expensetracker;

import java.time.LocalDate;
import java.util.List;

/** Small dependency-free checks for ExpenseSearch; run with java -ea. */
public class ExpenseSearchTest {

    public static void main(String[] args) {
        List<Expense> expenses = List.of(
                new Expense(1, LocalDate.parse("2026-01-10"), "Groceries", "Weekly market", 120.00),
                new Expense(2, LocalDate.parse("2026-02-01"), "Transport", "Metro card", 45.00),
                new Expense(3, LocalDate.parse("2026-02-28"), "Groceries", "Coffee beans", 250.00));

        check(ExpenseSearch.filter(expenses, "grocer", null, null, null, null).size() == 2,
                "text matching should ignore case and match categories");
        check(ExpenseSearch.filter(expenses, "METRO", null, null, null, null).size() == 1,
                "text matching should find descriptions");
        check(ExpenseSearch.filter(expenses, "", LocalDate.parse("2026-02-01"),
                LocalDate.parse("2026-02-28"), null, null).size() == 2,
                "date bounds should be inclusive");
        check(ExpenseSearch.filter(expenses, "", null, null, 45.0, 120.0).size() == 2,
                "amount bounds should be inclusive");
        check(ExpenseSearch.filter(expenses, "grocer", LocalDate.parse("2026-02-01"),
                null, 200.0, null).size() == 1,
                "combined filters should all apply");
        expectInvalid(() -> ExpenseSearch.filter(expenses, "", LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-02-01"), null, null));
        expectInvalid(() -> ExpenseSearch.filter(expenses, "", null, null, 200.0, 100.0));

        System.out.println("ExpenseSearch checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectInvalid(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Expected invalid filter values to be rejected.");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }
}