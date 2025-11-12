package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.service.AuthService;
import com.finance.core.port.NotificationPort;
import java.util.Scanner;

public class RegisterCommand implements Command {
    private final Scanner scanner;
    private final AuthService authService;
    private final NotificationPort notification;

    public RegisterCommand(Scanner scanner, AuthService authService, NotificationPort notification) {
        this.scanner = scanner;
        this.authService = authService;
        this.notification = notification;
    }

    @Override
    public boolean execute() {
        try {
            System.out.print("Введите новый логин: ");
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

            System.out.print("Подтвердите пароль: ");
            String confirmPassword = scanner.nextLine().trim();

            if (!password.equals(confirmPassword)) {
                notification.error("Пароли не совпадают");
                return false;
            }

            authService.register(login, password);
            notification.success("Пользователь '" + login + "' успешно зарегистрирован");
            return true;
        } catch (IllegalArgumentException e) {
            notification.error(e.getMessage());
            return false;
        } catch (Exception e) {
            notification.error("Ошибка при регистрации: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Регистрация нового пользователя";
    }

    @Override
    public String getUsageExamples() {
        return "register\n  - Введите новый логин, пароль и подтверждение пароля";
    }
}
