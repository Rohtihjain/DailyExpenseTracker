# Project Report: Daily Expense Tracker

**Technology Stack:** Java 17 (Backend Logic & Persistence) | Java Swing & Java2D (Frontend GUI) | Apache NetBeans IDE (Ant J2SE Project)

---

## 1. Problem Statement

> **Daily Expense Tracker:** Develop an application to record daily expenses, classify them into categories and calculate total expenditure.

---

## 2. Abstract & Objectives

Managing day-to-day personal finances requires a fast, structured, and reliable way to log individual purchases, categorize spending habits, and monitor cumulative expenditure over time. Manual tracking in notebooks or unformatted spreadsheets makes it difficult to answer key questions such as how much was spent today, which category consumes the largest share of the budget, or whether monthly spending is staying within target limits.

The **Daily Expense Tracker** is a standalone desktop application developed in **Java** and **Java Swing** and structured as an **Apache NetBeans IDE** project. Its core objectives are:

1. **Accurate Expense Recording:** Enable users to add, edit, and delete daily expense entries with input validation and `BigDecimal` monetary precision.
2. **Category Classification:** Group expenses under clear predefined categories as well as user-defined custom categories.
3. **Expenditure Calculation & Budget Monitoring:** Compute filtered total expenditure, average transaction size, today's spending, monthly spending, monthly budget utilization percentage, and top spending category in real time.
4. **Search, Filtering & Reporting:** Filter transactions by keyword, category, and date range (`All Time`, `Today`, `Last 7 Days`, `This Month`, `Custom Range`), and export filtered records to CSV.
5. **Visual Analytics:** Present spending distributions via custom Java2D Donut and Bar charts alongside a tabular category breakdown.

---

## 3. System Architecture

The application follows a clean **layered MVC-inspired architecture** separating the Java backend from the Java Swing presentation layer:

```text
+-------------------------------------------------------------------+
|                     Frontend (Java Swing UI)                      |
|   App.java  -->  MainFrame.java  |  ExpenseChartPanels.java       |
|                        |                    |                     |
|                        +--------+-----------+                     |
|                                 v                                 |
|                   Backend Service Layer (Java)                    |
|                        ExpenseService.java                        |
|        (Validation, Filtering, Classification, Totals)            |
|                                 |                                 |
|                                 v                                 |
|                    Persistence Layer (Java I/O)                   |
|       ExpenseRepository.java  -->  CsvExpenseRepository.java      |
|        (data/expenses.csv, categories.txt, settings.properties)   |
+-------------------------------------------------------------------+
```

### Package & Class Overview

| Package | Class | Responsibility |
| :--- | :--- | :--- |
| `com.expensetracker` | `App` | Sets the system Look & Feel and launches `MainFrame` on the Swing Event Dispatch Thread (`SwingUtilities.invokeLater`). |
| `com.expensetracker.model` | `Expense` | Domain entity storing `id`, `date` (`LocalDate`), `title`, `category`, `amount` (`BigDecimal`), `paymentMethod`, and `notes`. |
| `com.expensetracker.model` | `ExpenseFilter` | Encapsulates search text, category filter, `DatePreset` (`ALL`, `TODAY`, `LAST_7_DAYS`, `THIS_MONTH`, `CUSTOM`), and custom date bounds. |
| `com.expensetracker.model` | `ExpenseSummary` | Immutable summary object holding filtered total expenditure, today's total, this month's total, average expense, transaction count, top category, category totals/counts, and daily totals. |
| `com.expensetracker.storage` | `ExpenseRepository` | Interface abstracting persistence operations for expenses, custom categories, monthly budget, and currency symbol. |
| `com.expensetracker.storage` | `CsvExpenseRepository` | Thread-safe RFC-4180 CSV reader/writer (`expenses.csv`), custom category storage (`categories.txt`), and settings (`settings.properties`). |
| `com.expensetracker.service` | `ExpenseService` | Enforces input validation, manages CRUD operations, classifies expenses, applies multi-criteria filters, seeds initial sample data on first run, and calculates `ExpenseSummary`. |
| `com.expensetracker.ui` | `Theme` | Defines color palette, typography, and consistent category color mappings. |
| `com.expensetracker.ui` | `ExpenseChartPanels` | Custom `Graphics2D` Swing panels rendering the Category Breakdown Donut Chart and Daily Spending Trend Bar Chart. |
| `com.expensetracker.ui` | `MainFrame` | Main Swing `JFrame` combining the header toolbar, 4 KPI cards, Add/Edit form, Filter bar, `JTable` ledger, and Analytics tab. |

---

## 4. Key Functionalities Implemented

1. **Add, Edit & Delete Expenses:**
   - Users enter date (`YYYY-MM-DD`, assisted by `-1d`, `Today`, and `+1d` buttons), title, category, amount, payment method (`UPI`, `Cash`, `Debit Card`, `Credit Card`, `Net Banking`), and optional notes.
   - Double-clicking a table row or clicking **Edit Selected** loads the record into the left form for modification (`Update Expense`).
   - Deleting an entry prompts for confirmation before updating the CSV file and recalculating all totals.

2. **Category Classification & Custom Categories:**
   - Ships with 10 default categories: `Food & Dining`, `Groceries`, `Transportation`, `Utilities & Bills`, `Shopping`, `Healthcare`, `Entertainment`, `Education`, `Travel`, and `Other`.
   - Clicking **`+ New`** beside the category dropdown allows users to add custom categories (persisted in `data/categories.txt`).

3. **Real-Time Expenditure & Budget Calculation:**
   - All monetary calculations use `java.math.BigDecimal` with `RoundingMode.HALF_UP` to prevent floating-point rounding inaccuracies.
   - Four KPI cards display **Total Expenditure** (for the active filter), **Today's Spending**, **This Month** (with a color-coded budget progress bar), and **Top Category**.

4. **Multi-Criteria Filtering & CSV Export:**
   - Live search filters records as the user types across title, category, payment method, and notes.
   - Users can combine category filters with date presets or custom date bounds, and export the active filtered dataset via **Export CSV**.

---

## 5. Application Screenshots

### 5.1 Main Dashboard & Expenses Ledger
![Main Expenses Ledger](../screenshots/01_main_ledger.png)

### 5.2 Category Analytics & Java2D Charts
![Category Analytics and Charts](../screenshots/02_analytics_charts.png)

### 5.3 Editing a Selected Expense Record
![Edit Expense Mode](../screenshots/03_edit_expense_mode.png)

### 5.4 Real-Time Currency Conversion (USD to INR)
![Currency Converted to INR](../screenshots/04_currency_converted_inr.png)

---

## 6. Testing & Verification

An automated backend test suite (`test/com/expensetracker/ExpenseServiceTest.java`) verifies all core backend requirements without external test framework dependencies:

1. **CRUD & Total Expenditure Calculation (`testAddUpdateDeleteAndTotals`):** Verifies adding, updating, and deleting expenses accurately updates total expenditure, today's total, transaction count, and top category.
2. **Filtering & Custom Categories (`testFilteringAndCategoryClassification`):** Verifies custom category creation, category filtering, `TODAY` date preset filtering, and keyword search matching notes.
3. **CSV Persistence Round-Trip (`testCsvPersistenceRoundTrip`):** Verifies titles containing commas and double quotes, monthly budget, and currency preferences survive serialization and reload from disk.
4. **Currency Conversion (`testCurrencyConversionUpdatesAmountsAndBudget`):** Verifies switching `USD` → `INR` → `USD` converts all expense amounts and the monthly budget (`1 USD = 85.00 Rs.`) and persists them cleanly.
5. **Input Validation (`testValidationRejectsBadInputs`):** Verifies blank titles and non-positive amounts throw `IllegalArgumentException`.

**Build & Test Command Executed (Apache NetBeans Bundled Ant):**
```powershell
& "C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat" clean jar test
```

**Observed Output:**
- Compiled 10 main Java source files and 1 test source file under JDK 17 (`javac.source=17`, `javac.target=17`).
- Packaged `dist\DailyExpenseTracker.jar`.
- `ALL TESTS PASSED (5/5 test suites).` — `BUILD SUCCESSFUL`.

---

## 7. Demonstration & NetBeans IDE Execution Steps

1. Launch **Apache NetBeans IDE**.
2. Open the project via **File -> Open Project...** and select the `DailyExpenseTracker` folder.
3. Press **`Shift + F11`** (Clean and Build) to compile and package `dist/DailyExpenseTracker.jar`.
4. Press **`F6`** (Run Project) to launch the Swing application.
5. During demonstration:
   - Add a new expense using the left form and observe the KPI cards, table, and total badge update immediately.
   - Add a custom category via **`+ New`** and assign an expense to it.
   - Filter by category, keyword, or date preset (`Today`, `Last 7 Days`, `This Month`, `Custom Range`) to show dynamic expenditure totals.
   - Switch to the **Category Analytics & Charts** tab to inspect the Donut Chart, Daily Trend Bar Chart, and Category Summary table.
   - Click **Set Budget** to adjust the monthly limit and **Export CSV** to save a filtered report.

---

## 8. Conclusion

The **Daily Expense Tracker** successfully fulfills all requirements of the problem statement using a modular Java backend and an intuitive Java Swing frontend designed for Apache NetBeans IDE. By combining strict input validation, `BigDecimal` arithmetic, persistent CSV storage, multi-criteria filtering, and custom Java2D visualizations, the application provides an effective, reliable solution for recording daily expenses and analyzing total expenditure.
