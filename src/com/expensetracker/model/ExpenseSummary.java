package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated expenditure summary computed by the backend service
 * for a set of expenses (filtered or overall).
 */
public class ExpenseSummary {
    private final BigDecimal totalAmount;
    private final BigDecimal todayAmount;
    private final BigDecimal thisMonthAmount;
    private final BigDecimal averageExpense;
    private final int transactionCount;
    private final String topCategory;
    private final BigDecimal topCategoryAmount;
    private final Map<String, BigDecimal> categoryTotals;
    private final Map<String, Integer> categoryCounts;
    private final Map<LocalDate, BigDecimal> dailyTotals;

    public ExpenseSummary(
            BigDecimal totalAmount,
            BigDecimal todayAmount,
            BigDecimal thisMonthAmount,
            BigDecimal averageExpense,
            int transactionCount,
            String topCategory,
            BigDecimal topCategoryAmount,
            Map<String, BigDecimal> categoryTotals,
            Map<String, Integer> categoryCounts,
            Map<LocalDate, BigDecimal> dailyTotals) {
        this.totalAmount = totalAmount;
        this.todayAmount = todayAmount;
        this.thisMonthAmount = thisMonthAmount;
        this.averageExpense = averageExpense;
        this.transactionCount = transactionCount;
        this.topCategory = topCategory;
        this.topCategoryAmount = topCategoryAmount;
        this.categoryTotals = Collections.unmodifiableMap(new LinkedHashMap<>(categoryTotals));
        this.categoryCounts = Collections.unmodifiableMap(new LinkedHashMap<>(categoryCounts));
        this.dailyTotals = Collections.unmodifiableMap(new LinkedHashMap<>(dailyTotals));
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getTodayAmount() {
        return todayAmount;
    }

    public BigDecimal getThisMonthAmount() {
        return thisMonthAmount;
    }

    public BigDecimal getAverageExpense() {
        return averageExpense;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public String getTopCategory() {
        return topCategory;
    }

    public BigDecimal getTopCategoryAmount() {
        return topCategoryAmount;
    }

    public Map<String, BigDecimal> getCategoryTotals() {
        return categoryTotals;
    }

    public Map<String, Integer> getCategoryCounts() {
        return categoryCounts;
    }

    public Map<LocalDate, BigDecimal> getDailyTotals() {
        return dailyTotals;
    }
}
