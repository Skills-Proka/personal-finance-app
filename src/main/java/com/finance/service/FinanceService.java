package com.finance.service;

import java.time.LocalDateTime;
import java.util.*;

import com.finance.core.model.*;
import com.finance.core.port.NotificationPort;
import com.finance.core.port.ValidationPort;
import com.finance.core.port.WalletRepository;

public class FinanceService {
    private final WalletRepository walletRepository;
    private final ValidationPort validation;
    private final NotificationPort notification;

    public FinanceService(WalletRepository walletRepository, ValidationPort validation, NotificationPort notification) {
        this.walletRepository = walletRepository;
        this. validation = validation;
        this.notification = notification;
    }

    /**
     * Добавляет доход в кошелек 
     * @param userId id
     * @param category категория дохода
     * @param amount сумма
     * @param description описание
     * @throws IllegalArgumentException если некорректные данные
     */
    public void addIncome(String userId, String category, double amount, String description) {
        if (!validation.isValidAmount(amount)) {
            throw new IllegalArgumentException(validation.getAmountErrorMessage());
        }
        if (!validation.isValidCategory(category)) {
            throw new IllegalArgumentException(validation.getCategoryErrorMessage());
        }

        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));

        String id = UUID.randomUUID().toString();
        Transaction transaction = new Transaction(
            id, 
            TransactionType.INCOME,
            category,
            amount,
            description != null ? description : "",
            LocalDateTime.now()
        );

        wallet.addTransaction(transaction);
        walletRepository.save(wallet);

        notification.success(String.format("Добавлен доход: %s в категорию '%s' на сумму %.2f", description != null ? description : "(без описания)", category, amount));
    }

    /**
     * Добавляет расход в кошелёк пользователя
     * @param userId id 
     * @param category категория расхода
     * @param amount сумма
     * @param description описание
     * @throws IllegalArgumentException если данные некорректны
     */
    public void addExpense(String userId, String category, double amount, String description) {
        if (!validation.isValidAmount(amount)) {
            throw new IllegalArgumentException(validation.getAmountErrorMessage());
        }
        if (!validation.isValidCategory(category)) {
            throw new IllegalArgumentException(validation.getCategoryErrorMessage());
        }

        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        String id = UUID.randomUUID().toString();
        Transaction transaction = new Transaction(
            id,
            TransactionType.EXPENSE,
            category,
            amount,
            description != null ? description : "",
            LocalDateTime.now()
        );

        wallet.addTransaction(transaction);
        walletRepository.save(wallet);

        notification.success(String.format("Добавлен расход: %s в категорию '%s' на сумму %.2f",
            description != null ? description : "(без описания)", category, amount));

        if (wallet.hasNegativeBalance()) {
            notification.negativeBalance(wallet.getBalance());
        }
    }

    /**
     * Получает все транзакции пользователя
     * @param userId id
     * @return список транзакций
     */
    public List<Transaction> getTransactions(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));
        return wallet.getTransactions();
    }

    /**
     * Получает транзакции за период
     * @param userId id
     * @param dateRange диапазон дат
     * @return список транзакций в диапазоне
     */
    public List<Transaction> getTransactionsByDateRange(String userId, DateRange dateRange) {
        List<Transaction> allTransactions = getTransactions(userId);
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : allTransactions) {
            if (dateRange.contains(t.getTimestamp())) {
                filtered.add(t);
            }
        }

        return filtered;
    }

    /**
     * Получает транзакции по категориям
     * @param userId id
     * @param categories список категорий
     * @return список транзакций в указанных категориях
     */
    public List<Transaction> getTransactionsByCategories(String userId, List<String> categories) {
        List<Transaction> allTransactions = getTransactions(userId);
        List<Transaction> filtered = new ArrayList<>();
        Set<String> categorySet = new HashSet<>(categories);

        for (Transaction t : allTransactions) {
            if (categorySet.contains(t.getCategory())) {
                filtered.add(t);
            }
        }

        return filtered;
    }

    /**
     * Получает общий доход пользователя
     * @param userId id 
     * @return общий доход
     */
    public double getTotalIncome(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return wallet.getTotalIncome();
    }

    /**
     * Получает общий расход пользователя
     * @param userId id 
     * @return общий расход
     */
    public double getTotalExpense(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return wallet.getTotalExpense();
    }

    /**
     * Получает доход по категории
     * @param userId id 
     * @param category категория
     * @return доход по категории
     */
    public double getIncomeByCategory(String userId, String category) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return wallet.getIncomeByCategory(category);
    }

    /**
     * Получает расход по категории
     * @param userId id 
     * @param category категория
     * @return расход по категории
     */
    public double getExpenseByCategory(String userId, String category) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return wallet.getExpenseByCategory(category);
    }

    /**
     * Получает все категории пользователя
     * @param userId id 
     * @return множество категорий
     */
    public Set<String> getAllCategories(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return wallet.getAllCategories();
    }

    /**
     * Получает кол-во доходов и расходов по категориям
     * @param userId id
     * @return Map категория -> Map(income, expense)
     */
    public Map<String, Map<String, Double>> getSummaryByCategories(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));

        Map<String, Map<String, Double>> summary = new HashMap<>();
        
        for (String category : wallet.getAllCategories()) {
            Map<String, Double> categoryData = new HashMap<>();
            categoryData.put("income", wallet.getIncomeByCategory(category));
            categoryData.put("expense", wallet.getExpenseByCategory(category));
            summary.put(category, categoryData);
        }

        return summary;
    }
}
