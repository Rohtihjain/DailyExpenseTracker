# Daily Expense Tracker

**A desktop application in Java 17 and Java Swing to record daily expenses, classify them into categories, and calculate total expenditure — with budgets, filters, CSV persistence, and custom Java2D charts.**

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![IDE](https://img.shields.io/badge/IDE-Apache%20NetBeans-1B6AC6?logo=apachenetbeanside&logoColor=white)](https://netbeans.apache.org/)
[![Build](https://img.shields.io/badge/Build-Apache%20Ant-BF4000?logo=apacheant&logoColor=white)](https://ant.apache.org/)
[![Tests](https://img.shields.io/badge/Tests-5%2F5%20passed-brightgreen)](#testing)

**Repository:** https://github.com/Rohtihjain/DailyExpenseTracker  
**Assignment Report (PDF, 71 pages):** [`docs/CSD207B_Assignment_DailyExpenseTracker_RohithJain.pdf`](docs/CSD207B_Assignment_DailyExpenseTracker_RohithJain.pdf)  
**Project Report (Markdown):** [`docs/Project_Report.md`](docs/Project_Report.md)

---

## Screenshots

| Main Dashboard & Expenses Ledger | Category Analytics & Charts |
| :---: | :---: |
| <img src="screenshots/01_main_ledger.png" alt="Main dashboard with KPI cards, expense form, filters, and expense ledger table" width="100%"> | <img src="screenshots/02_analytics_charts.png" alt="Analytics tab with category donut chart, daily trend bar chart, and category summary" width="100%"> |
| **Editing an Expense** | **Real-Time Currency Conversion (USD → INR)** |
| <img src="screenshots/03_edit_expense_mode.png" alt="Editing an existing expense from the ledger" width="100%"> | <img src="screenshots/04_currency_converted_inr.png" alt="All amounts and budget converted from USD to INR" width="100%"> |

---

## Problem Statement

> Develop an application to record daily expenses, classify them into categories, and calculate total expenditure.

Manual tracking in notebooks or plain spreadsheets makes it hard to answer everyday questions: *How much did I spend today? Which category takes the largest share of my budget? Am I within my monthly limit?* **Daily Expense Tracker** answers these instantly with a clean desktop GUI backed by validated Java logic and persistent local storage.

---

## Features

- **Expense Management (CRUD):** Add, edit, and delete expenses with date (`YYYY-MM-DD`, plus `-1d`, `Today`, `+1d` helpers), title, category, amount, payment method (`UPI`, `Cash`, `Debit Card`, `Credit Card`, `Net Banking`), and optional notes. Double-click a row or use **Edit Selected** to load a record for editing.
- **Category Classification:** 10 built-in categories — `Food & Dining`, `Groceries`, `Transportation`, `Utilities & Bills`, `Shopping`, `Healthcare`, `Entertainment`, `Education`, `Travel`, and `Other` — plus user-defined custom categories via **+ New**, persisted across sessions.
- **Real-Time Expenditure Calculation:** Four KPI cards show **Total Expenditure** (current filter), **Today's Spending**, **This Month** against a configurable **Monthly Budget** progress bar, and **Top Category**. All money math uses `BigDecimal` with `HALF_UP` rounding — no floating-point drift.
- **Search & Multi-Criteria Filtering:** Live keyword search across title, category, payment method, and notes; category dropdown; date presets `All Time`, `Today`, `Last 7 Days`, `This Month`, or a custom range.
- **Visual Analytics:** A custom Java2D **Category Breakdown Donut Chart**, a **Daily Spending Trend Bar Chart**, and a sortable **Category Summary** table (transactions, total, share %) computed for the active filter.
- **CSV Import/Export & Persistence:** Data is stored locally in CSV (`data/expenses.csv`), text (`data/categories.txt`), and properties (`data/settings.properties`). **Export CSV** saves the current filtered view.
- **Currency Conversion:** Switch between `USD`, `INR`, `EUR`, and `GBP` from the header; all recorded amounts and the monthly budget are converted in place and persisted (`1 USD = 85.00 INR = 0.92 EUR = 0.79 GBP`).
- **First-Run Experience:** Creates local storage automatically and seeds realistic sample expenses on first launch; **Reset Sample** restores them at any time.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Java 17 (Temurin OpenJDK 17.0.16) |
| GUI | Java Swing, Java2D (`Graphics2D`), system Look & Feel |
| Persistence | Java NIO / `java.io` — RFC-4180 CSV, `Properties` |
| Numerics | `java.math.BigDecimal`, `java.time.LocalDate` |
| Build | Apache Ant via NetBeans J2SE project (`build.xml`, `nbproject/`) |
| Testing | Custom dependency-free test runner (`ExpenseServiceTest`) |
| IDE | Apache NetBeans (project opens directly) |

No third-party libraries are required — everything uses the JDK standard library.

---

## Architecture

A layered, MVC-inspired design keeps UI, domain rules, and persistence separate:

```mermaid
flowchart TD
    A["App.java<br/>entry point, Swing EDT"] --> B["MainFrame.java<br/>Swing GUI"]
    B --> C["ExpenseChartPanels.java<br/>Donut & Bar charts"]
    B --> D["ExpenseService.java<br/>validation, CRUD, filtering, totals"]
    D --> E["Expense / ExpenseFilter / ExpenseSummary<br/>domain models"]
    D --> F["ExpenseRepository.java<br/>interface"]
    F --> G["CsvExpenseRepository.java<br/>expenses.csv · categories.txt · settings.properties"]
```

| Package | Class | Responsibility |
| :--- | :--- | :--- |
| `com.expensetracker` | `App` | Sets the system Look & Feel and launches `MainFrame` on the Swing Event Dispatch Thread. |
| `com.expensetracker.model` | `Expense` | Domain entity: id, date, title, category, amount, payment method, notes. |
| `com.expensetracker.model` | `ExpenseFilter` | Search text, category, date preset (`ALL`, `TODAY`, `LAST_7_DAYS`, `THIS_MONTH`, `CUSTOM`), and custom date bounds. |
| `com.expensetracker.model` | `ExpenseSummary` | Immutable aggregate: filtered total, today's total, this month's total, average, count, top category, per-category and per-day totals. |
| `com.expensetracker.storage` | `ExpenseRepository` | Persistence interface for expenses, custom categories, budget, and currency. |
| `com.expensetracker.storage` | `CsvExpenseRepository` | Thread-safe CSV reader/writer and properties storage. |
| `com.expensetracker.service` | `ExpenseService` | Input validation, CRUD, classification, multi-criteria filters, sample data, summary calculations. |
| `com.expensetracker.ui` | `Theme` | Colors, typography, and category color palette. |
| `com.expensetracker.ui` | `ExpenseChartPanels` | Custom Java2D donut and bar chart panels. |
| `com.expensetracker.ui` | `MainFrame` | Header toolbar, KPI cards, add/edit form, filter bar, ledger table, analytics tab. |

---

## Programming Paradigms Demonstrated

This project was built for **CSD207B – Programming Paradigms**, so the design deliberately exercises four paradigms:

| Paradigm | Where it appears |
| :--- | :--- |
| **Object-Oriented** (primary) | Encapsulated model classes (`Expense`, `ExpenseSummary`), abstraction and polymorphism through the `ExpenseRepository` interface and `CsvExpenseRepository` implementation, composition in `ExpenseService`, enums with state (`Currency`, `DatePreset`), Swing inheritance (`JPanel`, `JFrame`). |
| **Procedural** | Sequential validation and calculation pipelines in `ExpenseService` (validate → mutate → persist → recalculate summary; deterministic helper routines for parsing amounts and dates). |
| **Event-Driven** (supporting) | Swing listener callbacks (`ActionListener`, `DocumentListener`, `ListSelectionListener`, `MouseListener`), decoupled UI updates triggered by user actions and the EDT. |
| **Functional / Declarative** (supporting) | Java Streams and lambdas for filtering (`ExpenseFilter` predicates), grouping by category/day (`Collectors.groupingBy`, `summing`), sorted rankings, and `Comparator` pipelines; `BigDecimal` reductions. |

---

## Project Structure

```text
DailyExpenseTracker/
├── build.xml                          # NetBeans Ant build entry point
├── manifest.mf                        # JAR manifest (Main-Class)
├── nbproject/                         # NetBeans J2SE project configuration
├── src/com/expensetracker/
│   ├── App.java                       # Application entry point
│   ├── model/
│   │   ├── Expense.java               # Expense domain model
│   │   ├── ExpenseFilter.java         # Filter criteria & date presets
│   │   └── ExpenseSummary.java        # Aggregated expenditure summary
│   ├── service/
│   │   └── ExpenseService.java        # Validation, CRUD, filtering, totals
│   ├── storage/
│   │   ├── ExpenseRepository.java     # Persistence interface
│   │   └── CsvExpenseRepository.java  # CSV, categories, properties storage
│   └── ui/
│       ├── Theme.java                 # Typography, palette, category colors
│       ├── ExpenseChartPanels.java    # Java2D donut & bar charts
│       └── MainFrame.java             # Main Swing window
├── test/com/expensetracker/
│   └── ExpenseServiceTest.java        # Automated backend verification (5 suites)
├── screenshots/                       # Application screenshots
└── docs/
    ├── CSD207B_Assignment_DailyExpenseTracker_RohithJain.pdf
    ├── CSD207B_Assignment_DailyExpenseTracker_RohithJain.docx
    ├── Project_Report.md
    └── assets/                        # Architecture, flowchart, GUI hierarchy diagrams
```

`build/`, `dist/`, and `data/` are generated locally and ignored by Git.

---

## Getting Started

### Prerequisites

- **JDK 17 or newer** on `PATH` (`java -version` should report 17+).
- One of:
  - **Apache NetBeans IDE** (recommended; bundled Ant is included), or
  - **Apache Ant** plus a JDK (`ant -version`).

### Option 1 — Run from NetBeans IDE

1. Open **Apache NetBeans IDE**.
2. **File → Open Project…** (`Ctrl+Shift+O`) and select the `DailyExpenseTracker` folder.
3. Right-click the project → **Clean and Build** (`Shift+F11`).
4. Press **Run Project** (`F6`) to launch the GUI.

### Option 2 — Run from the command line (Ant)

From the project root:

```powershell
ant clean jar test
java -jar dist\DailyExpenseTracker.jar
```

If Ant is not on `PATH`, use NetBeans' bundled copy:

```powershell
& "C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat" clean jar test
java -jar dist\DailyExpenseTracker.jar
```

On macOS/Linux, substitute `./dist/DailyExpenseTracker.jar`.

> The JAR is not committed to Git (it is a build output). Build once to generate `dist/DailyExpenseTracker.jar`, or launch the app directly with `ant run`.

---

## Data Storage & First Run

On first launch the app creates a local `data/` folder next to the working directory:

| File | Purpose |
| :--- | :--- |
| `data/expenses.csv` | All expenses in RFC-4180 CSV (quoted fields, commas, and embedded quotes supported). |
| `data/categories.txt` | Custom categories added via **+ New**. |
| `data/settings.properties` | Monthly budget and selected currency. |

If `expenses.csv` is empty or missing, the app seeds a realistic 12-entry sample ledger spread over recent days. Use **Reset Sample** in the header to restore it, **Set Budget** to change the monthly limit (default `$1,500.00`), and **Export CSV** to save the current filtered view.

---

## Testing

`test/com/expensetracker/ExpenseServiceTest.java` is a self-contained verification suite with no external test framework. Run it with:

```powershell
ant test
```

or as part of:

```powershell
ant clean jar test
```

| Test suite | Verifies |
| :--- | :--- |
| `testAddUpdateDeleteAndTotals` | Adding, updating, and deleting expenses correctly recalculates total, today's total, count, and top category. |
| `testFilteringAndCategoryClassification` | Custom categories, category filtering, `TODAY` preset, and keyword search matching notes. |
| `testCsvPersistenceRoundTrip` | Titles containing commas/quotes, monthly budget, and currency survive save → reload. |
| `testCurrencyConversionUpdatesAmountsAndBudget` | `USD → INR → USD` converts every expense and the budget precisely and persists the result. |
| `testValidationRejectsBadInputs` | Blank titles and non-positive amounts throw `IllegalArgumentException`. |

Expected result:

```text
ALL TESTS PASSED (5/5 test suites).
BUILD SUCCESSFUL
```

Verified with Temurin JDK 17.0.16 and Apache Ant 1.10.17.

---

## Assignment & Report

This repository accompanies the **CSD207B – Programming Paradigms** assignment submission.

| Item | Link |
| :--- | :--- |
| Full assignment report (PDF, 71 pages) | [`docs/CSD207B_Assignment_DailyExpenseTracker_RohithJain.pdf`](docs/CSD207B_Assignment_DailyExpenseTracker_RohithJain.pdf) |
| Editable report (DOCX) | [`docs/CSD207B_Assignment_DailyExpenseTracker_RohithJain.docx`](docs/CSD207B_Assignment_DailyExpenseTracker_RohithJain.docx) |
| Project report (Markdown) | [`docs/Project_Report.md`](docs/Project_Report.md) |
| Diagrams (architecture, flowchart, GUI hierarchy) | [`docs/assets/`](docs/assets/) |

**Student:** Rohith Jain · **Register No.:** 25ETCS002248  
**Course:** CSD207B – Programming Paradigms

---

## Author

**Rohith Jain**  
GitHub: [@Rohtihjain](https://github.com/Rohtihjain)  
Repository: https://github.com/Rohtihjain/DailyExpenseTracker

---

## Acknowledgements

- Built as an academic project for CSD207B – Programming Paradigms.
- Uses only the Java Standard Library (Swing, Java2D, `java.nio.file`, `java.math`, `java.time`, `java.util.stream`).
