package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.service.FinanceService;
import com.finance.core.port.NotificationPort;
import java.util.Scanner;

public class AddIncomeCommand implements Command {
    private final Scanner scanner;
    private final UserSessionHolder sessionHolder;
    private final FinanceService financeService;
    private final NotificationPort notification;

    public AddIncomeCommand(Scanner scanner, UserSessionHolder sessionHolder, FinanceService financeService, NotificationPort notification) {
        this.scanner = scanner;
        this.sessionHolder = sessionHolder;
        this.financeService = financeService;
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
            financeService.addIncome(userId, category, amount, description);

            return true;
        } catch (IllegalArgumentException e) {
            notification.error(e.getMessage());
            return false;
        } catch (Exception e) {
            notification.error("Ошибка при добавлении дохода: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Добавить доход";
    }

    @Override
    public String getUsageExamples() {
        return "add-income\n  - Интерактивно добавьте категорию, сумму и описание дохода";
    }
}
