package com.expensetracker.ui;

import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseFilter;
import com.expensetracker.model.ExpenseSummary;
import com.expensetracker.service.ExpenseService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Main Java Swing application frame for Daily Expense Tracker.
 * Provides expense recording, category classification, filtering,
 * CSV export, monthly budget tracking, and visual analytics.
 */
public class MainFrame extends JFrame {

    private final ExpenseService service;

    // Header controls
    private JLabel headerTotalBadge;
   private JComboBox<ExpenseService.Currency> currencyCombo;

    // KPI Labels
    private JLabel kpiFilteredValue;
    private JLabel kpiFilteredSub;
    private JLabel kpiTodayValue;
    private JLabel kpiTodaySub;
    private JLabel kpiMonthValue;
    private JLabel kpiMonthSub;
    private JProgressBar budgetProgressBar;
    private JLabel kpiTopCatValue;
    private JLabel kpiTopCatSub;

    // Form controls
    private JLabel formHeaderLabel;
    private JTextField dateField;
    private JTextField titleField;
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JComboBox<String> paymentCombo;
    private JTextArea notesArea;
    private JButton saveButton;
    private JButton clearFormButton;
    private String editingExpenseId = null;

    // Filter controls
    private JTextField searchField;
    private JComboBox<String> filterCategoryCombo;
    private JComboBox<ExpenseFilter.DatePreset> filterPresetCombo;
    private JTextField customStartField;
    private JTextField customEndField;
    private JPanel customDatePanel;

    // Table & Analytics
    private JTabbedPane mainTabs;
    private ExpenseTableModel expenseTableModel;
    private JTable expenseTable;
    private JLabel tableFooterLabel;
    private JButton editSelectedButton;
    private JButton deleteSelectedButton;

    private ExpenseChartPanels.CategoryDonutChartPanel donutChartPanel;
    private ExpenseChartPanels.DailyTrendBarChartPanel dailyChartPanel;
    private CategorySummaryTableModel categorySummaryModel;

    private List<Expense> currentFiltered = Collections.emptyList();
    private boolean updatingCombos = false;

    public MainFrame(ExpenseService service) {
        super("Daily Expense Tracker");
        this.service = service;
        initializeFrame();
        refreshAllData();
    }

    private void initializeFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int targetW = Math.min(1220, Math.max(960, maxBounds.width - 36));
        int targetH = Math.min(760, Math.max(620, maxBounds.height - 36));
        setMinimumSize(new Dimension(920, 580));
        setPreferredSize(new Dimension(targetW, targetH));
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_APP);

        add(buildHeaderBar(), BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(14, 14));
        bodyPanel.setBackground(Theme.BG_APP);
        bodyPanel.setBorder(new EmptyBorder(12, 14, 14, 14));

        bodyPanel.add(buildKpiStrip(), BorderLayout.NORTH);
        bodyPanel.add(buildFormPanel(), BorderLayout.WEST);
        bodyPanel.add(buildWorkspacePanel(), BorderLayout.CENTER);

        add(bodyPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Daily Expense Tracker");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_ON_DARK);
        title.setBorder(new EmptyBorder(0, 0, 0, 8));

        String todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy"));
        JLabel subtitle = new JLabel("Track daily spending by category & monitor totals  |  " + todayStr);
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(186, 200, 224));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        actions.setOpaque(false);

        JLabel curLabel = new JLabel("Currency:");
        curLabel.setFont(Theme.FONT_SMALL);
        curLabel.setForeground(new Color(203, 213, 225));
        actions.add(curLabel);

        currencyCombo = new JComboBox<>(ExpenseService.Currency.values());
        currencyCombo.setFont(Theme.FONT_BODY_BOLD);
        currencyCombo.setSelectedItem(service.getCurrentCurrency());
        currencyCombo.setToolTipText("Convert amounts between currencies (1 USD = 85.00 Rs. | 0.92 EUR | 0.79 GBP)");
        currencyCombo.addActionListener(e -> onCurrencyChanged());
        actions.add(currencyCombo);

        JButton budgetBtn = createHeaderButton("Set Budget");
        budgetBtn.addActionListener(e -> onSetMonthlyBudget());
        actions.add(budgetBtn);

        JButton exportBtn = createHeaderButton("Export CSV");
        exportBtn.addActionListener(e -> onExportCsv());
        actions.add(exportBtn);

        JButton sampleBtn = createHeaderButton("Reset Sample");
        sampleBtn.addActionListener(e -> onResetSampleData());
        actions.add(sampleBtn);

        headerTotalBadge = new JLabel("Total: $0.00");
        headerTotalBadge.setFont(Theme.FONT_BODY_BOLD);
        headerTotalBadge.setForeground(Color.WHITE);
        headerTotalBadge.setOpaque(true);
        headerTotalBadge.setBackground(Theme.ACCENT_PRIMARY);
        headerTotalBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        actions.add(headerTotalBadge);

        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildKpiStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 12, 0));
        strip.setOpaque(false);

        kpiFilteredValue = new JLabel("$0.00");
        kpiFilteredSub = new JLabel("0 transactions");
        strip.add(createKpiCard("TOTAL EXPENDITURE", kpiFilteredValue, kpiFilteredSub, Theme.ACCENT_PRIMARY, null));

        kpiTodayValue = new JLabel("$0.00");
        kpiTodaySub = new JLabel("Spent today");
        strip.add(createKpiCard("TODAY'S SPENDING", kpiTodayValue, kpiTodaySub, Theme.ACCENT_SUCCESS, null));

        kpiMonthValue = new JLabel("$0.00");
        kpiMonthSub = new JLabel("Monthly budget");
        budgetProgressBar = new JProgressBar(0, 100);
        budgetProgressBar.setStringPainted(true);
        budgetProgressBar.setFont(Theme.FONT_SMALL);
        budgetProgressBar.setPreferredSize(new Dimension(100, 16));
        strip.add(createKpiCard("THIS MONTH", kpiMonthValue, kpiMonthSub, Theme.ACCENT_WARNING, budgetProgressBar));

        kpiTopCatValue = new JLabel("None");
        kpiTopCatSub = new JLabel("$0.00");
        strip.add(createKpiCard("TOP CATEGORY", kpiTopCatValue, kpiTopCatSub, Theme.ACCENT_PURPLE, null));

        return strip;
    }

    private JPanel createKpiCard(
            String labelText,
            JLabel valueLabel,
            JLabel subLabel,
            Color accentColor,
            JProgressBar optionalBar) {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new CompoundBorder(
                new CompoundBorder(
                        new LineBorder(Theme.BORDER, 1, true),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor)),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel title = new JLabel(labelText);
        title.setFont(Theme.FONT_KPI_LABEL);
        title.setForeground(Theme.TEXT_SECONDARY);

        valueLabel.setFont(Theme.FONT_KPI_VALUE);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        subLabel.setFont(Theme.FONT_SMALL);
        subLabel.setForeground(Theme.TEXT_SECONDARY);
        subLabel.setBorder(new EmptyBorder(0, 0, 2, 6));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(valueLabel);
        center.add(Box.createVerticalStrut(2));
        center.add(subLabel);
        if (optionalBar != null) {
            center.add(Box.createVerticalStrut(6));
            center.add(optionalBar);
        }

        card.add(title, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormPanel() {
        JPanel card = createCardPanel();
        card.setPreferredSize(new Dimension(330, 0));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        formHeaderLabel = new JLabel("Record New Expense");
        formHeaderLabel.setFont(Theme.FONT_SECTION);
        formHeaderLabel.setForeground(Theme.TEXT_PRIMARY);
        card.add(formHeaderLabel, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);

        int row = 0;

        // Date label + quick controls
        gbc.gridy = row++;
        fields.add(createFieldLabel("Date (YYYY-MM-DD)"), gbc);

        JPanel dateRow = new JPanel(new BorderLayout(4, 0));
        dateRow.setOpaque(false);
        dateField = createStyledTextField(LocalDate.now().toString());
        dateRow.add(dateField, BorderLayout.CENTER);

        JPanel dateBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        dateBtns.setOpaque(false);
        JButton prevDayBtn = createSmallButton("-1d");
        prevDayBtn.addActionListener(e -> shiftFormDate(-1));
        JButton todayBtn = createSmallButton("Today");
        todayBtn.addActionListener(e -> dateField.setText(LocalDate.now().toString()));
        JButton nextDayBtn = createSmallButton("+1d");
        nextDayBtn.addActionListener(e -> shiftFormDate(1));
        dateBtns.add(prevDayBtn);
        dateBtns.add(todayBtn);
        dateBtns.add(nextDayBtn);
        dateRow.add(dateBtns, BorderLayout.EAST);

        gbc.gridy = row++;
        fields.add(dateRow, gbc);

        // Title
        gbc.gridy = row++;
        fields.add(createFieldLabel("Expense Title / Description"), gbc);
        titleField = createStyledTextField("");
        gbc.gridy = row++;
        fields.add(titleField, gbc);

        // Category + Add custom button
        gbc.gridy = row++;
        fields.add(createFieldLabel("Category"), gbc);
        JPanel catRow = new JPanel(new BorderLayout(6, 0));
        catRow.setOpaque(false);
        categoryCombo = new JComboBox<>();
        categoryCombo.setFont(Theme.FONT_BODY);
        JButton addCatBtn = createSmallButton("+ New");
        addCatBtn.setToolTipText("Add a custom expense category");
        addCatBtn.addActionListener(e -> onAddCustomCategory());
        catRow.add(categoryCombo, BorderLayout.CENTER);
        catRow.add(addCatBtn, BorderLayout.EAST);

        gbc.gridy = row++;
        fields.add(catRow, gbc);

        // Amount
        gbc.gridy = row++;
        fields.add(createFieldLabel("Amount"), gbc);
        amountField = createStyledTextField("");
        gbc.gridy = row++;
        fields.add(amountField, gbc);

        // Payment Method
        gbc.gridy = row++;
        fields.add(createFieldLabel("Payment Method"), gbc);
        paymentCombo = new JComboBox<>(ExpenseService.PAYMENT_METHODS.toArray(new String[0]));
        paymentCombo.setFont(Theme.FONT_BODY);
        gbc.gridy = row++;
        fields.add(paymentCombo, gbc);

        // Notes
        gbc.gridy = row++;
        fields.add(createFieldLabel("Notes (Optional)"), gbc);
        notesArea = new JTextArea(3, 20);
        notesArea.setFont(Theme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        fields.add(notesScroll, gbc);

        JScrollPane fieldsScroll = new JScrollPane(fields);
        fieldsScroll.setBorder(null);
        fieldsScroll.setOpaque(false);
        fieldsScroll.getViewport().setOpaque(false);
        fieldsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(fieldsScroll, BorderLayout.CENTER);

        // Form action buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setOpaque(false);
        saveButton = createPrimaryButton("Add Expense");
        saveButton.addActionListener(e -> onSaveExpense());

        clearFormButton = createSecondaryButton("Clear");
        clearFormButton.addActionListener(e -> resetForm());

        btnPanel.add(saveButton);
        btnPanel.add(clearFormButton);
        card.add(btnPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildWorkspacePanel() {
        JPanel workspace = new JPanel(new BorderLayout(0, 10));
        workspace.setOpaque(false);

        workspace.add(buildFilterBar(), BorderLayout.NORTH);

        mainTabs = new JTabbedPane();
        mainTabs.setFont(Theme.FONT_BODY_BOLD);
        mainTabs.addTab("Expenses Ledger", buildTableTab());
        mainTabs.addTab("Category Analytics & Charts", buildAnalyticsTab());

        workspace.add(mainTabs, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel buildFilterBar() {
        JPanel bar = createCardPanel();
        bar.setLayout(new BorderLayout(10, 6));
        bar.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leftControls.setOpaque(false);

        leftControls.add(createFieldLabel("Search:"));
        searchField = createStyledTextField("");
        searchField.setPreferredSize(new Dimension(135, 28));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshFilteredView();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshFilteredView();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshFilteredView();
            }
        });
        leftControls.add(searchField);

        leftControls.add(createFieldLabel("Category:"));
        filterCategoryCombo = new JComboBox<>();
        filterCategoryCombo.setFont(Theme.FONT_BODY);
        filterCategoryCombo.addActionListener(e -> {
            if (!updatingCombos) {
                refreshFilteredView();
            }
        });
        leftControls.add(filterCategoryCombo);

        leftControls.add(createFieldLabel("Period:"));
        filterPresetCombo = new JComboBox<>(ExpenseFilter.DatePreset.values());
        filterPresetCombo.setFont(Theme.FONT_BODY);
        filterPresetCombo.addActionListener(e -> onPresetChanged());
        leftControls.add(filterPresetCombo);

        customDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        customDatePanel.setOpaque(false);
        customStartField = createStyledTextField(LocalDate.now().withDayOfMonth(1).toString());
        customStartField.setPreferredSize(new Dimension(92, 28));
        customEndField = createStyledTextField(LocalDate.now().toString());
        customEndField.setPreferredSize(new Dimension(92, 28));
        JButton applyRangeBtn = createSmallButton("Apply");
        applyRangeBtn.addActionListener(e -> refreshFilteredView());
        customDatePanel.add(new JLabel("From:"));
        customDatePanel.add(customStartField);
        customDatePanel.add(new JLabel("To:"));
        customDatePanel.add(customEndField);
        customDatePanel.add(applyRangeBtn);
        customDatePanel.setVisible(false);
        leftControls.add(customDatePanel);

        JButton resetFilterBtn = createSecondaryButton("Reset");
        resetFilterBtn.addActionListener(e -> resetFilters());

        bar.add(leftControls, BorderLayout.CENTER);
        bar.add(resetFilterBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildTableTab() {
        JPanel panel = createCardPanel();
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        expenseTableModel = new ExpenseTableModel();
        expenseTable = new JTable(expenseTableModel);
        expenseTable.setRowHeight(30);
        expenseTable.setFont(Theme.FONT_BODY);
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseTable.setShowVerticalLines(false);
        expenseTable.setGridColor(new Color(235, 240, 247));
        expenseTable.setFillsViewportHeight(true);

        JTableHeader tableHeader = expenseTable.getTableHeader();
        tableHeader.setFont(Theme.FONT_BODY_BOLD);
        tableHeader.setBackground(Theme.BG_SUBTLE);
        tableHeader.setForeground(Theme.TEXT_PRIMARY);
        tableHeader.setReorderingAllowed(false);

        configureExpenseTableColumns();

        expenseTable.getSelectionModel().addListSelectionListener(e -> updateSelectionButtons());
        expenseTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && expenseTable.getSelectedRow() >= 0) {
                    onEditSelected();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        tableFooterLabel = new JLabel("Showing 0 expenses | Total: $0.00");
        tableFooterLabel.setFont(Theme.FONT_BODY_BOLD);
        tableFooterLabel.setForeground(Theme.TEXT_PRIMARY);
        tableFooterLabel.setBorder(new EmptyBorder(2, 2, 2, 16));

        JPanel rowActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rowActions.setOpaque(false);

        editSelectedButton = createSecondaryButton("Edit Selected");
        editSelectedButton.setEnabled(false);
        editSelectedButton.addActionListener(e -> onEditSelected());

        deleteSelectedButton = createDangerButton("Delete Selected");
        deleteSelectedButton.setEnabled(false);
        deleteSelectedButton.addActionListener(e -> onDeleteSelected());

        rowActions.add(editSelectedButton);
        rowActions.add(deleteSelectedButton);

        footer.add(tableFooterLabel, BorderLayout.WEST);
        footer.add(rowActions, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildAnalyticsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.BG_APP);
        panel.setBorder(new EmptyBorder(10, 4, 4, 4));

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        chartsRow.setOpaque(false);

        donutChartPanel = new ExpenseChartPanels.CategoryDonutChartPanel();
        donutChartPanel.setBorder(new LineBorder(Theme.BORDER, 1, true));

        dailyChartPanel = new ExpenseChartPanels.DailyTrendBarChartPanel();
        dailyChartPanel.setBorder(new LineBorder(Theme.BORDER, 1, true));

        chartsRow.add(donutChartPanel);
        chartsRow.add(dailyChartPanel);
        panel.add(chartsRow, BorderLayout.CENTER);

        categorySummaryModel = new CategorySummaryTableModel();
        JTable catTable = new JTable(categorySummaryModel);
        catTable.setRowHeight(26);
        catTable.setFont(Theme.FONT_BODY);
        catTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        catTable.getTableHeader().setBackground(Theme.BG_SUBTLE);
        catTable.setShowVerticalLines(false);
        catTable.setGridColor(new Color(235, 240, 247));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        catTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        catTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        catTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        JScrollPane catScroll = new JScrollPane(catTable);
        catScroll.setPreferredSize(new Dimension(0, 185));
        catScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        panel.add(catScroll, BorderLayout.SOUTH);

        return panel;
    }

    private void configureExpenseTableColumns() {
        expenseTable.getColumnModel().getColumn(0).setPreferredWidth(78);
        expenseTable.getColumnModel().getColumn(0).setMaxWidth(92);
        expenseTable.getColumnModel().getColumn(1).setPreferredWidth(92);
        expenseTable.getColumnModel().getColumn(1).setMaxWidth(105);
        expenseTable.getColumnModel().getColumn(2).setPreferredWidth(210);
        expenseTable.getColumnModel().getColumn(3).setPreferredWidth(135);
        expenseTable.getColumnModel().getColumn(4).setPreferredWidth(95);
        expenseTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        expenseTable.getColumnModel().getColumn(6).setPreferredWidth(180);

        DefaultTableCellRenderer standardRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_SUBTLE);
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };

        DefaultTableCellRenderer amountRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(Theme.FONT_BODY_BOLD);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_SUBTLE);
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 10));
                return c;
            }
        };

        DefaultTableCellRenderer categoryRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String cat = value == null ? "" : value.toString();
                Color catColor = Theme.colorForCategory(cat);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_SUBTLE);
                    lbl.setForeground(catColor.darker());
                }
                lbl.setFont(Theme.FONT_BODY_BOLD);
                lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        };

        for (int col : new int[]{0, 1, 2, 4, 6}) {
            expenseTable.getColumnModel().getColumn(col).setCellRenderer(standardRenderer);
        }
        expenseTable.getColumnModel().getColumn(3).setCellRenderer(categoryRenderer);
        expenseTable.getColumnModel().getColumn(5).setCellRenderer(amountRenderer);
    }

    public void selectTab(int index) {
        if (index >= 0 && index < mainTabs.getTabCount()) {
            mainTabs.setSelectedIndex(index);
        }
    }

    public void populateFormForDemoEdit(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < currentFiltered.size()) {
            expenseTable.setRowSelectionInterval(rowIndex, rowIndex);
            onEditSelected();
        }
    }

    private void refreshAllData() {
        reloadCategoryCombos();
        refreshFilteredView();
    }

    private void reloadCategoryCombos() {
        updatingCombos = true;
        try {
            Object selectedFormCat = categoryCombo.getSelectedItem();
            Object selectedFilterCat = filterCategoryCombo.getSelectedItem();

            DefaultComboBoxModel<String> formModel = new DefaultComboBoxModel<>();
            DefaultComboBoxModel<String> filterModel = new DefaultComboBoxModel<>();
            filterModel.addElement("All Categories");

            for (String cat : service.getAllCategories()) {
                formModel.addElement(cat);
                filterModel.addElement(cat);
            }

            categoryCombo.setModel(formModel);
            filterCategoryCombo.setModel(filterModel);

            if (selectedFormCat != null) {
                categoryCombo.setSelectedItem(selectedFormCat);
            }
            if (selectedFilterCat != null) {
                filterCategoryCombo.setSelectedItem(selectedFilterCat);
            } else {
                filterCategoryCombo.setSelectedIndex(0);
            }
        } finally {
            updatingCombos = false;
        }
    }

    private void refreshFilteredView() {
        ExpenseFilter filter = new ExpenseFilter();
        filter.setSearchQuery(searchField.getText());
        Object selectedCat = filterCategoryCombo.getSelectedItem();
        filter.setCategory(selectedCat == null ? "All Categories" : selectedCat.toString());

        ExpenseFilter.DatePreset preset = (ExpenseFilter.DatePreset) filterPresetCombo.getSelectedItem();
        filter.setDatePreset(preset);
        if (preset == ExpenseFilter.DatePreset.CUSTOM) {
            try {
                LocalDate start = LocalDate.parse(customStartField.getText().trim());
                LocalDate end = LocalDate.parse(customEndField.getText().trim());
                filter.setStartDate(start);
                filter.setEndDate(end);
            } catch (DateTimeParseException ex) {
                // Keep unfiltered custom range until valid dates are provided
            }
        }

        currentFiltered = service.filterExpenses(filter);
        ExpenseSummary summary = service.calculateSummary(currentFiltered);
        String sym = service.getCurrencySymbol();

        expenseTableModel.setData(currentFiltered, sym);
        updateSelectionButtons();

        // Update KPI cards & Header
        String formattedTotal = formatMoney(summary.getTotalAmount(), sym);
        headerTotalBadge.setText("Total: " + formattedTotal);
        kpiFilteredValue.setText(formattedTotal);
        kpiFilteredSub.setText(summary.getTransactionCount() + " transactions (Avg: "
                + formatMoney(summary.getAverageExpense(), sym) + ")");

        kpiTodayValue.setText(formatMoney(summary.getTodayAmount(), sym));
        kpiTodaySub.setText("Recorded for " + LocalDate.now());

        BigDecimal monthAmt = summary.getThisMonthAmount();
        BigDecimal budget = service.getMonthlyBudget();
        kpiMonthValue.setText(formatMoney(monthAmt, sym));
        kpiMonthSub.setText("Budget limit: " + formatMoney(budget, sym));

        int pct = budget.compareTo(BigDecimal.ZERO) > 0
                ? monthAmt.multiply(BigDecimal.valueOf(100)).divide(budget, 0, RoundingMode.HALF_UP).intValue()
                : 0;
        budgetProgressBar.setValue(Math.min(100, Math.max(0, pct)));
        budgetProgressBar.setString(pct + "% of monthly budget");
        budgetProgressBar.setForeground(pct > 100 ? Theme.ACCENT_DANGER
                : (pct >= 80 ? Theme.ACCENT_WARNING : Theme.ACCENT_SUCCESS));

        kpiTopCatValue.setText(summary.getTopCategory());
        kpiTopCatSub.setText(formatMoney(summary.getTopCategoryAmount(), sym) + " in current view");

        tableFooterLabel.setText(String.format("Showing %d expense%s  |  Total Expenditure: %s",
                summary.getTransactionCount(),
                summary.getTransactionCount() == 1 ? "" : "s",
                formattedTotal));

        // Update charts and summary table
        donutChartPanel.setData(summary.getCategoryTotals(), summary.getTotalAmount(), sym);
        dailyChartPanel.setData(summary.getDailyTotals(), sym);
        categorySummaryModel.setData(summary, sym);
    }

    private void onSaveExpense() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String title = titleField.getText().trim();
            Object catObj = categoryCombo.getSelectedItem();
            String category = catObj == null ? "" : catObj.toString();
            String amountRaw = amountField.getText().trim();
            if (amountRaw.isEmpty()) {
                throw new IllegalArgumentException("Please enter an expense amount.");
            }
            BigDecimal amount = new BigDecimal(amountRaw);
            String payment = paymentCombo.getSelectedItem() == null
                    ? "Cash"
                    : paymentCombo.getSelectedItem().toString();
            String notes = notesArea.getText().trim();

            if (editingExpenseId == null) {
                service.addExpense(date, title, category, amount, payment, notes);
            } else {
                service.updateExpense(editingExpenseId, date, title, category, amount, payment, notes);
            }

            resetForm();
            refreshAllData();
        } catch (DateTimeParseException ex) {
            showError("Invalid date format. Please use YYYY-MM-DD (e.g. " + LocalDate.now() + ").");
        } catch (NumberFormatException ex) {
            showError("Invalid amount. Please enter a valid positive number (e.g. 24.50).");
        } catch (IllegalArgumentException | IOException ex) {
            showError(ex.getMessage());
        }
    }

    private void onEditSelected() {
        int row = expenseTable.getSelectedRow();
        if (row < 0 || row >= currentFiltered.size()) {
            return;
        }
        Expense selected = currentFiltered.get(row);
        editingExpenseId = selected.getId();
        formHeaderLabel.setText("Edit Expense (" + selected.getId() + ")");
        dateField.setText(selected.getDate().toString());
        titleField.setText(selected.getTitle());
        categoryCombo.setSelectedItem(selected.getCategory());
        amountField.setText(selected.getAmount().toPlainString());
        paymentCombo.setSelectedItem(selected.getPaymentMethod());
        notesArea.setText(selected.getNotes());
        saveButton.setText("Update Expense");
        clearFormButton.setText("Cancel Edit");
    }

    private void onDeleteSelected() {
        int row = expenseTable.getSelectedRow();
        if (row < 0 || row >= currentFiltered.size()) {
            return;
        }
        Expense selected = currentFiltered.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete expense \"" + selected.getTitle() + "\" ("
                        + formatMoney(selected.getAmount(), service.getCurrencySymbol()) + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteExpense(selected.getId());
                if (selected.getId().equals(editingExpenseId)) {
                    resetForm();
                }
                refreshAllData();
            } catch (IOException ex) {
                showError("Failed to delete expense: " + ex.getMessage());
            }
        }
    }

    private void onAddCustomCategory() {
        String name = JOptionPane.showInputDialog(
                this,
                "Enter new category name:",
                "Add Custom Category",
                JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.isBlank()) {
            try {
                service.addCustomCategory(name);
                reloadCategoryCombos();
                categoryCombo.setSelectedItem(name.trim());
            } catch (IllegalArgumentException | IOException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void onSetMonthlyBudget() {
        String input = JOptionPane.showInputDialog(
                this,
                "Enter monthly spending budget (" + service.getCurrencySymbol() + "):",
                service.getMonthlyBudget().toPlainString());
        if (input != null && !input.isBlank()) {
            try {
                BigDecimal newBudget = new BigDecimal(input.trim());
                service.setMonthlyBudget(newBudget);
                refreshFilteredView();
            } catch (NumberFormatException ex) {
                showError("Please enter a valid positive numeric budget.");
            } catch (IllegalArgumentException | IOException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void onCurrencyChanged() {
        if (updatingCombos) {
            return;
        }
        ExpenseService.Currency selected = (ExpenseService.Currency) currencyCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            service.changeCurrency(selected);
            if (editingExpenseId != null) {
                Expense edited = service.findById(editingExpenseId);
                if (edited != null) {
                    amountField.setText(edited.getAmount().toPlainString());
                }
            }
            refreshFilteredView();
        } catch (IOException ex) {
            showError("Failed to convert currency: " + ex.getMessage());
        }
    }

    public void selectCurrencyForDemo(ExpenseService.Currency currency) {
        currencyCombo.setSelectedItem(currency);
    }

    private void onExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Filtered Expenses to CSV");
        chooser.setSelectedFile(new File("expenses_export_" + LocalDate.now() + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path target = chooser.getSelectedFile().toPath();
            if (!target.getFileName().toString().toLowerCase().endsWith(".csv")) {
                target = target.resolveSibling(target.getFileName() + ".csv");
            }
            try {
                service.exportExpenses(currentFiltered, target);
                JOptionPane.showMessageDialog(
                        this,
                        "Exported " + currentFiltered.size() + " expense(s) to:\n" + target,
                        "Export Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                showError("Export failed: " + ex.getMessage());
            }
        }
    }

    private void onResetSampleData() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Replace current records with the built-in sample daily expenses?",
                "Reset Sample Data",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.loadSampleData();
                resetForm();
                refreshAllData();
            } catch (IOException ex) {
                showError("Failed to load sample data: " + ex.getMessage());
            }
        }
    }

    private void onPresetChanged() {
        ExpenseFilter.DatePreset preset = (ExpenseFilter.DatePreset) filterPresetCombo.getSelectedItem();
        customDatePanel.setVisible(preset == ExpenseFilter.DatePreset.CUSTOM);
        customDatePanel.revalidate();
        refreshFilteredView();
    }

    private void resetFilters() {
        searchField.setText("");
        filterCategoryCombo.setSelectedIndex(0);
        filterPresetCombo.setSelectedItem(ExpenseFilter.DatePreset.ALL);
        customDatePanel.setVisible(false);
        refreshFilteredView();
    }

    private void resetForm() {
        editingExpenseId = null;
        formHeaderLabel.setText("Record New Expense");
        dateField.setText(LocalDate.now().toString());
        titleField.setText("");
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
        amountField.setText("");
        paymentCombo.setSelectedIndex(0);
        notesArea.setText("");
        saveButton.setText("Add Expense");
        clearFormButton.setText("Clear");
    }

    private void shiftFormDate(int days) {
        try {
            LocalDate current = LocalDate.parse(dateField.getText().trim());
            dateField.setText(current.plusDays(days).toString());
        } catch (DateTimeParseException ex) {
            dateField.setText(LocalDate.now().toString());
        }
    }

    private void updateSelectionButtons() {
        boolean hasSelection = expenseTable.getSelectedRow() >= 0;
        editSelectedButton.setEnabled(hasSelection);
        deleteSelectedButton.setEnabled(hasSelection);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation / Error", JOptionPane.ERROR_MESSAGE);
    }

    private static String formatMoney(BigDecimal amount, String symbol) {
        String prefix = symbol.length() > 1 ? symbol + " " : symbol;
        return prefix + amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Theme.BG_CARD);
        return p;
    }

    private static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        return lbl;
    }

    private static JTextField createStyledTextField(String initialText) {
        JTextField tf = new JTextField(initialText);
        tf.setFont(Theme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private static JButton createPrimaryButton(String text) {
        JButton btn = new StyledButton(
                text,
                Theme.ACCENT_PRIMARY,
                Theme.ACCENT_PRIMARY_DARK,
                new Color(30, 64, 175),
                Color.WHITE,
                null);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setBorder(new EmptyBorder(9, 14, 9, 14));
        return btn;
    }

    private static JButton createSecondaryButton(String text) {
        JButton btn = new StyledButton(
                text,
                Theme.BG_SUBTLE,
                new Color(235, 241, 249),
                new Color(224, 232, 244),
                Theme.TEXT_PRIMARY,
                Theme.BORDER);
        btn.setFont(Theme.FONT_BODY);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private static JButton createDangerButton(String text) {
        JButton btn = new StyledButton(
                text,
                new Color(254, 242, 242),
                new Color(254, 226, 226),
                new Color(252, 205, 205),
                Theme.ACCENT_DANGER,
                new Color(252, 165, 165));
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private static JButton createHeaderButton(String text) {
        JButton btn = new StyledButton(
                text,
                new Color(35, 50, 77),
                new Color(49, 68, 102),
                new Color(28, 41, 64),
                Theme.TEXT_ON_DARK,
                new Color(74, 96, 136));
        btn.setFont(Theme.FONT_SMALL);
        btn.setBorder(new EmptyBorder(6, 11, 6, 11));
        return btn;
    }

    private static JButton createSmallButton(String text) {
        JButton btn = new StyledButton(
                text,
                Theme.BG_SUBTLE,
                new Color(235, 241, 249),
                new Color(224, 232, 244),
                Theme.TEXT_PRIMARY,
                Theme.BORDER);
        btn.setFont(Theme.FONT_SMALL);
        btn.setBorder(new EmptyBorder(5, 9, 5, 9));
        return btn;
    }

    private static class StyledButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private final Color pressedBg;
        private final Color borderColor;
        private final Color disabledBg = new Color(241, 245, 249);
        private final Color disabledFg = new Color(148, 163, 184);

        StyledButton(String text, Color normalBg, Color hoverBg, Color pressedBg, Color fg, Color borderColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.pressedBg = pressedBg;
            this.borderColor = borderColor;
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color fill;
            Color textColor;
            if (!isEnabled()) {
                fill = disabledBg;
                textColor = disabledFg;
            } else if (getModel().isPressed()) {
                fill = pressedBg;
                textColor = getForeground();
            } else if (getModel().isRollover()) {
                fill = hoverBg;
                textColor = getForeground();
            } else {
                fill = normalBg;
                textColor = getForeground();
            }

            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 8, 8));

            if (borderColor != null) {
                g2.setColor(isEnabled() ? borderColor : Theme.BORDER);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 8, 8));
            }

            g2.setFont(getFont());
            g2.setColor(textColor);
            FontMetrics fm = g2.getFontMetrics();
            String text = getText() == null ? "" : getText();
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }

    private static class ExpenseTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {
                "ID", "Date", "Title", "Category", "Payment", "Amount", "Notes"
        };

        private List<Expense> rows = Collections.emptyList();
        private String currencySymbol = "$";

        public void setData(List<Expense> expenses, String currencySymbol) {
            this.rows = new ArrayList<>(expenses);
            this.currencySymbol = currencySymbol;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Expense e = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> e.getId();
                case 1 -> e.getDate().toString();
                case 2 -> e.getTitle();
                case 3 -> e.getCategory();
                case 4 -> e.getPaymentMethod();
                case 5 -> formatMoney(e.getAmount(), currencySymbol);
                case 6 -> e.getNotes();
                default -> "";
            };
        }
    }

    private static class CategorySummaryTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {
                "Category", "Transactions", "Total Expenditure", "Share (%)"
        };

        private final List<Object[]> rows = new ArrayList<>();

        public void setData(ExpenseSummary summary, String currencySymbol) {
            rows.clear();
            BigDecimal grandTotal = summary.getTotalAmount();
            for (Map.Entry<String, BigDecimal> entry : summary.getCategoryTotals().entrySet()) {
                String cat = entry.getKey();
                BigDecimal amt = entry.getValue();
                int count = summary.getCategoryCounts().getOrDefault(cat, 0);
                double pct = grandTotal.compareTo(BigDecimal.ZERO) > 0
                        ? amt.multiply(BigDecimal.valueOf(100))
                        .divide(grandTotal, 1, RoundingMode.HALF_UP)
                        .doubleValue()
                        : 0.0;
                rows.add(new Object[]{
                        cat,
                        count,
                        formatMoney(amt, currencySymbol),
                        String.format("%.1f%%", pct)
                });
            }
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return rows.get(rowIndex)[columnIndex];
        }
    }
}
