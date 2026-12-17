package com.expensetracker.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom Java2D chart panels for visualizing category distribution (donut chart)
 * and daily expenditure trends (vertical bar chart).
 */
public final class ExpenseChartPanels {

    private ExpenseChartPanels() {
    }

    public static class CategoryDonutChartPanel extends JPanel {
        private Map<String, BigDecimal> categoryTotals = Collections.emptyMap();
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private String currencySymbol = "$";

        public CategoryDonutChartPanel() {
            setBackground(Theme.BG_CARD);
            setPreferredSize(new Dimension(380, 290));
        }

        public void setData(Map<String, BigDecimal> categoryTotals, BigDecimal totalAmount, String currencySymbol) {
            this.categoryTotals = categoryTotals == null ? Collections.emptyMap() : new LinkedHashMap<>(categoryTotals);
            this.totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
            this.currencySymbol = currencySymbol == null ? "$" : currencySymbol;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(Theme.TEXT_PRIMARY);
            g2.setFont(Theme.FONT_SECTION);
            g2.drawString("Category Breakdown", 16, 24);

            if (categoryTotals.isEmpty() || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.setFont(Theme.FONT_BODY);
                String empty = "No expenses in current filter.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(empty, (w - fm.stringWidth(empty)) / 2, h / 2);
                g2.dispose();
                return;
            }

            int diameter = Math.max(120, Math.min(w / 2 - 20, h - 64));
            int cx = 24 + diameter / 2;
            int cy = 42 + (h - 54) / 2;
            int x = cx - diameter / 2;
            int y = cy - diameter / 2;

            double startAngle = 90.0;
            for (Map.Entry<String, BigDecimal> entry : categoryTotals.entrySet()) {
                double fraction = entry.getValue().doubleValue() / totalAmount.doubleValue();
                double extent = -fraction * 360.0;
                g2.setColor(Theme.colorForCategory(entry.getKey()));
                g2.fill(new Arc2D.Double(x, y, diameter, diameter, startAngle, extent, Arc2D.PIE));
                startAngle += extent;
            }

            // Donut hole
            int hole = (int) (diameter * 0.56);
            g2.setColor(Theme.BG_CARD);
            g2.fillOval(cx - hole / 2, cy - hole / 2, hole, hole);

            // Center label
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.setFont(Theme.FONT_SMALL);
            String totalLabel = "Total";
            FontMetrics fmSmall = g2.getFontMetrics();
            g2.drawString(totalLabel, cx - fmSmall.stringWidth(totalLabel) / 2, cy - 4);

            String prefix = currencySymbol.length() > 1 ? currencySymbol + " " : currencySymbol;
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.setFont(Theme.FONT_BODY_BOLD);
            String amtText = prefix + totalAmount.setScale(2, RoundingMode.HALF_UP);
            FontMetrics fmBold = g2.getFontMetrics();
            g2.drawString(amtText, cx - fmBold.stringWidth(amtText) / 2, cy + 14);

            // Legend on the right
            int legendX = x + diameter + 20;
            int legendY = 48;
            int rowHeight = 19;
            int maxRows = Math.max(1, (h - 54) / rowHeight);
            int idx = 0;

            for (Map.Entry<String, BigDecimal> entry : categoryTotals.entrySet()) {
                if (idx >= maxRows) {
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setFont(Theme.FONT_SMALL);
                    g2.drawString("+ " + (categoryTotals.size() - idx) + " more categories", legendX, legendY + idx * rowHeight);
                    break;
                }
                int ry = legendY + idx * rowHeight;
                g2.setColor(Theme.colorForCategory(entry.getKey()));
                g2.fill(new RoundRectangle2D.Double(legendX, ry - 10, 10, 10, 4, 4));

                double pct = entry.getValue()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalAmount, 1, RoundingMode.HALF_UP)
                        .doubleValue();

                g2.setColor(Theme.TEXT_PRIMARY);
                g2.setFont(Theme.FONT_SMALL);
                String cat = entry.getKey();
                if (cat.length() > 16) {
                    cat = cat.substring(0, 15) + "...";
                }
                String line = String.format("%s (%.1f%%) - %s%s",
                        cat, pct, prefix, entry.getValue().setScale(2, RoundingMode.HALF_UP));
                g2.drawString(line, legendX + 16, ry - 1);
                idx++;
            }

            g2.dispose();
        }
    }

    public static class DailyTrendBarChartPanel extends JPanel {
        private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MMM dd");

        private Map<LocalDate, BigDecimal> dailyTotals = Collections.emptyMap();
        private String currencySymbol = "$";

        public DailyTrendBarChartPanel() {
            setBackground(Theme.BG_CARD);
            setPreferredSize(new Dimension(380, 290));
        }

        public void setData(Map<LocalDate, BigDecimal> dailyTotals, String currencySymbol) {
            this.dailyTotals = dailyTotals == null ? Collections.emptyMap() : new LinkedHashMap<>(dailyTotals);
            this.currencySymbol = currencySymbol == null ? "$" : currencySymbol;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(Theme.TEXT_PRIMARY);
            g2.setFont(Theme.FONT_SECTION);
            g2.drawString("Daily Spending Trend (Recent Dates)", 16, 24);

            if (dailyTotals.isEmpty()) {
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.setFont(Theme.FONT_BODY);
                String empty = "No daily spending records to plot.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(empty, (w - fm.stringWidth(empty)) / 2, h / 2);
                g2.dispose();
                return;
            }

            List<Map.Entry<LocalDate, BigDecimal>> entries = new ArrayList<>(dailyTotals.entrySet());
            int maxBars = 8;
            if (entries.size() > maxBars) {
                entries = entries.subList(entries.size() - maxBars, entries.size());
            }

            BigDecimal maxVal = BigDecimal.ZERO;
            for (Map.Entry<LocalDate, BigDecimal> entry : entries) {
                if (entry.getValue().compareTo(maxVal) > 0) {
                    maxVal = entry.getValue();
                }
            }
            if (maxVal.compareTo(BigDecimal.ZERO) <= 0) {
                maxVal = BigDecimal.ONE;
            }

            int leftPad = 48;
            int rightPad = 20;
            int topPad = 48;
            int bottomPad = 42;
            int chartW = Math.max(80, w - leftPad - rightPad);
            int chartH = Math.max(80, h - topPad - bottomPad);

            String prefix = currencySymbol.length() > 1 ? currencySymbol + " " : currencySymbol;

            // Grid lines
            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i <= 4; i++) {
                int gy = topPad + (chartH * i) / 4;
                g2.setColor(Theme.BORDER);
                g2.drawLine(leftPad, gy, leftPad + chartW, gy);

                BigDecimal tickVal = maxVal.multiply(BigDecimal.valueOf(4 - i))
                        .divide(BigDecimal.valueOf(4), 0, RoundingMode.HALF_UP);
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.setFont(Theme.FONT_SMALL);
                g2.drawString(prefix + tickVal, 6, gy + 4);
            }

            int slotW = chartW / entries.size();
            int barW = Math.max(16, Math.min(44, slotW - 14));

            for (int i = 0; i < entries.size(); i++) {
                Map.Entry<LocalDate, BigDecimal> entry = entries.get(i);
                double ratio = entry.getValue().doubleValue() / maxVal.doubleValue();
                int barH = Math.max(4, (int) Math.round(chartH * ratio));
                int bx = leftPad + i * slotW + (slotW - barW) / 2;
                int by = topPad + chartH - barH;

                g2.setColor(Theme.ACCENT_PRIMARY);
                g2.fill(new RoundRectangle2D.Double(bx, by, barW, barH, 6, 6));

                // Value above bar
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.setFont(Theme.FONT_SMALL);
                String valStr = prefix + entry.getValue().setScale(0, RoundingMode.HALF_UP);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(valStr, bx + (barW - fm.stringWidth(valStr)) / 2, by - 5);

                // Date below bar
                g2.setColor(Theme.TEXT_SECONDARY);
                String dateStr = entry.getKey().format(SHORT_DATE);
                g2.drawString(dateStr, bx + (barW - fm.stringWidth(dateStr)) / 2, topPad + chartH + 16);
            }

            g2.dispose();
        }
    }
}