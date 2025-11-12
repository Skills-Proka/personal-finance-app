package com.finance.service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.finance.core.model.Budget;
import com.finance.core.model.Wallet;
import com.finance.core.port.WalletRepository;

public class ReportService {
    private final WalletRepository walletRepository;

    public ReportService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    /**
     * Получает полный отчет по финансам пользователя
     * @param userId id
     * @return Map с данными отчета
     */
    public Map<String, Object> getFullReport(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("userId", userId);
        report.put("balance", wallet.getBalance());
        report.put("totalIncome", wallet.getTotalIncome());
        report.put("totalExpense", wallet.getTotalExpense());
        report.put("transactionCount", wallet.getTransactions().size());

        Map<String, Double> incomeByCategory = new HashMap<>();
        for (String category : wallet.getAllCategories()) {
            double income = wallet.getIncomeByCategory(category);
            if (income > 0) {
                incomeByCategory.put(category, income);
            }
        }
        report.put("incomeByCategories", incomeByCategory);

        Map<String, Double> expenseByCategory = new HashMap<>();
        for (String category : wallet.getAllCategories()) {
            double expense = wallet.getExpenseByCategory(category);
            if (expense > 0) {
                incomeByCategory.put(category, expense);
            }
        }
        report.put("expenseByCategories", expenseByCategory);

        Map<String, Map<String, Double>> budgets = new HashMap<>();
        for (Budget budget : wallet.getBudgets().values()) {
            Map<String, Double> budgetInfo = new HashMap<>();
            budgetInfo.put("limit", budget.getLimitAmount());
            budgetInfo.put("spent", budget.getSpentAmount());
            budgetInfo.put("remaining", budget.getRemainingAmount());
            budgets.put(budget.getCategory(), budgetInfo);
        }
        report.put("budgets", budgets);

        return report;
    }

    /**
     * Получает топ категорий по расходам
     * @param userId id
     * @param limit кол-во результатов
     * @return отсортированная Map категория -> расход
     */
    public Map<String, Double> getTopExpenseCategories(String userId, int limit) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));

        Map<String, Double> expenses = new HashMap<>();
        for (String category : wallet.getAllCategories()) {
            double expense = wallet.getExpenseByCategory(category);
            if (expense > 0) {
                expenses.put(category, expense);
            }
        }

        return expenses.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(limit)
            .collect(LinkedHashMap::new,
                    (m, e) -> m.put(e.getKey(), e.getValue()),
                    Map::putAll);
    }

    /**
     * Получает топ категорий по доходам
     * @param userId id 
     * @param limit кол-во результатов
     * @return отсортированная Map категория -> доход
     */
    public Map<String, Double> getTopIncomeCategories(String userId, int limit) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        Map<String, Double> incomes = new HashMap<>();
        for (String category : wallet.getAllCategories()) {
            double income = wallet.getIncomeByCategory(category);
            if (income > 0) {
                incomes.put(category, income);
            }
        }

        return incomes.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(limit)
            .collect(LinkedHashMap::new,
                    (m, e) -> m.put(e.getKey(), e.getValue()),
                    Map::putAll);
    }

    /**
     * Получает процент трат от дохода
     * @param userId id
     * @return процент (0-100) или 0
     */
    public double getExpensePercentage(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Кошелек не найден"));

        double income = wallet.getTotalIncome();
        if (income == 0) {
            return 0;
        }

        return (wallet.getTotalExpense() / income) * 100;
    }
}
