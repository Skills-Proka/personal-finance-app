package com.finance.core.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Wallet {
    private final String userId;
    private double balance;
    private final List<Transaction> transactions;
    private final Map<String, Budget> budgets;

    public Wallet(String userId) {
        this.userId = userId;
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }

    public String getUserId() {
        return userId;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public Map<String, Budget> getBudgets() {
        return new HashMap<>(budgets);
    }

    public Budget getBudget(String category) {
        return budgets.get(category);
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Транзакция не может быть null");
        }
        transactions.add(transaction);

        if (transaction.getType() == TransactionType.INCOME) {
            balance += transaction.getAmount();
        } else {
            balance -= transaction.getAmount();
            Budget budget = budgets.get(transaction.getCategory());
            if (budget != null) {
                budget.addSpent(transaction.getAmount());
            }
        }
    }

    public void setBudget(String category, double limitAmount) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
        if (limitAmount < 0) {
            throw new IllegalArgumentException("Лимит не может быть отрицательным");
        }

        Budget existingBudget = budgets.get(category);
        if (existingBudget != null) {
            existingBudget.setLimitAmount(limitAmount);
        } else {
            budgets.put(category, new Budget(category, limitAmount));
        }
    }

    public void removeBudget(String category) {
        budgets.remove(category);
    }

    public double getTotalIncome() {
        return transactions.stream()
            .filter(t -> t.getType() == TransactionType.INCOME)
            .mapToDouble(Transaction::getAmount)
            .sum();
    }

    public double getTotalExpense() {
        return transactions.stream()
            .filter(t -> t.getType() == TransactionType.EXPENSE)
            .mapToDouble(Transaction::getAmount)
            .sum();
    }

    public double getIncomeByCategory(String category) {
        return transactions.stream()
            .filter(t -> t.getType() == TransactionType.INCOME && t.getCategory().equals(category))
            .mapToDouble(Transaction::getAmount)
            .sum();
    }

    public double getExpenseByCategory(String category) {
        return transactions.stream()
            .filter(t -> t.getType() == TransactionType.EXPENSE && t.getCategory().equals(category))
            .mapToDouble(Transaction::getAmount)
            .sum();
    }

    public Set<String> getAllCategories() {
        Set<String> categories = new HashSet<>();
        for (Transaction t : transactions) {
            categories.add(t.getCategory());
        }
        return categories;
    }

    public boolean hasNegativeBalance() {
        return balance < 0;
    }

    public void setBalanceDirectly(double balance) {
        this.balance = balance;
    }

    public void addTransactionDirectly(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Транзакция не может быть null");
        }
        this.transactions.add(transaction);
    }

    public void addBudgetDirectly(Budget budget) {
        if (budget == null) {
            throw new IllegalArgumentException("Бюджет не может быть null");
        }
        this.budgets.put(budget.getCategory(), budget);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Wallet wallet = (Wallet) o;
        return Objects.equals(userId, wallet.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return String.format("Wallet={userId='%s', balance=%.2f, transactions=%d, budgets=%d}", userId, balance, transactions.size(), budgets.size());
    }
}
