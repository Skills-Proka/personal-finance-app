package com.finance.ui.command.impl;

import java.util.Map;

import com.finance.core.port.NotificationPort;
import com.finance.service.BudgetService;
import com.finance.service.FinanceService;
import com.finance.ui.command.Command;
import com.finance.ui.formatter.TableFormatter;

public class StatisticsCommand implements Command {
    private final UserSessionHolder sessionHolder;
    private final FinanceService financeService;
    private final BudgetService budgetService;
    private final NotificationPort notification;
    private final TableFormatter formatter;

    public StatisticsCommand(UserSessionHolder sessionHolder, FinanceService financeService, BudgetService budgetService, NotificationPort notification, TableFormatter formatter) {
        this.sessionHolder = sessionHolder;
        this.financeService = financeService;
        this.budgetService = budgetService;
        this.notification = notification;
        this.formatter = formatter;
    }

    @Override
    public boolean execute() {
        if (sessionHolder.isLoggedIn()) {
            notification.error("Требуется авторизация");
            return false;
        }

        try {
            String userId = sessionHolder.getCurrentUser();

            double totalIncome = financeService.getTotalIncome(userId);
            double totalExpense = financeService.getTotalExpense(userId);

            System.out.println("\n" + formatter.formatHeader("ОБЩаЯ СТАТИСТИКА"));

            System.out.println("Общий доход: " + formatter.formatCurrency(totalIncome));
            System.out.println("Общие расходы: " + formatter.formatCurrency(totalExpense));
            System.out.println("Баланс: " + formatter.formatCurrency(totalIncome - totalExpense));

            Map<String, Map<String, Double>> incomeByCategory = financeService.getSummaryByCategories(userId);
            if (!incomeByCategory.isEmpty()) {
                System.out.println("\n" + formatter.formatHeader("ДОХОДЫ ПО КАТЕГОРИЯМ"));
                for (String category : incomeByCategory.keySet()) {
                    double income = incomeByCategory.get(category).get("income");
                    if (income > 0) {
                        System.out.println(" " + category + ": " + formatter.formatCurrency(income));
                    }
                }
            }

            System.out.println("\n" + formatter.formatHeader("РАСХОДЫ ПО КАТЕГОРИЯМ"));
            for (String category : incomeByCategory.keySet()) {
                double expense = incomeByCategory.get(category).get("expense");
                if (expense > 0) {
                    System.out.println("  " + category + ": " + formatter.formatCurrency(expense));
                }
            }

            Map<String, Map<String, Double>> budgets = budgetService.getBudgetSummary(userId);
            if (!budgets.isEmpty()) {
                System.out.println("\n" + formatter.formatHeader("БЮДЖЕТЫ ПО КАТЕГОРИЯМ"));
                for (String category : budgets.keySet()) {
                    Map<String, Double> budget = budgets.get(category);
                    double limit = budget.get("limit");
                    double spent = budget.get("spent");
                    double remaining = budget.get("remaining");
                    double percentage = budget.get("percentage");

                    System.out.println(String.format(
                        "  %s: Лимит=%.2f, Потрачено:=%.2f, Осталось=%.2f (%.1f%%)",
                        category, limit, spent, remaining, percentage));
                }
            }

            System.out.println();
            return true;
        } catch (Exception e) {
            notification.error("Ошибка при выводе статистики: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Показать статистику по финансам";
    }

    @Override
    public String getUsageExamples() {
        return "statistics\n  - Выведет полную статистику по доходам, расходам и бюджетам";
    }
}
