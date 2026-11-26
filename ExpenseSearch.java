package com.expensetracker;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/** Filters expenses by text, inclusive date range, and inclusive amount range. */
public final class ExpenseSearch {

    private ExpenseSearch() { }

    public static List<Expense> filter(List<Expense> expenses, String query,
                                       LocalDate fromDate, LocalDate toDate,
                                       Double minAmount, Double maxAmount) {
        Objects.requireNonNull(expenses, "expenses");
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date must not be after end date.");
        }
        validateAmount("Minimum amount", minAmount);
        validateAmount("Maximum amount", maxAmount);
        if (minAmount != null && maxAmount != null && minAmount > maxAmount) {
            throw new IllegalArgumentException("Minimum amount must not exceed maximum amount.");
        }

        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return expenses.stream()
                .filter(e -> needle.isEmpty()
                        || e.getCategory().toLowerCase(Locale.ROOT).contains(needle)
                        || e.getDescription().toLowerCase(Locale.ROOT).contains(needle))
                .filter(e -> fromDate == null || !e.getDate().isBefore(fromDate))
                .filter(e -> toDate == null || !e.getDate().isAfter(toDate))
                .filter(e -> minAmount == null || e.getAmount() >= minAmount)
                .filter(e -> maxAmount == null || e.getAmount() <= maxAmount)
                .collect(Collectors.toList());
    }

    private static void validateAmount(String label, Double amount) {
        if (amount != null && (!Double.isFinite(amount) || amount < 0)) {
            throw new IllegalArgumentException(label + " must be a finite, non-negative number.");
        }
    }
}