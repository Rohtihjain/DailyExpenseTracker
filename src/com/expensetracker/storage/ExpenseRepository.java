package com.expensetracker.storage;

import com.expensetracker.model.Expense;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

/**
 * Persistence contract for expense records, categories, and user preferences.
 */
public interface ExpenseRepository {

    List<Expense> loadAll() throws IOException;

    void saveAll(List<Expense> expenses) throws IOException;

    List<String> loadCustomCategories() throws IOException;

    void saveCustomCategories(List<String> categories) throws IOException;

    BigDecimal loadMonthlyBudget() throws IOException;

    void saveMonthlyBudget(BigDecimal budget) throws IOException;

    String loadCurrencySymbol() throws IOException;

    void saveCurrencySymbol(String symbol) throws IOException;

    void exportToCsv(List<Expense> expenses, Path destination) throws IOException;
}
