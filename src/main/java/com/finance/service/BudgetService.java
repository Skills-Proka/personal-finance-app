package com.finance.service;

import com.finance.core.model.Budget;
import com.finance.core.model.Wallet;
import com.finance.core.port.WalletRepository;
import com.finance.core.port.ValidationPort;
import com.finance.core.port.NotificationPort;
import java.util.*;

public class BudgetService {
    private final WalletRepository walletRepository;
    private final ValidationPort validation;
    private final NotificationPort notification;

    public BudgetService(WalletRepository walletRepository,
                         ValidationPort validation,
                         NotificationPort notification) {
        this.walletRepository = walletRepository;
        this.validation = validation;
        this.notification = notification;
    }

    /**
     * Устанавливает бюджет для категории
     * @param userId id 
     * @param category категория
     * @param limitAmount лимит
     * @throws IllegalArgumentException если данные некорректны
     */
    public void setBudget(String userId, String category, double limitAmount) {
        if (!validation.isValidAmount(limitAmount)) {
            throw new IllegalArgumentException(validation.getAmountErrorMessage());
        }
        if (!validation.isValidCategory(category)) {
            throw new IllegalArgumentException(validation.getCategoryErrorMessage());
        }

        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        wallet.setBudget(category, limitAmount);
        walletRepository.save(wallet);

        notification.success(String.format(
            "Бюджет для категории '%s' установлен на %.2f", category, limitAmount));
    }

    /**
     * Получает бюджет для категории
     * @param userId id 
     * @param category категория
     * @return Optional с бюджетом 
     */
    public Optional<Budget> getBudget(String userId, String category) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return Optional.ofNullable(wallet.getBudget(category));
    }

    /**
     * Получает все бюджеты пользователя
     * @param userId id 
     * @return Map категория -> бюджет
     */
    public Map<String, Budget> getAllBudgets(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));
        return wallet.getBudgets();
    }

    /**
     * Удаляет бюджет для категории
     * @param userId id 
     * @param category категория
     */
    public void removeBudget(String userId, String category) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        wallet.removeBudget(category);
        walletRepository.save(wallet);

        notification.success("Бюджет для категории '" + category + "' удалён");
    }

    /**
     * Проверяет статус бюджета и отправляет уведомления 
     * @param userId id 
     */
    public void checkBudgetsStatus(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        for (Budget budget : wallet.getBudgets().values()) {
            if (budget.isExceeded()) {
                notification.budgetExceeded(
                    budget.getCategory(),
                    budget.getSpentAmount(),
                    budget.getLimitAmount()
                );
            } else if (budget.isNear80Percent()) {
                notification.budgetNear80Percent(
                    budget.getCategory(),
                    budget.getPercentageUsed()
                );
            }
        }
    }

    /**
     * Получает сводку по бюджетам с остатком для каждой категории
     * @param userId id пользователя
     * @return Map категория -> Map(limit, spent, remaining, percentage)
     */
    public Map<String, Map<String, Double>> getBudgetSummary(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        Map<String, Map<String, Double>> summary = new LinkedHashMap<>();

        for (Budget budget : wallet.getBudgets().values()) {
            Map<String, Double> budgetData = new LinkedHashMap<>();
            budgetData.put("limit", budget.getLimitAmount());
            budgetData.put("spent", budget.getSpentAmount());
            budgetData.put("remaining", budget.getRemainingAmount());
            budgetData.put("percentage", budget.getPercentageUsed());
            summary.put(budget.getCategory(), budgetData);
        }

        return summary;
    }
}
