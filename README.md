# Daily Expense Tracker (Java & Java Swing — NetBeans IDE Project)

A desktop Java application built with **Java 17** and **Java Swing** to record daily expenses, classify them into categories, monitor monthly budgets, and calculate total expenditure with visual analytics.

## Features

- **Record, Edit & Delete Expenses:** Log date (`YYYY-MM-DD` with `-1d` / `Today` / `+1d` helpers), title, category, monetary amount (`BigDecimal` precision), payment method, and optional notes.
- **Category Classification & Custom Categories:** Includes 10 built-in categories (`Food & Dining`, `Groceries`, `Transportation`, `Utilities & Bills`, `Shopping`, `Healthcare`, `Entertainment`, `Education`, `Travel`, `Other`) plus instant creation of custom categories (`+ New`).
- **Real-Time Expenditure Calculations:** Displays Filtered Total Expenditure, Average Expense, Transaction Count, Today's Spending, This Month's Spending against a configurable Monthly Budget progress bar, and Top Spending Category.
- **Search & Multi-Criteria Filtering:** Live keyword search across title/category/payment/notes, category filter, and date range presets (`All Time`, `Today`, `Last 7 Days`, `This Month`, `Custom Range`).
- **Interactive Analytics & Charts:** Custom Java2D Donut Chart (category distribution) and Vertical Bar Chart (recent daily spending trend) alongside a Category Summary table.
- **CSV Persistence & Export:** Automatically saves data in `data/expenses.csv`, `data/categories.txt`, and `data/settings.properties`, and supports exporting filtered views to `.csv`.
- **Currency Conversion (`USD`, `INR`, `EUR`, `GBP`):** Switching currencies in the header converts all recorded expense amounts and the monthly budget using exchange rates relative to USD (`1 USD = 85.00 Rs. | 0.92 EUR | 0.79 GBP`) and persists converted values.

## Project Structure

```text
DailyExpenseTracker/
├── build.xml                         # NetBeans Ant build file
├── manifest.mf                       # JAR manifest
├── nbproject/
│   ├── project.xml                   # NetBeans J2SE project descriptor
│   ├── project.properties            # JDK 17 & main class configuration
│   └── build-impl.xml                # Ant compile, jar, test, run targets
├── src/com/expensetracker/
│   ├── App.java                      # Swing application entry point
│   ├── model/
│   │   ├── Expense.java              # Expense domain model
│   │   ├── ExpenseFilter.java        # Filter criteria & date presets
│   │   └── ExpenseSummary.java       # Aggregated expenditure summary
│   ├── storage/
│   │   ├── ExpenseRepository.java    # Persistence interface
│   │   └── CsvExpenseRepository.java # CSV & properties file storage
│   ├── service/
│   │   └── ExpenseService.java       # Validation, CRUD, filtering & totals
│   └── ui/
│       ├── Theme.java                # Typography, colors & category palette
│       ├── ExpenseChartPanels.java   # Java2D Donut & Bar charts
│       └── MainFrame.java            # Primary Swing GUI frame
├── test/com/expensetracker/
│   └── ExpenseServiceTest.java       # Automated backend verification tests
├── docs/
│   └── Project_Report.md             # Full project report for submission
└── screenshots/                      # Live application screenshots
```

## Opening & Running in Apache NetBeans IDE

1. Open **Apache NetBeans IDE**.
2. Click **File -> Open Project...** (`Ctrl+Shift+O`).
3. Browse to `DailyExpenseTracker` and click **Open Project**.
4. Right-click the project in the **Projects** pane and select **Clean and Build** (`Shift+F11`).
5. Click **Run Project** (`F6`) to launch the Java Swing GUI.
6. To run automated backend tests from command line using NetBeans Ant:
   ```powershell
   & "C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat" test
   ```

## Running the Executable JAR

```powershell
java -jar dist\DailyExpenseTracker.jar
```

## Publishing to GitHub (Optional)

```powershell
git init
git add .
git commit -m "Initial commit: Daily Expense Tracker (Java Swing + NetBeans)"
git branch -M main
git remote add origin https://github.com/<your-username>/DailyExpenseTracker.git
git push -u origin main
```
