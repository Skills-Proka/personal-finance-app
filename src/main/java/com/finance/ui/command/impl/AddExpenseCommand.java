package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.service.FinanceService;
import com.finance.service.BudgetService;
import com.finance.core.port.NotificationPort;
import java.util.Scanner;

public class AddExpenseCommand implements Command {
    private final Scanner scanner;
    private final UserSessionHolder sessionHolder;
    private final FinanceService financeService;
    private final BudgetService budgetService;
    private final NotificationPort notification;

    public AddExpenseCommand(Scanner scanner, UserSessionHolder sessionHolder, FinanceService financeService, BudgetService budgetService, NotificationPort notification) {
        this.scanner = scanner;
        this.sessionHolder = sessionHolder;
        this.financeService = financeService;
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

            System.out.print("Введите сумму: ");
            String amountStr = scanner.nextLine().trim();
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                notification.error("Сумма должна быть числом");
                return false;
            }

            System.out.print("Введите описание (опционально): ");
            String description = scanner.nextLine().trim();

            String userId = sessionHolder.getCurrentUser();
            financeService.addExpense(userId, category, amount, description);

            budgetService.checkBudgetsStatus(userId);

            return true;
        } catch (IllegalArgumentException e) {
            notification.error(e.getMessage());
            return false;
        } catch (Exception e) {
            notification.error("Ошибка при добавлении расхода: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Добавить расход";
    }

    @Override
    public String getUsageExamples() {
        return "add-expense\n  - Интерактивно добавьте категорию, сумму и описание расхода";
    }
}
