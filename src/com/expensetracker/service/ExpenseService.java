package com.expensetracker.service;

import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseFilter;
import com.expensetracker.model.ExpenseSummary;
import com.expensetracker.storage.ExpenseRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Core backend service handling validation, expense management,
 * category classification, filtering, and expenditure aggregation.
 */
public class ExpenseService {

    public enum Currency {
        USD("USD ($)", "$", new BigDecimal("1.00")),
        INR("INR (Rs.)", "Rs.", new BigDecimal("85.00")),
        EUR("EUR", "EUR", new BigDecimal("0.92")),
        GBP("GBP", "GBP", new BigDecimal("0.79"));

        private final String displayName;
        private final String symbol;
        private final BigDecimal rateFromUsd;

        Currency(String displayName, String symbol, BigDecimal rateFromUsd) {
            this.displayName = displayName;
            this.symbol = symbol;
            this.rateFromUsd = rateFromUsd;
        }

        public String getSymbol() {
            return symbol;
        }

        public BigDecimal getRateFromUsd() {
            return rateFromUsd;
        }

        public static Currency fromSymbol(String symbol) {
            if (symbol != null) {
                String trimmed = symbol.trim();
                for (Currency c : values()) {
                    if (c.symbol.equalsIgnoreCase(trimmed)
                            || c.name().equalsIgnoreCase(trimmed)
                            || c.displayName.equalsIgnoreCase(trimmed)) {
                        return c;
                    }
                }
            }
            return USD;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public static final List<String> DEFAULT_CATEGORIES = List.of(
            "Food & Dining",
            "Groceries",
            "Transportation",
            "Utilities & Bills",
            "Shopping",
            "Healthcare",
            "Entertainment",
            "Education",
            "Travel",
            "Other"
    );

    public static final List<String> PAYMENT_METHODS = List.of(
            "UPI",
            "Cash",
            "Debit Card",
            "Credit Card",
            "Net Banking"
    );

    private final ExpenseRepository repository;
    private final List<Expense> expenses = new ArrayList<>();
    private final List<String> customCategories = new ArrayList<>();
    private BigDecimal monthlyBudget = new BigDecimal("1500.00");
    private String currencySymbol = "$";

    public ExpenseService(ExpenseRepository repository) throws IOException {
        this.repository = repository;
        reload();
    }

    public synchronized void reload() throws IOException {
        expenses.clear();
        expenses.addAll(repository.loadAll());
        customCategories.clear();
        for (String cat : repository.loadCustomCategories()) {
            if (!DEFAULT_CATEGORIES.contains(cat) && !customCategories.contains(cat)) {
                customCategories.add(cat);
            }
        }
        monthlyBudget = repository.loadMonthlyBudget();
        currencySymbol = repository.loadCurrencySymbol();

        // Seed realistic sample expenses on first launch if no data exists yet
        if (expenses.isEmpty()) {
            seedSampleExpensesInternal();
            repository.saveAll(expenses);
        }
    }

    public synchronized List<Expense> getAllExpenses() {
        List<Expense> sorted = new ArrayList<>(expenses);
        sorted.sort(Comparator.comparing(Expense::getDate).reversed().thenComparing(Expense::getId));
        return Collections.unmodifiableList(sorted);
    }

    public synchronized List<Expense> filterExpenses(ExpenseFilter filter) {
        LocalDate today = LocalDate.now();
        String query = filter.getSearchQuery().toLowerCase(Locale.ROOT);
        String catFilter = filter.getCategory();
        boolean filterByCategory = catFilter != null && !catFilter.equalsIgnoreCase("All Categories");

        LocalDate rangeStart = null;
        LocalDate rangeEnd = null;
        switch (filter.getDatePreset()) {
            case TODAY -> {
                rangeStart = today;
                rangeEnd = today;
            }
            case LAST_7_DAYS -> {
                rangeStart = today.minusDays(6);
                rangeEnd = today;
            }
            case THIS_MONTH -> {
                rangeStart = today.withDayOfMonth(1);
                rangeEnd = today;
            }
            case CUSTOM -> {
                rangeStart = filter.getStartDate();
                rangeEnd = filter.getEndDate();
            }
            case ALL -> {
                // No date restriction
            }
        }

        List<Expense> result = new ArrayList<>();
        for (Expense e : expenses) {
            if (filterByCategory && !e.getCategory().equalsIgnoreCase(catFilter)) {
                continue;
            }
            if (rangeStart != null && e.getDate().isBefore(rangeStart)) {
                continue;
            }
            if (rangeEnd != null && e.getDate().isAfter(rangeEnd)) {
                continue;
            }
            if (!query.isEmpty()) {
                boolean matches = e.getTitle().toLowerCase(Locale.ROOT).contains(query)
                        || e.getCategory().toLowerCase(Locale.ROOT).contains(query)
                        || e.getPaymentMethod().toLowerCase(Locale.ROOT).contains(query)
                        || e.getNotes().toLowerCase(Locale.ROOT).contains(query);
                if (!matches) {
                    continue;
                }
            }
            result.add(e);
        }

        result.sort(Comparator.comparing(Expense::getDate).reversed().thenComparing(Expense::getId));
        return result;
    }

    public synchronized Expense addExpense(
            LocalDate date,
            String title,
            String category,
            BigDecimal amount,
            String paymentMethod,
            String notes) throws IOException {
        validateExpenseInput(date, title, category, amount);
        String normalizedCategory = category.trim();
        ensureCategoryKnown(normalizedCategory);

        String id = "EXP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        Expense expense = new Expense(
                id,
                date,
                title.trim(),
                normalizedCategory,
                amount.setScale(2, RoundingMode.HALF_UP),
                paymentMethod,
                notes);
        expenses.add(expense);
        repository.saveAll(expenses);
        return expense;
    }

    public synchronized Expense updateExpense(
            String id,
            LocalDate date,
            String title,
            String category,
            BigDecimal amount,
            String paymentMethod,
            String notes) throws IOException {
        validateExpenseInput(date, title, category, amount);
        String normalizedCategory = category.trim();
        ensureCategoryKnown(normalizedCategory);

        Expense existing = findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Expense record not found: " + id);
        }
        existing.setDate(date);
        existing.setTitle(title.trim());
        existing.setCategory(normalizedCategory);
        existing.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        existing.setPaymentMethod(paymentMethod);
        existing.setNotes(notes);
        repository.saveAll(expenses);
        return existing;
    }

    public synchronized boolean deleteExpense(String id) throws IOException {
        boolean removed = expenses.removeIf(e -> e.getId().equals(id));
        if (removed) {
            repository.saveAll(expenses);
        }
        return removed;
    }

    public synchronized void clearAllExpenses() throws IOException {
        expenses.clear();
        repository.saveAll(expenses);
    }

    public synchronized void loadSampleData() throws IOException {
        expenses.clear();
        seedSampleExpensesInternal();
        repository.saveAll(expenses);
    }

    public synchronized ExpenseSummary calculateSummary(List<Expense> scopedExpenses) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal todayTotal = BigDecimal.ZERO;
        BigDecimal thisMonthTotal = BigDecimal.ZERO;

        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        Map<String, Integer> categoryCounts = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> dailyTotals = new TreeMap<>();

        for (Expense e : scopedExpenses) {
            BigDecimal amt = e.getAmount();
            total = total.add(amt);
            categoryTotals.merge(e.getCategory(), amt, BigDecimal::add);
            categoryCounts.merge(e.getCategory(), 1, Integer::sum);
            dailyTotals.merge(e.getDate(), amt, BigDecimal::add);
        }

        // Today and This Month KPIs reflect the complete ledger for accurate daily/monthly awareness
        for (Expense e : expenses) {
            if (e.getDate().equals(today)) {
                todayTotal = todayTotal.add(e.getAmount());
            }
            if (!e.getDate().isBefore(monthStart) && !e.getDate().isAfter(today)) {
                thisMonthTotal = thisMonthTotal.add(e.getAmount());
            }
        }

        // Sort categoryTotals descending by amount
        List<Map.Entry<String, BigDecimal>> sortedCats = new ArrayList<>(categoryTotals.entrySet());
        sortedCats.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        Map<String, BigDecimal> orderedCategoryTotals = new LinkedHashMap<>();
        for (Map.Entry<String, BigDecimal> entry : sortedCats) {
            orderedCategoryTotals.put(entry.getKey(), entry.getValue().setScale(2, RoundingMode.HALF_UP));
        }

        String topCategory = sortedCats.isEmpty() ? "None" : sortedCats.get(0).getKey();
        BigDecimal topCategoryAmount = sortedCats.isEmpty()
                ? BigDecimal.ZERO
                : sortedCats.get(0).getValue().setScale(2, RoundingMode.HALF_UP);

        BigDecimal average = scopedExpenses.isEmpty()
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(scopedExpenses.size()), 2, RoundingMode.HALF_UP);

        return new ExpenseSummary(
                total.setScale(2, RoundingMode.HALF_UP),
                todayTotal.setScale(2, RoundingMode.HALF_UP),
                thisMonthTotal.setScale(2, RoundingMode.HALF_UP),
                average,
                scopedExpenses.size(),
                topCategory,
                topCategoryAmount,
                orderedCategoryTotals,
                categoryCounts,
                dailyTotals);
    }

    public synchronized List<String> getAllCategories() {
        List<String> all = new ArrayList<>(DEFAULT_CATEGORIES);
        for (String custom : customCategories) {
            if (!all.contains(custom)) {
                all.add(custom);
            }
        }
        return Collections.unmodifiableList(all);
    }

    public synchronized void addCustomCategory(String categoryName) throws IOException {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        String trimmed = categoryName.trim();
        for (String existing : getAllCategories()) {
            if (existing.equalsIgnoreCase(trimmed)) {
                throw new IllegalArgumentException("Category already exists: " + existing);
            }
        }
        customCategories.add(trimmed);
        repository.saveCustomCategories(customCategories);
    }

    public synchronized BigDecimal getMonthlyBudget() {
        return monthlyBudget;
    }

    public synchronized void setMonthlyBudget(BigDecimal budget) throws IOException {
        if (budget == null || budget.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly budget must be greater than zero.");
        }
        this.monthlyBudget = budget.setScale(2, RoundingMode.HALF_UP);
        repository.saveMonthlyBudget(this.monthlyBudget);
    }

    public synchronized String getCurrencySymbol() {
        return currencySymbol;
    }

    public synchronized Currency getCurrentCurrency() {
        return Currency.fromSymbol(currencySymbol);
    }

    public synchronized void changeCurrency(Currency targetCurrency) throws IOException {
        if (targetCurrency == null) {
            throw new IllegalArgumentException("Currency cannot be null.");
        }
        Currency currentCurrency = getCurrentCurrency();
        if (currentCurrency == targetCurrency && currencySymbol.equals(targetCurrency.getSymbol())) {
            return;
        }

        BigDecimal oldRate = currentCurrency.getRateFromUsd();
        BigDecimal newRate = targetCurrency.getRateFromUsd();

        for (Expense expense : expenses) {
            BigDecimal converted = convertAmount(expense.getAmount(), oldRate, newRate);
            expense.setAmount(converted);
        }

        this.monthlyBudget = convertAmount(this.monthlyBudget, oldRate, newRate);
        this.currencySymbol = targetCurrency.getSymbol();

        repository.saveAll(expenses);
        repository.saveMonthlyBudget(this.monthlyBudget);
        repository.saveCurrencySymbol(this.currencySymbol);
    }

    public synchronized void setCurrencySymbol(String symbol) throws IOException {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Currency symbol cannot be empty.");
        }
        changeCurrency(Currency.fromSymbol(symbol));
    }

    private static BigDecimal convertAmount(BigDecimal amount, BigDecimal oldRate, BigDecimal newRate) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal converted = amount
                .multiply(newRate)
                .divide(oldRate, 6, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
        return converted.compareTo(BigDecimal.ZERO) <= 0 ? new BigDecimal("0.01") : converted;
    }

    public synchronized void exportExpenses(List<Expense> toExport, Path destination) throws IOException {
        repository.exportToCsv(toExport, destination);
    }

    public synchronized Expense findById(String id) {
        for (Expense e : expenses) {
            if (e.getId().equals(id)) {
                return e;
            }
        }
        return null;
    }

    private void ensureCategoryKnown(String category) throws IOException {
        for (String known : getAllCategories()) {
            if (known.equalsIgnoreCase(category)) {
                return;
            }
        }
        customCategories.add(category);
        repository.saveCustomCategories(customCategories);
    }

    private void validateExpenseInput(LocalDate date, String title, String category, BigDecimal amount) {
        if (date == null) {
            throw new IllegalArgumentException("Please enter a valid date (YYYY-MM-DD).");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Expense title cannot be empty.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Please select or enter a category.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
    }

    private void seedSampleExpensesInternal() {
        LocalDate today = LocalDate.now();
        Object[][] samples = {
                {"EXP-1001", today, "Morning Coffee & Breakfast", "Food & Dining", "12.50", "UPI", "Cafe latte and croissant"},
                {"EXP-1002", today, "Metro Transit Pass", "Transportation", "18.00", "Debit Card", "Commute recharge"},
                {"EXP-1003", today.minusDays(1), "Weekly Fresh Produce", "Groceries", "64.80", "Credit Card", "Vegetables, fruits, milk"},
                {"EXP-1004", today.minusDays(1), "Electricity & Fiber Bill", "Utilities & Bills", "92.40", "Net Banking", "Monthly utility cycle"},
                {"EXP-1005", today.minusDays(2), "Pharmacy & Vitamins", "Healthcare", "28.75", "UPI", "Routine wellness"},
                {"EXP-1006", today.minusDays(2), "Team Lunch Bistro", "Food & Dining", "34.20", "Credit Card", "Lunch near campus"},
                {"EXP-1007", today.minusDays(3), "Java Programming Reference Book", "Education", "45.00", "Debit Card", "Technical study material"},
                {"EXP-1008", today.minusDays(4), "Running Shoes", "Shopping", "79.99", "Credit Card", "Sports outlet discount"},
                {"EXP-1009", today.minusDays(5), "Movie Tickets & Snacks", "Entertainment", "26.50", "UPI", "Weekend cinema"},
                {"EXP-1010", today.minusDays(6), "Fuel Refill", "Transportation", "42.00", "Cash", "City commute tank top-up"},
                {"EXP-1011", today.minusDays(8), "Supermarket Pantry Restock", "Groceries", "53.60", "Debit Card", "Rice, pulses, spices"},
                {"EXP-1012", today.minusDays(10), "Weekend Train Ticket", "Travel", "68.00", "Net Banking", "Intercity round trip"}
        };

        BigDecimal rate = getCurrentCurrency().getRateFromUsd();
        for (Object[] row : samples) {
            BigDecimal baseUsd = new BigDecimal((String) row[4]);
            BigDecimal scaled = baseUsd.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            expenses.add(new Expense(
                    (String) row[0],
                    (LocalDate) row[1],
                    (String) row[2],
                    (String) row[3],
                    scaled,
                    (String) row[5],
                    (String) row[6]));
        }
    }
}