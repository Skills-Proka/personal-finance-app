package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.service.TransferService;
import com.finance.core.port.NotificationPort;
import java.util.Scanner;

public class TransferCommand implements Command {
    private final Scanner scanner;
    private final UserSessionHolder sessionHolder;
    private final TransferService transferService;
    private final NotificationPort notification;

    public TransferCommand(Scanner scanner, UserSessionHolder sessionHolder, TransferService transferService, NotificationPort notification) {
        this.scanner = scanner;
        this.sessionHolder = sessionHolder;
        this.transferService = transferService;
        this.notification = notification;
    }

    @Override
    public boolean execute() {
        if (!sessionHolder.isLoggedIn()) {
            notification.error("Требуется авторизация");
            return false;
        }

        try {
            System.out.print("Введите логин получателя: ");
            String recipientLogin = scanner.nextLine().trim();

            if (recipientLogin.isEmpty()) {
                notification.error("Логин получателя не может быть пустым");
                return false;
            }

            System.out.print("Введите сумму перевода: ");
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

            String senderId = sessionHolder.getCurrentUser();
            transferService.transfer(senderId, recipientLogin, amount, description);

            return true;
        } catch (IllegalArgumentException e) {
            notification.error(e.getMessage());
            return false;
        } catch (Exception e) {
            notification.error("Ошибка при переводе: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Отправить деньги другому пользователю";
    }

    @Override
    public String getUsageExamples() {
        return "transfer\n  - Введите логин получателя, сумму и описание перевода";
    }
}
