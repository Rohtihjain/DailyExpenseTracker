package com.expensetracker.storage;

import com.expensetracker.model.Expense;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * File-based persistence implementation storing expenses in CSV format
 * and categories/settings in lightweight text/properties files.
 */
public class CsvExpenseRepository implements ExpenseRepository {
    private static final String CSV_HEADER = "id,date,title,category,amount,paymentMethod,notes";

    private final Path dataDirectory;
    private final Path expensesFile;
    private final Path categoriesFile;
    private final Path settingsFile;

    public CsvExpenseRepository(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.expensesFile = dataDirectory.resolve("expenses.csv");
        this.categoriesFile = dataDirectory.resolve("categories.txt");
        this.settingsFile = dataDirectory.resolve("settings.properties");
    }

    @Override
    public synchronized List<Expense> loadAll() throws IOException {
        ensureDirectory();
        List<Expense> expenses = new ArrayList<>();
        if (!Files.exists(expensesFile)) {
            return expenses;
        }

        try (BufferedReader reader = Files.newBufferedReader(expensesFile, StandardCharsets.UTF_8)) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                if (isFirstLine) {
                    isFirstLine = false;
                    if (line.startsWith("id,date,")) {
                        continue;
                    }
                }
                List<String> fields = parseCsvLine(line);
                if (fields.size() >= 5) {
                    String id = fields.get(0);
                    LocalDate date = LocalDate.parse(fields.get(1));
                    String title = fields.get(2);
                    String category = fields.get(3);
                    BigDecimal amount = new BigDecimal(fields.get(4));
                    String paymentMethod = fields.size() > 5 ? fields.get(5) : "Cash";
                    String notes = fields.size() > 6 ? fields.get(6) : "";
                    expenses.add(new Expense(id, date, title, category, amount, paymentMethod, notes));
                }
            }
        }
        return expenses;
    }

    @Override
    public synchronized void saveAll(List<Expense> expenses) throws IOException {
        ensureDirectory();
        exportToCsv(expenses, expensesFile);
    }

    @Override
    public synchronized void exportToCsv(List<Expense> expenses, Path destination) throws IOException {
        Path parent = destination.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Expense expense : expenses) {
                writer.write(formatCsvRow(expense));
                writer.newLine();
            }
        }
    }

    @Override
    public synchronized List<String> loadCustomCategories() throws IOException {
        ensureDirectory();
        List<String> categories = new ArrayList<>();
        if (!Files.exists(categoriesFile)) {
            return categories;
        }
        for (String line : Files.readAllLines(categoriesFile, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !categories.contains(trimmed)) {
                categories.add(trimmed);
            }
        }
        return categories;
    }

    @Override
    public synchronized void saveCustomCategories(List<String> categories) throws IOException {
        ensureDirectory();
        Files.write(categoriesFile, categories, StandardCharsets.UTF_8);
    }

    @Override
    public synchronized BigDecimal loadMonthlyBudget() throws IOException {
        Properties props = loadProperties();
        String raw = props.getProperty("monthlyBudget", "1500.00");
        try {
            BigDecimal val = new BigDecimal(raw);
            return val.compareTo(BigDecimal.ZERO) > 0 ? val : new BigDecimal("1500.00");
        } catch (NumberFormatException e) {
            return new BigDecimal("1500.00");
        }
    }

    @Override
    public synchronized void saveMonthlyBudget(BigDecimal budget) throws IOException {
        Properties props = loadProperties();
        props.setProperty("monthlyBudget", budget.toPlainString());
        saveProperties(props);
    }

    @Override
    public synchronized String loadCurrencySymbol() throws IOException {
        Properties props = loadProperties();
        String symbol = props.getProperty("currencySymbol", "$");
        return symbol.isBlank() ? "$" : symbol;
    }

    @Override
    public synchronized void saveCurrencySymbol(String symbol) throws IOException {
        Properties props = loadProperties();
        props.setProperty("currencySymbol", symbol);
        saveProperties(props);
    }

    private Properties loadProperties() throws IOException {
        ensureDirectory();
        Properties props = new Properties();
        if (Files.exists(settingsFile)) {
            try (InputStream in = Files.newInputStream(settingsFile)) {
                props.load(in);
            }
        }
        return props;
    }

    private void saveProperties(Properties props) throws IOException {
        ensureDirectory();
        try (OutputStream out = Files.newOutputStream(settingsFile)) {
            props.store(out, "Daily Expense Tracker Settings");
        }
    }

    private void ensureDirectory() throws IOException {
        Files.createDirectories(dataDirectory);
    }

    private String formatCsvRow(Expense expense) {
        return String.join(",",
                escapeCsv(expense.getId()),
                escapeCsv(expense.getDate().toString()),
                escapeCsv(expense.getTitle()),
                escapeCsv(expense.getCategory()),
                escapeCsv(expense.getAmount().toPlainString()),
                escapeCsv(expense.getPaymentMethod()),
                escapeCsv(expense.getNotes()));
    }

    static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ');
        boolean needsQuotes = sanitized.contains(",") || sanitized.contains("\"")
                || sanitized.startsWith(" ") || sanitized.endsWith(" ");
        if (!needsQuotes) {
            return sanitized;
        }
        return "\"" + sanitized.replace("\"", "\"\"") + "\"";
    }

    static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
