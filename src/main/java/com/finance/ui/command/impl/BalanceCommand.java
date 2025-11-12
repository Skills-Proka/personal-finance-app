package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.service.WalletService;
import com.finance.core.port.NotificationPort;

public class BalanceCommand implements Command {
    private final UserSessionHolder sessionHolder;
    private final WalletService walletService;
    private final NotificationPort notification;

    public BalanceCommand(UserSessionHolder sessionHolder, WalletService walletService, NotificationPort notification) {
        this.sessionHolder = sessionHolder;
        this.walletService = walletService;
        this.notification = notification;
    }

    @Override
    public boolean execute() {
        if (!sessionHolder.isLoggedIn()) {
            notification.error("Требуется авторизация");
            return false;
        }

        try {
            String userId = sessionHolder.getCurrentUser();
            double balance = walletService.getBalance(userId);

            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║  Ваш баланс: " + String.format("%-47.2f", balance) + "║");
            System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

            return true;
        } catch (Exception e) {
            notification.error("Ошибка при получении баланса: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Показать текущий баланс";
    }

    @Override
    public String getUsageExamples() {
        return "balance\n  - Выведет ваш текущий баланс";
    }
}
