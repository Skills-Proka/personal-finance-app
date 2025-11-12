package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.core.model.Budget;
import com.finance.service.BudgetService;
import com.finance.core.port.NotificationPort;
import com.finance.ui.formatter.TableFormatter;
import java.util.Map;

public class BudgetsCommand implements Command {
    private final UserSessionHolder sessionHolder;
    private final BudgetService budgetService;
    private final NotificationPort notification;
    private final TableFormatter formatter;

    public BudgetsCommand(UserSessionHolder sessionHolder, BudgetService budgetService, NotificationPort notification, TableFormatter formatter) {
        this.sessionHolder = sessionHolder;
        this.budgetService = budgetService;
        this.notification = notification;
        this.formatter = formatter;
    }

    @Override
    public boolean execute() {
        if (!sessionHolder.isLoggedIn()) {
            notification.error("Требуется авторизация");
            return false;
        }

        try {
            String userId = sessionHolder.getCurrentUser();
            Map<String, Budget> budgets = budgetService.getAllBudgets(userId);

            if (budgets.isEmpty()) {
                notification.info("У вас нет установленных бюджетов");
                return true;
            }

            System.out.println("\n" + formatter.formatHeader("ВСЕ БЮДЖЕТЫ"));

            String[] headers = {"Категория", "Лимит", "Потрачено", "Осталось", "Процент"};
            String[][] rows = new String[budgets.size()][5];

            int i = 0;
            for (Budget budget : budgets.values()) {
                rows[i][0] = budget.getCategory();
                rows[i][1] = String.format("%.2f", budget.getLimitAmount());
                rows[i][2] = String.format("%.2f", budget.getSpentAmount());
                rows[i][3] = String.format("%.2f", budget.getRemainingAmount());
                rows[i][4] = String.format("%.1f%%", budget.getPercentageUsed());
                i++;
            }

            System.out.println(formatter.formatTable(headers, rows));
            System.out.println("\nВсего бюджетов: " + budgets.size() + "\n");

            return true;
        } catch (Exception e) {
            notification.error("Ошибка при получении бюджетов: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Показать все установленные бюджеты";
    }

    @Override
    public String getUsageExamples() {
        return "budgets\n  - Выведет таблицу со всеми бюджетами и их статусом";
    }
}
