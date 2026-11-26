# 💰 Personal Expense Tracker

> **Core Java First Project **  
> Rajesh Tekumalla

---

## 📋 Overview

A fully console-based Personal Expense Tracker built in Core Java. Supports complete CRUD operations, budget alerts, formatted text reports, CSV exports, and ASCII category charts — all backed by file persistence with no external database.

---

## ✨ Features

| Week | Feature                                                                    |
|------|----------------------------------------------------------------------------|
| 01   | Add / View / Modify / Delete expenses with file persistence                |
| 02   | Budget Alert System (OK / WARNING / EXCEEDED)                              |
| 02   | Text Report Export (Monthly, Category, Full Summary)                       |
| 03   | CSV Export (RFC 4180 — Excel compatible)                                   |
| 03   | ASCII Bar Chart for category-wise spending                                 |
| 04   | Search by category/description; filter by inclusive date and amount ranges |

---

## 🗂️ Project Structure

```
expense-tracker/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── expensetracker/
│                   ├── Main.java              ← Entry point & menu
│                   ├── Expense.java           ← Data model
│                   ├── ExpenseManager.java    ← Core CRUD + coordination
│                   ├── BudgetManager.java     ← Budget alerts (Week 02)
│                   ├── ReportExporter.java    ← .txt reports (Week 02)
│                   ├── CsvExporter.java       ← .csv exports (Week 03)
│                   └── ChartPrinter.java      ← ASCII bar chart (Week 03)
├── data/
│   └── expenses.txt       ← Auto-created; stores all expense records
├── reports/               ← Auto-created; stores .txt report files
├── exports/               ← Auto-created; stores .csv export files
└── README.md
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+ installed
- Any IDE (IntelliJ IDEA / Eclipse / VS Code) or terminal

### Option A — Terminal (no IDE)

```bash
# 1. Clone the repository
git clone https://github.com/rajeshtekumalla/Personal-Expense-tracker.git
cd Personal-Expense-tracker

# 2. Compile all Java files
New-Item -ItemType Directory -Force -Path out
$files = Get-ChildItem -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files

# 3. Run the application
java -cp out com.expensetracker.Main
```

### Option B — IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Select File → Open and choose the Personal-Expense-tracker folder.
3. Allow IntelliJ to index the project.
4. Open Main.java.
5. Click the green Run icon beside the main() method.
6. The application will start in the IntelliJ Run console. 
No additional Sources Root configuration is required for the current project structure.

---

## 📁 Data Storage

The application uses local file-based storage to manage expense records and generated reports.

* data/expenses.txt — Stores expense records.

* reports/ — Stores generated financial reports in TXT format.

* exports/ — Stores exported expense records in CSV format.

 The application creates the required directories automatically when needed.
---

## 💡 Core Java Concepts Used

- **OOP** — Encapsulation, separation of concerns across dedicated classes
- **Collections** — `ArrayList`, `HashMap`, `LinkedHashMap`
- **Java Streams** — `filter()`, `collect()`, `groupingBy()`, `summingDouble()`, `sorted()`
- **File I/O** — `BufferedReader`, `BufferedWriter`, `FileWriter`, `FileReader`
- **Java Time API** — `LocalDate`, `YearMonth`
- **String Formatting** — `String.format()` with fixed-width specifiers

---

## 👤 Author & Maintainer

**Rajesh Tekumalla**  
Core Java Project
GitHub: @rajeshtekumalla

Search and Filtering

The application supports searching and filtering expense records using multiple criteria:

Case-insensitive text search across categories and descriptions.

Date-based filtering using start and end dates.

Minimum and maximum expense amount filters.

Combined filtering using multiple conditions.

Validation of invalid date and amount ranges.

Display of matching transactions and their total amount.

Running Tests

The project includes dependency-free checks for expense searching and filtering.

From the project root, run:

javac -d out *.java tests/ExpenseSearchTest.java

Then execute:

java -ea -cp out com.expensetracker.ExpenseSearchTest

Project Development

This project is being actively developed with a focus on improving:

Code quality and maintainability.

Object-oriented design and architecture.

Expense management functionality.

Data validation and exception handling.

Database integration using JDBC and MySQL.

Backend development using Spring Boot.