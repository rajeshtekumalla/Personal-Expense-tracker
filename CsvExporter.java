package com.expensetracker;

import java.io.*;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Exports expense data to RFC-4180-compliant CSV files in the exports/ directory.
 * Three modes: Monthly, Category, and Full Data export.
 * CSV files are directly compatible with Microsoft Excel and LibreOffice Calc.
 */
public class CsvExporter {

    private static final String EXPORTS_DIR = "exports";
    private static final String CSV_HEADER  = "ID,Date,Category,Description,Amount";

    public CsvExporter() {
        new File(EXPORTS_DIR).mkdirs();
    }

    // ── Monthly CSV ───────────────────────────────────────────────────────────

    public void exportMonthly(List<Expense> expenses, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        List<Expense> filtered = expenses.stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(ym))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("  No expenses found for " + ym);
            return;
        }

        String fileName = EXPORTS_DIR + "/monthly_" + year + "_" + String.format("%02d", month) + ".csv";
        writeCsv(fileName, filtered);
    }

    // ── Category CSV ──────────────────────────────────────────────────────────

    public void exportByCategory(List<Expense> expenses, String category) {
        List<Expense> filtered = expenses.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("  No expenses found for category: " + category);
            return;
        }

        String fileName = EXPORTS_DIR + "/category_" + category.replaceAll("\\s+", "_") + ".csv";
        writeCsv(fileName, filtered);
    }

    // ── Full CSV ──────────────────────────────────────────────────────────────

    public void exportAll(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("  No expenses to export.");
            return;
        }
        String fileName = EXPORTS_DIR + "/all_expenses.csv";
        writeCsv(fileName, expenses);
    }

    // ── Core Writer ───────────────────────────────────────────────────────────

    private void writeCsv(String fileName, List<Expense> data) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            bw.write(CSV_HEADER);
            bw.newLine();
            for (Expense e : data) {
                bw.write(toCsvRow(e));
                bw.newLine();
            }
            System.out.println("  ✔ CSV exported: " + fileName);
        } catch (IOException ex) {
            System.out.println("  ✘ Error writing CSV: " + ex.getMessage());
        }
    }

    /**
     * Converts an expense to a CSV row following RFC 4180.
     * String fields are double-quoted; embedded quotes are escaped by doubling.
     */
    private String toCsvRow(Expense e) {
        return e.getId() + ","
             + e.getDate() + ","
             + csvField(e.getCategory()) + ","
             + csvField(e.getDescription()) + ","
             + String.format("%.2f", e.getAmount());
    }

    /** Wraps a string in double-quotes and escapes embedded double-quotes (RFC 4180). */
    private String csvField(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
