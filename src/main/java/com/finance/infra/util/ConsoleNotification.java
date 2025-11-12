package com.finance.infra.util;

import com.finance.core.port.NotificationPort;

public class ConsoleNotification implements NotificationPort {
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";

    @Override
    public void info(String message) {
        System.out.println(BLUE + "[INFO] " + message + RESET);
    }

    @Override
    public void error(String message) {
        System.out.println(RED + "[ОШИБКА] " + message + RESET);
    }

    @Override
    public void warning(String message) {
        System.out.println(YELLOW + "[ВНИМАНИЕ] " + message + RESET);
    }

    @Override
    public void success(String message) {
        System.out.println(GREEN + "[УСПЕХ] " + message + RESET);
    }

    @Override
    public void budgetExceeded(String category, double spent, double limit) {
        String message = String.format("ПРЕВЫШЕН БЮДЖЕТ для категории '%s'! Потрачено: %.2f, Лимит: %.2f, Переруб: %.2f", category, spent, limit, spent - limit);
        error(message);
    }

    @Override
    public void budgetNear80Percent(String category, double percentage) {
        String message = String.format("Вы использовали %.1f%% бюджета для категории '%s'", percentage, category);
        warning(message);
    }

    @Override
    public void negativeBalance(double balance) {
        String message = String.format("ВНИМАНИЕ! Ваш баланс отрицательный: %.2f", balance);
        error(message);
    }

    @Override
    public void transferSuccess(String recipient, double amount) {
        String message = String.format(
            "Успешно отправлено %.2f пользователю '%s'", amount, recipient);
            success(message);
    }
}
