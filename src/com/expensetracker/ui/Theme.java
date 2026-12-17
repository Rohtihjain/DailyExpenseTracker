package com.expensetracker.ui;

import java.awt.Color;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized color palette, typography, and category color mapping
 * for the Java Swing frontend.
 */
public final class Theme {

    private Theme() {
    }

    public static final Color BG_APP = new Color(243, 246, 251);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(18, 28, 45);
    public static final Color BG_SUBTLE = new Color(248, 250, 252);
    public static final Color BORDER = new Color(222, 228, 238);

    public static final Color TEXT_PRIMARY = new Color(22, 31, 46);
    public static final Color TEXT_SECONDARY = new Color(92, 106, 128);
    public static final Color TEXT_ON_DARK = new Color(245, 248, 255);

    public static final Color ACCENT_PRIMARY = new Color(37, 99, 235);
    public static final Color ACCENT_PRIMARY_DARK = new Color(29, 78, 216);
    public static final Color ACCENT_SUCCESS = new Color(16, 155, 102);
    public static final Color ACCENT_WARNING = new Color(217, 119, 6);
    public static final Color ACCENT_DANGER = new Color(220, 38, 38);
    public static final Color ACCENT_PURPLE = new Color(124, 58, 237);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_KPI_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    private static final Color[] FALLBACK_PALETTE = {
            new Color(37, 99, 235),
            new Color(16, 185, 129),
            new Color(245, 158, 11),
            new Color(139, 92, 246),
            new Color(236, 72, 153),
            new Color(6, 182, 212),
            new Color(239, 68, 68),
            new Color(99, 102, 241),
            new Color(20, 184, 166),
            new Color(100, 116, 139)
    };

    private static final Map<String, Color> CATEGORY_COLORS = new LinkedHashMap<>();

    static {
        CATEGORY_COLORS.put("Food & Dining", new Color(239, 68, 68));
        CATEGORY_COLORS.put("Groceries", new Color(16, 185, 129));
        CATEGORY_COLORS.put("Transportation", new Color(37, 99, 235));
        CATEGORY_COLORS.put("Utilities & Bills", new Color(245, 158, 11));
        CATEGORY_COLORS.put("Shopping", new Color(236, 72, 153));
        CATEGORY_COLORS.put("Healthcare", new Color(6, 182, 212));
        CATEGORY_COLORS.put("Entertainment", new Color(139, 92, 246));
        CATEGORY_COLORS.put("Education", new Color(99, 102, 241));
        CATEGORY_COLORS.put("Travel", new Color(20, 184, 166));
        CATEGORY_COLORS.put("Other", new Color(100, 116, 139));
    }

    public static Color colorForCategory(String category) {
        if (category == null) {
            return FALLBACK_PALETTE[9];
        }
        Color mapped = CATEGORY_COLORS.get(category);
        if (mapped != null) {
            return mapped;
        }
        int idx = Math.abs(category.hashCode()) % FALLBACK_PALETTE.length;
        return FALLBACK_PALETTE[idx];
    }
}
