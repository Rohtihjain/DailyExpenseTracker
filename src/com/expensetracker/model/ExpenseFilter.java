package com.expensetracker.model;

import java.time.LocalDate;

/**
 * Filter criteria used to query and aggregate expenses.
 */
public class ExpenseFilter {
    public enum DatePreset {
        ALL("All Time"),
        TODAY("Today"),
        LAST_7_DAYS("Last 7 Days"),
        THIS_MONTH("This Month"),
        CUSTOM("Custom Range");

        private final String label;

        DatePreset(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private String searchQuery;
    private String category; // null or "All Categories" means no category filter
    private DatePreset datePreset;
    private LocalDate startDate;
    private LocalDate endDate;

    public ExpenseFilter() {
        this.searchQuery = "";
        this.category = "All Categories";
        this.datePreset = DatePreset.ALL;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery == null ? "" : searchQuery.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = (category == null || category.isBlank()) ? "All Categories" : category.trim();
    }

    public DatePreset getDatePreset() {
        return datePreset;
    }

    public void setDatePreset(DatePreset datePreset) {
        this.datePreset = datePreset == null ? DatePreset.ALL : datePreset;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
