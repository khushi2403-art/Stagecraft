package com.stagecraft.util;

import java.util.List;

/**
 * Provides ANSI color constants, aligned boxed menus, dynamic ASCII tables,
 * and styled status messages for the StageCraft console UI.
 */
public class ConsoleUI {
    private static final boolean COLORS_ENABLED = false;

    public static final String RESET = code("\u001B[0m");
    public static final String BOLD = code("\u001B[1m");
    public static final String DIM = code("\u001B[2m");

    public static final String RED = code("\u001B[31m");
    public static final String GREEN = code("\u001B[32m");
    public static final String YELLOW = code("\u001B[33m");
    public static final String BLUE = code("\u001B[34m");
    public static final String MAGENTA = code("\u001B[35m");
    public static final String CYAN = code("\u001B[36m");
    public static final String WHITE = code("\u001B[37m");
    public static final String GRAY = code("\u001B[90m");

    public static final String BRIGHT_RED = code("\u001B[91m");
    public static final String BRIGHT_GREEN = code("\u001B[92m");
    public static final String BRIGHT_YELLOW = code("\u001B[93m");
    public static final String BRIGHT_BLUE = code("\u001B[94m");
    public static final String BRIGHT_MAGENTA = code("\u001B[95m");
    public static final String BRIGHT_CYAN = code("\u001B[96m");
    public static final String BRIGHT_WHITE = code("\u001B[97m");

    public static final int MENU_WIDTH = 56;

    private ConsoleUI() {
    }

    private static String code(String ansi) {
        return COLORS_ENABLED ? ansi : "";
    }

    /**
     * Prints the top-level StageCraft startup banner.
     */
    public static void printAppBanner() {
        String border = repeat('=', MENU_WIDTH);
        System.out.println();
        System.out.println(BRIGHT_CYAN + "+" + border + "+" + RESET);
        System.out.println(BRIGHT_CYAN + "|" + RESET + BOLD + BRIGHT_WHITE + center("STAGECRAFT", MENU_WIDTH) + RESET
                + BRIGHT_CYAN + "|" + RESET);
        System.out.println(BRIGHT_CYAN + "|" + RESET + BRIGHT_YELLOW
                + center("Film & Production Management System", MENU_WIDTH) + RESET + BRIGHT_CYAN + "|" + RESET);
        System.out.println(BRIGHT_CYAN + "+" + border + "+" + RESET);
    }

    /**
     * Prints a centered boxed header for any menu or dashboard.
     */
    public static void printMenuHeader(String title, String subtitle) {
        String top = repeat('=', MENU_WIDTH);
        String sep = repeat('-', MENU_WIDTH);
        System.out.println();
        System.out.println(BRIGHT_CYAN + "+" + top + "+" + RESET);
        System.out.println(BRIGHT_CYAN + "|" + RESET + BOLD + BRIGHT_WHITE + center(title, MENU_WIDTH) + RESET
                + BRIGHT_CYAN + "|" + RESET);
        if (subtitle != null && !subtitle.isEmpty()) {
            System.out.println(BRIGHT_CYAN + "|" + RESET + CYAN + center(subtitle, MENU_WIDTH) + RESET + BRIGHT_CYAN
                    + "|" + RESET);
        }
        System.out.println(BRIGHT_CYAN + "+" + sep + "+" + RESET);
    }

    /**
     * Prints a single aligned numbered option inside a menu box.
     */
    public static void printMenuOption(int number, String label) {
        printMenuOption(number, label, BRIGHT_WHITE);
    }

    /**
     * Prints a single aligned numbered option with a custom label color.
     */
    public static void printMenuOption(int number, String label, String labelColor) {
        String numBadge = String.format("[%2d]", number);
        String paddedLabel = padRight(truncate(label, MENU_WIDTH - 8), MENU_WIDTH - 8);
        System.out.println(BRIGHT_CYAN + "| " + RESET
                + BOLD + BRIGHT_YELLOW + numBadge + RESET + " "
                + labelColor + paddedLabel + RESET
                + BRIGHT_CYAN + " |" + RESET);
    }

    /**
     * Prints a divider inside a menu box.
     */
    public static void printMenuDivider() {
        System.out.println(BRIGHT_CYAN + "+" + repeat('-', MENU_WIDTH) + "+" + RESET);
    }

    /**
     * Prints the closing border of a menu box.
     */
    public static void printMenuFooter() {
        System.out.println(BRIGHT_CYAN + "+" + repeat('=', MENU_WIDTH) + "+" + RESET);
    }

    /**
     * Prints a styled section subheader.
     */
    public static void printSectionTitle(String title) {
        System.out.println();
        System.out.println(BOLD + BRIGHT_BLUE + ">> " + title + RESET);
        System.out.println(GRAY + repeat('-', Math.max(title.length() + 3, 40)) + RESET);
    }

    /**
     * Prints an aligned key-value summary box.
     */
    public static void printSummaryBox(String title, String[][] rows) {
        int keyWidth = 18;
        int valWidth = 36;
        for (String[] row : rows) {
            if (row.length >= 2) {
                keyWidth = Math.max(keyWidth, visibleLength(row[0]));
                valWidth = Math.max(valWidth, visibleLength(row[1]));
            }
        }
        int totalWidth = keyWidth + valWidth + 5;
        totalWidth = Math.max(totalWidth, title.length() + 4);
        String border = repeat('=', totalWidth);
        String sep = repeat('-', totalWidth);

        System.out.println();
        System.out.println(BRIGHT_CYAN + "+" + border + "+" + RESET);
        System.out.println(BRIGHT_CYAN + "|" + RESET + BOLD + BRIGHT_WHITE + center(title, totalWidth) + RESET
                + BRIGHT_CYAN + "|" + RESET);
        System.out.println(BRIGHT_CYAN + "+" + sep + "+" + RESET);

        for (String[] row : rows) {
            String key = padRight(row[0], keyWidth);
            String val = row[1];
            String valColor = (row.length >= 3 && row[2] != null) ? row[2] : BRIGHT_WHITE;
            int trailingPad = Math.max(0, totalWidth - keyWidth - visibleLength(val) - 5);
            System.out.println(BRIGHT_CYAN + "| " + RESET
                    + CYAN + key + RESET + " : "
                    + valColor + val + RESET + repeat(' ', trailingPad)
                    + BRIGHT_CYAN + " |" + RESET);
        }
        System.out.println(BRIGHT_CYAN + "+" + border + "+" + RESET);
    }

    /**
     * Prints a dynamically aligned ASCII table with colored headers and borders.
     */
    public static void printTable(String[] headers, List<String[]> rows) {
        int cols = headers.length;
        int[] widths = new int[cols];
        for (int c = 0; c < cols; c++) {
            widths[c] = visibleLength(headers[c]);
        }
        for (String[] row : rows) {
            for (int c = 0; c < cols && c < row.length; c++) {
                String cell = safe(row[c]);
                widths[c] = Math.max(widths[c], visibleLength(cell));
            }
        }

        StringBuilder sep = new StringBuilder("+");
        for (int w : widths) {
            sep.append(repeat('-', w + 2)).append("+");
        }
        String separatorLine = CYAN + sep.toString() + RESET;

        System.out.println(separatorLine);
        StringBuilder headerLine = new StringBuilder(CYAN + "|" + RESET);
        for (int c = 0; c < cols; c++) {
            headerLine.append(" ")
                    .append(BOLD).append(BRIGHT_YELLOW)
                    .append(padRight(headers[c], widths[c]))
                    .append(RESET)
                    .append(" ").append(CYAN).append("|").append(RESET);
        }
        System.out.println(headerLine);
        System.out.println(separatorLine);

        for (int r = 0; r < rows.size(); r++) {
            String[] row = rows.get(r);
            String rowColor = (r % 2 == 0) ? BRIGHT_WHITE : WHITE;
            StringBuilder line = new StringBuilder(CYAN + "|" + RESET);
            for (int c = 0; c < cols; c++) {
                String cell = (c < row.length) ? safe(row[c]) : "";
                String coloredCell = colorizeCell(cell, rowColor);
                int pad = Math.max(0, widths[c] - visibleLength(cell));
                line.append(" ")
                        .append(coloredCell)
                        .append(repeat(' ', pad))
                        .append(" ").append(CYAN).append("|").append(RESET);
            }
            System.out.println(line);
        }
        System.out.println(separatorLine);
    }

    private static String colorizeCell(String cell, String defaultColor) {
        String upper = cell.trim().toUpperCase();
        if (upper.equals("COMPLETED") || upper.equals("AVAILABLE") || upper.equals("OPERATIONAL")
                || upper.equals("ACCEPTED") || upper.equals("OK") || upper.equals("NO") || upper.equals("LOW")) {
            return BRIGHT_GREEN + cell + RESET;
        }
        if (upper.equals("IN_PRODUCTION") || upper.equals("IN_PROGRESS") || upper.equals("SCHEDULED")
                || upper.equals("SHORTLISTED") || upper.equals("REGISTERED")) {
            return BRIGHT_CYAN + cell + RESET;
        }
        if (upper.equals("BOOKED") || upper.equals("YES") || upper.equals("CANCELLED")
                || upper.equals("DAMAGED") || upper.equals("REJECTED") || upper.equals("HIGH")
                || upper.equals("OVERDUE") || upper.equals("DELAYED") || upper.equals("WARNING (80%+)")) {
            return BRIGHT_RED + cell + RESET;
        }
        if (upper.equals("PLANNING") || upper.equals("PRE_PRODUCTION") || upper.equals("POST_PRODUCTION")
                || upper.equals("UNDER_MAINTENANCE") || upper.equals("PENDING") || upper.equals("MEDIUM")) {
            return BRIGHT_YELLOW + cell + RESET;
        }
        return defaultColor + cell + RESET;
    }

    public static void printSuccess(String message) {
        System.out.println(BOLD + BRIGHT_GREEN + ">> [SUCCESS] " + RESET + GREEN + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(BOLD + BRIGHT_RED + ">> [ERROR] " + RESET + RED + message + RESET);
    }

    public static void printWarning(String message) {
        System.out.println(BOLD + BRIGHT_YELLOW + ">> [WARNING] " + RESET + YELLOW + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println(BOLD + BRIGHT_CYAN + ">> " + RESET + CYAN + message + RESET);
    }

    public static String truncate(String text, int maxLen) {
        if (text == null)
            return "";
        if (text.length() <= maxLen)
            return text;
        if (maxLen <= 3)
            return text.substring(0, maxLen);
        return text.substring(0, maxLen - 3) + "...";
    }

    public static String formatMoney(double amount) {
        return String.format("Rs. %,.2f", amount);
    }

    private static String safe(String s) {
        return (s != null) ? s : "";
    }

    private static int visibleLength(String s) {
        return (s != null) ? s.length() : 0;
    }

    private static String padRight(String text, int width) {
        String s = safe(text);
        if (s.length() >= width)
            return s;
        return s + repeat(' ', width - s.length());
    }

    private static String center(String text, int width) {
        String s = truncate(safe(text), width);
        int totalPad = width - s.length();
        int left = totalPad / 2;
        int right = totalPad - left;
        return repeat(' ', left) + s + repeat(' ', right);
    }

    public static String repeat(char ch, int count) {
        if (count <= 0)
            return "";
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
}
