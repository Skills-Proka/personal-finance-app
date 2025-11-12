package com.finance.ui.formatter;

public class TableFormatter {

    /**
     * Форматирует денежное значение
     */
    public String formatCurrency(double amount) {
        return String.format("%.2f", amount);
    }

    /**
     * Форматирует заголовок
     */
    public String formatHeader(String text) {
        int padding = (60 - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        sb.append("╔");
        for (int i = 0; i < 60; i++) sb.append("=");
        sb.append("╗\n");
        sb.append("║");
        for (int i = 0; i < padding; i++) sb.append(" ");
        sb.append(text);
        for (int i = 0; i < 60 - padding - text.length(); i++) sb.append(" ");
        sb.append("║\n");
        sb.append("╚");
        for (int i = 0; i < 60; i++) sb.append("=");
        sb.append("╝");
        return sb.toString();
    }

    /**
     * Форматирует таблицу
     */
    public String formatTable(String[] headers, String[][] rows) {
        int[] columnWidths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            columnWidths[i] = headers[i].length();
            for (String[] row : rows) {
                if (row[i].length() > columnWidths[i]) {
                    columnWidths[i] = row[i].length();
                }
            }
        }

        StringBuilder sb = new StringBuilder();

        sb.append("┌");
        for (int i = 0; i < headers.length; i++) {
            for (int j = 0; j < columnWidths[i] + 2; j++) sb.append("─");
            if (i < headers.length - 1) sb.append("┬");
        }
        sb.append("┐\n");

        sb.append("│");
        for (int i = 0; i < headers.length; i++) {
            sb.append(" ").append(padRight(headers[i], columnWidths[i])).append(" ");
            if (i < headers.length - 1) sb.append("│");
        }
        sb.append("┤\n");

        for (String[] row : rows) {
            sb.append("│");
            for (int i = 0; i < headers.length; i++) {
                sb.append(" ").append(padRight(row[i], columnWidths[i])).append(" ");
                if (i < headers.length - 1) sb.append("│");
            }
            sb.append("│\n");
        }

        sb.append("└");
        for (int i = 0; i < headers.length; i++) {
            for (int j = 0; j < columnWidths[i] + 2; j++) sb.append("─");
            if (i < headers.length - 1) sb.append("┴");
        }
        sb.append("┘");

        return sb.toString();
    }

    private String padRight(String text, int lenght) {
        return String.format("%-" + lenght + "s", text);
    }
}