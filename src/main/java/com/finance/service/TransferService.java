package com.finance.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.finance.core.model.Transaction;
import com.finance.core.model.TransactionType;
import com.finance.core.model.Wallet;
import com.finance.core.port.NotificationPort;
import com.finance.core.port.WalletRepository;

public class TransferService {
    private final WalletRepository walletRepository;
    private final NotificationPort notification;

    public TransferService(WalletRepository walletRepository, NotificationPort notification) {
        this.walletRepository = walletRepository;
        this.notification = notification;
    }

    /**
     * Выполняет перевод между двумя кошельками
     * @param senderUserId id отправителя
     * @param recipientUserId id получателя
     * @param amount сумма
     * @param description описание
     * @throws IllegalArgumentException если операция невозможна
     */
    public void transfer(String senderUserId, String recipientUserId, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (senderUserId.equals(recipientUserId)) {
            throw new IllegalArgumentException("Нельзя переводить себе");
        }

        Wallet senderWallet = walletRepository.findByUserId(senderUserId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек отправителя не найден"));
        Wallet recipientWallet = walletRepository.findByUserId(recipientUserId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек получателя не найден"));
        if (senderWallet.getBalance() < amount) {
            throw new IllegalArgumentException(String.format("Недостаточно средств. Баланс: %.2f, Требуется: %.2f", senderWallet.getBalance(), amount));
        }

        String txId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        Transaction senderTx = new Transaction(
            txId + "_send",
            TransactionType.EXPENSE,
            "Перевод",
            amount,
            String.format("Перевод пользователю '%s'. %s", recipientUserId, description != null ? description : ""),
            now
        );

        Transaction recipientTx = new Transaction(
            txId + "_receive",
            TransactionType.INCOME,
            "Перевод",
            amount,
            String.format("Перевод от пользователя '%s'. %s", senderUserId, description != null ? description : ""),
            now
        );
        
        senderWallet.addTransaction(senderTx);
        recipientWallet.addTransaction(recipientTx);

        walletRepository.save(senderWallet);
        walletRepository.save(recipientWallet);

        notification.transferSuccess(recipientUserId, amount);
    }

    /**
     * Получает информацию о переводах пользователя
     * @param userId id
     * @return кол-во входящих и исходящих переводов
     */
    public Map<String, Object> getTransferStats(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));
        
        int incomingTransfers = 0;
        int outgoingTransfers = 0;
        double incomingAmount = 0;
        double outgoingAmount = 0;

        for (Transaction t : wallet.getTransactions()) {
            if (t.getCategory().equals("Перевод")) {
                if (t.getType() == TransactionType.INCOME) {
                    incomingTransfers++;
                    incomingAmount += t.getAmount();
                } else {
                    outgoingTransfers++;
                    outgoingAmount += t.getAmount();
                }
            }
        }

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("incomingTransfers", incomingTransfers);
        stats.put("outgoingTransfers", outgoingTransfers);
        stats.put("incomingAmount", incomingAmount);
        stats.put("outgoingAmount", outgoingAmount);

        return stats;
    }
}
