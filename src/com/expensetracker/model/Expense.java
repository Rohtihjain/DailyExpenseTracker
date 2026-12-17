package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a single daily expense record with date, title, category,
 * monetary amount, payment method, and optional notes.
 */
public class Expense {
    private final String id;
    private LocalDate date;
    private String title;
    private String category;
    private BigDecimal amount;
    private String paymentMethod;
    private String notes;

    public Expense(
            String id,
            LocalDate date,
            String title,
            String category,
            BigDecimal amount,
            String paymentMethod,
            String notes) {
        this.id = Objects.requireNonNull(id, "Expense ID cannot be null");
        this.date = Objects.requireNonNull(date, "Expense date cannot be null");
        this.title = Objects.requireNonNull(title, "Expense title cannot be null");
        this.category = Objects.requireNonNull(category, "Expense category cannot be null");
        this.amount = Objects.requireNonNull(amount, "Expense amount cannot be null");
        this.paymentMethod = paymentMethod == null || paymentMethod.isBlank() ? "Cash" : paymentMethod.trim();
        this.notes = notes == null ? "" : notes.trim();
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = Objects.requireNonNull(date, "Expense date cannot be null");
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title, "Expense title cannot be null");
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = Objects.requireNonNull(category, "Expense category cannot be null");
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = Objects.requireNonNull(amount, "Expense amount cannot be null");
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod == null || paymentMethod.isBlank() ? "Cash" : paymentMethod.trim();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Expense other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
