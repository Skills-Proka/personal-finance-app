package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.core.model.Transaction;
import com.finance.service.FinanceService;
import com.finance.core.port.NotificationPort;
import com.finance.ui.formatter.TableFormatter;
import java.util.List;

public class TransactionsCommand implements Command {
    private final UserSessionHolder sessionHolder;
    private final FinanceService financeService;
    private final NotificationPort notification;
    private final TableFormatter formatter;

    public TransactionsCommand(UserSessionHolder sessionHolder, FinanceService financeService, NotificationPort notification, TableFormatter formatter) {
        this.sessionHolder = sessionHolder;
        this.financeService = financeService;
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
            List<Transaction> transactions = financeService.getTransactions(userId);

            if (transactions.isEmpty()) {
                notification.info("У вас нет транзакций");
                return true;
            }

            System.out.println("\n" + formatter.formatHeader("ВСЕ ТРАНЗАКЦИИ"));

            String[] headers = {"Тип", "Категория", "Сумма", "Описание", "Дата"};
            String[][] rows = new String[transactions.size()][5];

            for (int i = 0; i < transactions.size(); i++) {
                Transaction t = transactions.get(i);
                rows[i][0] = t.getType().getDisplayName();
                rows[i][1] = t.getCategory();
                rows[i][2] = String.format("%.2f", t.getAmount());
                rows[i][3] = t.getDescription().length() > 20 
                    ? t.getDescription().substring(0, 20) + "..." 
                    : t.getDescription();
                rows[i][4] = t.getTimestamp().toString();
            }

            System.out.println(formatter.formatTable(headers, rows));
            System.out.println("\nВсего транзакций: " + transactions.size() + "\n");

            return true;
        } catch (Exception e) {
            notification.error("Ошибка при получении транзакций: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Показать все транзакции";
    }

    @Override
    public String getUsageExamples() {
        return "transactions\n  - Выведет список всех ваших транзакций в виде таблицы";
    }
}
