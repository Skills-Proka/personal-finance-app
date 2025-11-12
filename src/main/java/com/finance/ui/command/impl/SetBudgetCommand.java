package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.service.BudgetService;
import com.finance.core.port.NotificationPort;
import java.util.Scanner;

public class SetBudgetCommand implements Command {
    private final Scanner scanner;
    private final UserSessionHolder sessionHolder;
    private final BudgetService budgetService;
    private final NotificationPort notification;

    public SetBudgetCommand(Scanner scanner, UserSessionHolder sessionHolder, BudgetService budgetService, NotificationPort notification) {
        this.scanner = scanner;
        this.sessionHolder = sessionHolder;
        this.budgetService = budgetService;
        this.notification = notification;
    }

    @Override
    public boolean execute() {
        if (!sessionHolder.isLoggedIn()) {
            notification.error("Требуется авторизация");
            return false;
        }

        try {
            System.out.print("Введите категорию: ");
            String category = scanner.nextLine().trim();

            System.out.print("Введите лимит бюджета: ");
            String limitStr = scanner.nextLine().trim();
            double limit;
            try {
                limit = Double.parseDouble(limitStr);
            } catch (NumberFormatException e) {
                notification.error("Лимит должен быть числом");
                return false;
            }

            String userId = sessionHolder.getCurrentUser();
            budgetService.setBudget(userId, category, limit);

            return true;
        } catch (IllegalArgumentException e) {
            notification.error(e.getMessage());
            return false;
        } catch (Exception e) {
            notification.error("Ошибка при установке бюджета: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Установить бюджет для категории";
    }

    @Override
    public String getUsageExamples() {
        return "set-budget\n  - Введите категорию и лимит бюджета";
    }
}
