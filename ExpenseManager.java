package com.expensetracker;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all expense CRUD operations and file persistence.
 * Coordinates with BudgetManager, ReportExporter, CsvExporter, and ChartPrinter.
 */
public class ExpenseManager {

    private static final String DATA_FILE = "data/expenses.txt";

    private List<Expense> expenses = new ArrayList<>();
    private int nextId = 1;

    private BudgetManager budgetManager;
    private ReportExporter reportExporter;
    private CsvExporter csvExporter;
    private ChartPrinter chartPrinter;

    public ExpenseManager() {
        this.budgetManager   = new BudgetManager();
        this.reportExporter  = new ReportExporter();
        this.csvExporter     = new CsvExporter();
        this.chartPrinter    = new ChartPrinter();
        loadFromFile();
    }

    // ── CRUD Operations ───────────────────────────────────────────────────────

    public void addExpense(LocalDate date, String category, String description, double amount) {
        Expense e = new Expense(nextId++, date, category, description, amount);
        expenses.add(e);
        saveToFile();
        System.out.println("\n✔ Expense added: " + e);
        budgetManager.checkBudget(expenses, category);
    }

    public List<Expense> searchExpenses(String query, LocalDate fromDate, LocalDate toDate,
                                        Double minAmount, Double maxAmount) {
        return ExpenseSearch.filter(expenses, query, fromDate, toDate, minAmount, maxAmount);
    }

    public void viewAllExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("\n  No expenses recorded yet.");
            return;
        }
        System.out.println("\n  ┌─────────────────────────────────────────────────────────────────────┐");
        System.out.println("  │                        ALL EXPENSES                                 │");
        System.out.println("  └─────────────────────────────────────────────────────────────────────┘");
        expenses.forEach(e -> System.out.println("  " + e));
        System.out.printf("%n  Total: Rs.%.2f%n", getTotalAmount());
    }

    public void modifyExpense(int id, LocalDate date, String category, String description, double amount) {
        Expense e = findById(id);
        if (e == null) { System.out.println("  ✘ No expense found with ID " + id); return; }
        e.setDate(date);
        e.setCategory(category);
        e.setDescription(description);
        e.setAmount(amount);
        saveToFile();
        System.out.println("\n  ✔ Expense updated: " + e);
        budgetManager.checkBudget(expenses, category);
    }

    public void deleteExpense(int id) {
        Expense e = findById(id);
        if (e == null) { System.out.println("  ✘ No expense found with ID " + id); return; }
        expenses.remove(e);
        saveToFile();
        System.out.println("\n  ✔ Expense [" + id + "] deleted.");
    }

    // ── Budget ────────────────────────────────────────────────────────────────

    public void setMonthlyBudget(double amount)            { budgetManager.setMonthlyBudget(amount); }
    public void setCategoryBudget(String cat, double amt)  { budgetManager.setCategoryBudget(cat, amt); }
    public void viewBudgetStatus()                         { budgetManager.viewStatus(expenses); }

    // ── Reports ───────────────────────────────────────────────────────────────

    public void exportMonthlyReport(int year, int month)   { reportExporter.exportMonthly(expenses, year, month); }
    public void exportCategoryReport(String category)      { reportExporter.exportByCategory(expenses, category); }
    public void exportFullSummaryReport()                  { reportExporter.exportFullSummary(expenses); }

    // ── CSV Export ────────────────────────────────────────────────────────────

    public void exportMonthlyCsv(int year, int month)      { csvExporter.exportMonthly(expenses, year, month); }
    public void exportCategoryCsv(String category)         { csvExporter.exportByCategory(expenses, category); }
    public void exportFullCsv()                            { csvExporter.exportAll(expenses); }

    // ── Chart ─────────────────────────────────────────────────────────────────

    public void showCategoryChart(int year, int month)     { chartPrinter.printChart(expenses, year, month); }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public List<Expense> getExpenses()   { return expenses; }
    public List<String> getCategories() {
        return expenses.stream()
                .map(Expense::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private double getTotalAmount() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    private Expense findById(int id) {
        return expenses.stream().filter(e -> e.getId() == id).findFirst().orElse(null);
    }

    // ── File Persistence ──────────────────────────────────────────────────────

    private void saveToFile() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_FILE))) {
            bw.write("# nextId=" + nextId);
            bw.newLine();
            for (Expense e : expenses) {
                bw.write(e.toFileString());
                bw.newLine();
            }
        } catch (IOException ex) {
            System.out.println("  ✘ Error saving data: " + ex.getMessage());
        }
    }

    private void loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("# nextId=")) {
                    nextId = Integer.parseInt(line.replace("# nextId=", "").trim());
                } else if (!line.isEmpty()) {
                    expenses.add(Expense.fromFileString(line));
                }
            }
        } catch (IOException ex) {
            System.out.println("  ✘ Error loading data: " + ex.getMessage());
        }
    }
}
