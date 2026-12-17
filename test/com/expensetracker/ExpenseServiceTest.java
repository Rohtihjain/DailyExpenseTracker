package com.expensetracker;

import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseFilter;
import com.expensetracker.model.ExpenseSummary;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.storage.CsvExpenseRepository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Self-contained backend verification test suite runnable without external dependencies.
 */
public class ExpenseServiceTest {

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("expense_tracker_test_");
        try {
            testAddUpdateDeleteAndTotals(tempDir);
            testFilteringAndCategoryClassification(tempDir);
            testCsvPersistenceRoundTrip(tempDir);
            testCurrencyConversionUpdatesAmountsAndBudget(tempDir);
            testValidationRejectsBadInputs(tempDir);
            System.out.println("ALL TESTS PASSED (5/5 test suites).");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private static void testAddUpdateDeleteAndTotals(Path baseDir) throws Exception {
        Path dir = baseDir.resolve("case1");
        ExpenseService service = new ExpenseService(new CsvExpenseRepository(dir));
        service.clearAllExpenses();

        LocalDate today = LocalDate.now();
        Expense e1 = service.addExpense(today, "Lunch, Café \"Special\"", "Food & Dining",
                new BigDecimal("15.50"), "UPI", "With team");
        Expense e2 = service.addExpense(today.minusDays(1), "Bus Pass", "Transportation",
                new BigDecimal("24.50"), "Cash", "");

        ExpenseSummary summary = service.calculateSummary(service.getAllExpenses());
        assertEqual(new BigDecimal("40.00"), summary.getTotalAmount(), "Total expenditure after add");
        assertEqual(new BigDecimal("15.50"), summary.getTodayAmount(), "Today expenditure");
        assertEqual(2, summary.getTransactionCount(), "Transaction count");
        assertEqual("Transportation", summary.getTopCategory(), "Top category");

        service.updateExpense(e1.getId(), today, "Dinner", "Food & Dining",
                new BigDecimal("35.00"), "Credit Card", "Updated note");
        ExpenseSummary updated = service.calculateSummary(service.getAllExpenses());
        assertEqual(new BigDecimal("59.50"), updated.getTotalAmount(), "Total after update");
        assertEqual("Food & Dining", updated.getTopCategory(), "Top category after update");

        boolean deleted = service.deleteExpense(e2.getId());
        assertTrue(deleted, "Delete should return true");
        ExpenseSummary afterDelete = service.calculateSummary(service.getAllExpenses());
        assertEqual(new BigDecimal("35.00"), afterDelete.getTotalAmount(), "Total after delete");
        assertEqual(1, afterDelete.getTransactionCount(), "Count after delete");
    }

    private static void testFilteringAndCategoryClassification(Path baseDir) throws Exception {
        Path dir = baseDir.resolve("case2");
        ExpenseService service = new ExpenseService(new CsvExpenseRepository(dir));
        service.clearAllExpenses();

        LocalDate today = LocalDate.now();
        service.addCustomCategory("Subscriptions");
        service.addExpense(today, "Cloud Storage", "Subscriptions", new BigDecimal("9.99"), "Credit Card", "Monthly");
        service.addExpense(today.minusDays(10), "Groceries Haul", "Groceries", new BigDecimal("50.00"), "UPI", "Supermarket");
        service.addExpense(today, "Coffee", "Food & Dining", new BigDecimal("4.50"), "Cash", "");

        ExpenseFilter catFilter = new ExpenseFilter();
        catFilter.setCategory("Subscriptions");
        List<Expense> subs = service.filterExpenses(catFilter);
        assertEqual(1, subs.size(), "Category filter count");
        assertEqual("Cloud Storage", subs.get(0).getTitle(), "Filtered item title");

        ExpenseFilter dateFilter = new ExpenseFilter();
        dateFilter.setDatePreset(ExpenseFilter.DatePreset.TODAY);
        List<Expense> todayItems = service.filterExpenses(dateFilter);
        assertEqual(2, todayItems.size(), "Today filter count");

        ExpenseFilter searchFilter = new ExpenseFilter();
        searchFilter.setSearchQuery("supermarket");
        List<Expense> searchItems = service.filterExpenses(searchFilter);
        assertEqual(1, searchItems.size(), "Search filter matches notes");
    }

    private static void testCsvPersistenceRoundTrip(Path baseDir) throws Exception {
        Path dir = baseDir.resolve("case3");
        CsvExpenseRepository repo1 = new CsvExpenseRepository(dir);
        ExpenseService service1 = new ExpenseService(repo1);
        service1.clearAllExpenses();
        service1.setCurrencySymbol("Rs.");
        service1.setMonthlyBudget(new BigDecimal("2500.00"));
        service1.addExpense(LocalDate.now(), "Notebook, Pen \"Set\"", "Education",
                new BigDecimal("19.75"), "Debit Card", "Line1");

        // Reload from disk with a fresh repository/service instance
        ExpenseService service2 = new ExpenseService(new CsvExpenseRepository(dir));
        List<Expense> loaded = service2.getAllExpenses();
        assertEqual(1, loaded.size(), "Reloaded expense count");
        assertEqual("Notebook, Pen \"Set\"", loaded.get(0).getTitle(), "CSV quote/comma round-trip");
        assertEqual(new BigDecimal("2500.00"), service2.getMonthlyBudget(), "Reloaded monthly budget");
        assertEqual("Rs.", service2.getCurrencySymbol(), "Reloaded currency symbol");
    }

    private static void testCurrencyConversionUpdatesAmountsAndBudget(Path baseDir) throws Exception {
        Path dir = baseDir.resolve("case_currency");
        ExpenseService service = new ExpenseService(new CsvExpenseRepository(dir));
        service.clearAllExpenses();
        service.setMonthlyBudget(new BigDecimal("100.00"));
        service.addExpense(LocalDate.now(), "Coffee", "Food & Dining",
                new BigDecimal("10.00"), "Cash", "");

        // Convert USD -> INR (1 USD = 85.00 Rs.)
        service.changeCurrency(ExpenseService.Currency.INR);
        assertEqual("Rs.", service.getCurrencySymbol(), "Currency symbol after USD->INR");
        assertEqual(new BigDecimal("850.00"), service.getAllExpenses().get(0).getAmount(), "Converted INR amount");
        assertEqual(new BigDecimal("8500.00"), service.getMonthlyBudget(), "Converted INR budget");

        // Reload from disk and verify converted values persisted
        ExpenseService reloaded = new ExpenseService(new CsvExpenseRepository(dir));
        assertEqual(ExpenseService.Currency.INR, reloaded.getCurrentCurrency(), "Reloaded currency enum");
        assertEqual(new BigDecimal("850.00"), reloaded.getAllExpenses().get(0).getAmount(), "Persisted INR amount");

        // Convert INR -> USD and verify round-trip back to 10.00
        reloaded.changeCurrency(ExpenseService.Currency.USD);
        assertEqual(new BigDecimal("10.00"), reloaded.getAllExpenses().get(0).getAmount(), "Round-trip USD amount");
        assertEqual(new BigDecimal("100.00"), reloaded.getMonthlyBudget(), "Round-trip USD budget");
    }

    private static void testValidationRejectsBadInputs(Path baseDir) throws Exception {
        Path dir = baseDir.resolve("case4");
        ExpenseService service = new ExpenseService(new CsvExpenseRepository(dir));

        boolean threwEmptyTitle = false;
        try {
            service.addExpense(LocalDate.now(), "   ", "Other", new BigDecimal("10.00"), "Cash", "");
        } catch (IllegalArgumentException ex) {
            threwEmptyTitle = true;
        }
        assertTrue(threwEmptyTitle, "Empty title must throw IllegalArgumentException");

        boolean threwZeroAmount = false;
        try {
            service.addExpense(LocalDate.now(), "Valid", "Other", BigDecimal.ZERO, "Cash", "");
        } catch (IllegalArgumentException ex) {
            threwZeroAmount = true;
        }
        assertTrue(threwZeroAmount, "Zero amount must throw IllegalArgumentException");
    }

    private static void assertEqual(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + " failed: expected <" + expected + "> but got <" + actual + ">");
        }
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label + " failed");
        }
    }

    private static void deleteRecursively(Path root) throws Exception {
        if (!Files.exists(root)) return;
        try (var stream = Files.walk(root)) {
            stream.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (Exception ignored) {
                }
            });
        }
    }
}
