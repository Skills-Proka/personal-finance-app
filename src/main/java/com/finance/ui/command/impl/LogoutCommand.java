package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.core.port.DataPersistencePort;
import com.finance.core.port.NotificationPort;
import com.finance.service.WalletService;

public class LogoutCommand implements Command {
    private final UserSessionHolder sessionHolder;
    private final WalletService walletService;
    private final DataPersistencePort persistence;
    private final NotificationPort notification;

    public LogoutCommand(UserSessionHolder sessionHolder, WalletService walletService, DataPersistencePort persistence, NotificationPort notification) {
        this.sessionHolder = sessionHolder;
        this.walletService = walletService;
        this.persistence = persistence;
        this.notification = notification;
    }

    @Override
    public boolean execute() {
        if (!sessionHolder.isLoggedIn()) {
            notification.warning("Вы не вошли в систему");
            return false;
        }

        try {
            String userId = sessionHolder.getCurrentUser();
            walletService.getWallet(userId).ifPresent(persistence::saveWallet);

            sessionHolder.logout();
            notification.success("Вы вышли из системы");
            return true;
        } catch (Exception e) {
            notification.error("Ошибка при выходе: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Выход из системы с сохранением данных";
    }

    @Override
    public String getUsageExamples() {
        return "logout\n  - Выйти из системы";
    }
}
