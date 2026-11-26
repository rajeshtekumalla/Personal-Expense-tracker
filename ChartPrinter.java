package com.expensetracker;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Renders a horizontal ASCII bar chart of category-wise spending for a given month.
 * Bar lengths are scaled proportionally; minimum bar length of 2 for non-zero amounts.
 */
public class ChartPrinter {

    private static final int MAX_BAR_WIDTH = 40;
    private static final String BAR_CHAR   = "█";

    public void printChart(List<Expense> expenses, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);

        // Group spending by category for the selected month
        Map<String, Double> categoryTotals = expenses.stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(ym))
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        if (categoryTotals.isEmpty()) {
            System.out.println("  No expenses found for " + ym);
            return;
        }

        // Sort by spending descending
        List<Map.Entry<String, Double>> sorted = categoryTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toList());

        double maxAmount = sorted.get(0).getValue();
        double total     = categoryTotals.values().stream().mapToDouble(Double::doubleValue).sum();

        System.out.println("\n  ══════════════════════════════════════════════════════════");
        System.out.println("    CATEGORY SPENDING CHART — " + ym);
        System.out.println("  ══════════════════════════════════════════════════════════");

        for (Map.Entry<String, Double> entry : sorted) {
            String category = entry.getKey();
            double amount   = entry.getValue();
            double pct      = (amount / total) * 100;

            // Scale bar length; enforce minimum of 2 for non-zero amounts
            int barLen = (int) ((amount / maxAmount) * MAX_BAR_WIDTH);
            if (barLen < 2 && amount > 0) barLen = 2;

            String bar = BAR_CHAR.repeat(barLen);

            System.out.printf("  %-16s │ %-40s Rs.%8.2f (%.1f%%)%n",
                    truncate(category, 16), bar, amount, pct);
        }

        System.out.println("  ──────────────────────────────────────────────────────────");
        System.out.printf ("  %-16s   %-40s Rs.%8.2f%n", "TOTAL", "", total);
        System.out.println("  ══════════════════════════════════════════════════════════\n");
    }

    /** Truncates a string to maxLen, appending '…' if needed. */
    private String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 1) + "…";
    }
}
