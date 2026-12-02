package com.expensetracker;

import java.io.*;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Exports formatted expense reports to .txt files in the reports/ directory.
 * Three export types: Monthly, Category, and Full Summary.
 */
public class ReportExporter {

    private static final String REPORTS_DIR = "reports";
    private static final int COL_DESC = 28;

    public ReportExporter() {
        new File(REPORTS_DIR).mkdirs();
    }

    // ── Monthly Report ────────────────────────────────────────────────────────

    public void exportMonthly(List<Expense> expenses, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        List<Expense> filtered = expenses.stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(ym))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("  No expenses found for " + ym);
            return;
        }

        String fileName = REPORTS_DIR + "/monthly_" + year + "_" + String.format("%02d", month) + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            writeHeader(bw, "MONTHLY EXPENSE REPORT — " + ym);
            writeTableHeader(bw);

            Map<String, Double> catTotals = new LinkedHashMap<>();
            double grand = 0;

            for (Expense e : filtered) {
                bw.write(formatRow(e));
                bw.newLine();
                catTotals.merge(e.getCategory(), e.getAmount(), Double::sum);
                grand += e.getAmount();
            }

            writeSeparator(bw);
            bw.write(String.format("  %-6s %-10s %-15s %-" + COL_DESC + "s %10s%n",
                    "", "", "", "TOTAL", String.format("Rs.%.2f", grand)));
            bw.newLine();
            bw.write("  Category Breakdown:");
            bw.newLine();
            for (Map.Entry<String, Double> entry : catTotals.entrySet()) {
                double pct = (entry.getValue() / grand) * 100;
                bw.write(String.format("    %-20s Rs.%10.2f  (%.1f%%)%n",
                        entry.getKey(), entry.getValue(), pct));
            }
            writeFooter(bw);
            System.out.println("  ✔ Monthly report saved: " + fileName);
        } catch (IOException ex) {
            System.out.println("  ✘ Error writing report: " + ex.getMessage());
        }
    }

    // ── Category Report ───────────────────────────────────────────────────────

    public void exportByCategory(List<Expense> expenses, String category) {
        List<Expense> filtered = expenses.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("  No expenses found for category: " + category);
            return;
        }

        String fileName = REPORTS_DIR + "/category_" + category.replaceAll("\\s+", "_") + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            writeHeader(bw, "CATEGORY REPORT — " + category.toUpperCase());
            writeTableHeader(bw);

            double total = 0;
            for (Expense e : filtered) {
                bw.write(formatRow(e));
                bw.newLine();
                total += e.getAmount();
            }

            writeSeparator(bw);
            bw.write(String.format("  %-6s %-10s %-15s %-" + COL_DESC + "s %10s%n",
                    "", "", "", "TOTAL", String.format("Rs.%.2f", total)));
            writeFooter(bw);
            System.out.println("  ✔ Category report saved: " + fileName);
        } catch (IOException ex) {
            System.out.println("  ✘ Error writing report: " + ex.getMessage());
        }
    }

    // ── Full Summary Report ───────────────────────────────────────────────────

    public void exportFullSummary(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("  No expenses to export.");
            return;
        }

        String fileName = REPORTS_DIR + "/full_summary.txt";
        Map<YearMonth, List<Expense>> grouped = expenses.stream()
                .collect(Collectors.groupingBy(e -> YearMonth.from(e.getDate()),
                         LinkedHashMap::new, Collectors.toList()));

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            writeHeader(bw, "FULL SUMMARY REPORT");
            double grandTotal = 0;

            for (Map.Entry<YearMonth, List<Expense>> entry : grouped.entrySet()) {
                bw.write("  ── " + entry.getKey() + " ──");
                bw.newLine();
                writeTableHeader(bw);
                double monthTotal = 0;
                for (Expense e : entry.getValue()) {
                    bw.write(formatRow(e));
                    bw.newLine();
                    monthTotal += e.getAmount();
                }
                writeSeparator(bw);
                bw.write(String.format("  Month Total: Rs.%.2f%n%n", monthTotal));
                grandTotal += monthTotal;
            }

            bw.write("══════════════════════════════════════════════════════════════");
            bw.newLine();
            bw.write(String.format("  GRAND TOTAL: Rs.%.2f%n", grandTotal));
            writeFooter(bw);
            System.out.println("  ✔ Full summary saved: " + fileName);
        } catch (IOException ex) {
            System.out.println("  ✘ Error writing report: " + ex.getMessage());
        }
    }

    // ── Formatting Helpers ────────────────────────────────────────────────────

    private void writeHeader(BufferedWriter bw, String title) throws IOException {
        bw.write("══════════════════════════════════════════════════════════════");
        bw.newLine();
        bw.write("  PERSONAL EXPENSE TRACKER");
        bw.newLine();
        bw.write("  " + title);
        bw.newLine();
        bw.write("══════════════════════════════════════════════════════════════");
        bw.newLine();
        bw.newLine();
    }

    private void writeTableHeader(BufferedWriter bw) throws IOException {
        bw.write(String.format("  %-6s %-10s %-15s %-" + COL_DESC + "s %10s%n",
                "ID", "Date", "Category", "Description", "Amount"));
        bw.write("  " + "─".repeat(75));
        bw.newLine();
    }

    private void writeSeparator(BufferedWriter bw) throws IOException {
        bw.write("  " + "─".repeat(75));
        bw.newLine();
    }

    private void writeFooter(BufferedWriter bw) throws IOException {
        bw.newLine();
        bw.write("══════════════════════════════════════════════════════════════");
        bw.newLine();
        bw.write("  Generated by Personal Expense Tracker — Core Java First Project ");
        bw.newLine();
        bw.write("══════════════════════════════════════════════════════════════");
        bw.newLine();
    }

    private String formatRow(Expense e) {
        String desc = e.getDescription().length() > COL_DESC
                ? e.getDescription().substring(0, COL_DESC - 1) + "…"
                : e.getDescription();
        return String.format("  %-6d %-10s %-15s %-" + COL_DESC + "s %10s",
                e.getId(), e.getDate(), e.getCategory(), desc,
                String.format("Rs.%.2f", e.getAmount()));
    }
}
