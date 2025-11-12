package com.finance.ui.command.impl;

import java.util.Scanner;

import com.finance.core.port.DataPersistencePort;
import com.finance.core.port.NotificationPort;
import com.finance.service.AuthService;
import com.finance.service.WalletService;
import com.finance.ui.command.Command;

public class LoginCommand implements Command {
    private final Scanner scanner;
    private final AuthService authService;
    private final WalletService walletService;
    private final DataPersistencePort persistence;
    private final NotificationPort notification;
    private final UserSessionHolder sessionHolder;

    public LoginCommand(Scanner scanner, AuthService authService, WalletService walletService, DataPersistencePort persistence, NotificationPort notification, UserSessionHolder sessionHolder) {
        this.scanner = scanner;
        this.authService = authService;
        this.walletService = walletService;
        this.persistence = persistence;
        this.notification = notification;
        this.sessionHolder = sessionHolder;
    }

    @Override
    public boolean execute() {
        if (sessionHolder.isLoggedIn()) {
            notification.warning("Вы уже вошли в систему. Сначала из системы нужно выйти");
            return false;
        }

        try {
            System.out.print("Введите логин: ");
            String login = scanner.nextLine().trim();
            if (login.isEmpty()) {
                notification.error("Логин не может быть пустым");
                return false;
            }

            System.out.print("Введите пароль: ");
            String password = scanner.nextLine().trim();
            if (password.isEmpty()) {
                notification.error("Пароль не может быть пустым");
                return false;
            }

            if (!authService.authenticate(login, password)) {
                notification.error("Неверный логин или пароль");
                return false;
            }

            if (persistence.walletExists(login)) {
                var wallet = persistence.loadWallet(login);
                if (wallet != null) {
                    walletService.saveWallet(wallet);
                }
            } else {
                walletService.createWallet(login);
            }

            sessionHolder.setCurrentUser(login);
            notification.success("Вы успешно вошли в систему как '" + login + "'");
            return true;
        } catch (Exception e) {
            notification.error("Ошибка при входе: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Вход в приложение";
    }

    @Override
    public String getUsageExamples() {
        return "login\n - Введите логин для входа";
    }
}
