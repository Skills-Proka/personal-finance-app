package com.finance.core.model;

import java.util.Objects;

public class Budget {
    private final String category;
    private double limitAmount;
    private double spentAmount;

    public Budget(String category, double limitAmount) {
        this.category = category;
        this.limitAmount = limitAmount;
        this.spentAmount = 0.0;
    }

    public String getCategory() {
        return category;
    }

    public double getLimitAmount() {
        return limitAmount;
    }

    public double getSpentAmount() {
        return spentAmount;
    }

    public double getRemainingAmount() {
        return limitAmount - spentAmount;
    }

    public double getPercentageUsed() {
        if (limitAmount == 0) {
            return 100.0;
        }
        return (spentAmount / limitAmount) * 100.0;
    }

    public boolean isExceeded() {
        return spentAmount > limitAmount;
    }

    public boolean isNear80Percent() {
        return getPercentageUsed() >= 80.0 && getPercentageUsed() < 100.0;
    }

    public void setLimitAmount(double limitAmount) {
        if (limitAmount < 0) {
            throw new IllegalArgumentException("Лимит не может быть отрицательным");
        }
        this.limitAmount = limitAmount;
        if (this.spentAmount > limitAmount) {
            this.spentAmount = limitAmount;
        }
    }

    public void addSpent(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Потраченная сумма не может быть отрицательной");
        }
        this.spentAmount += amount;
    }

    public void subtractSpent(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Вычитаемая сумма не может быть отрицательной");
        }
        this.spentAmount = Math.max(0, this.spentAmount - amount);
    }

    public void resetSpent() {
        this.spentAmount = 0.0;
    }

    public void setSpentAmountDirectly(double spentAmount) {
        if (spentAmount < 0) {
            throw new IllegalArgumentException("Потраченная сумма не может быть отрицательной");
        }
        this.spentAmount = spentAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Budget budget = (Budget) o;
        return Objects.equals(category, budget.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category);
    }

    @Override
    public String toString() {
        return String.format("%s: Лимит=%.2f, Потрачено=%.2f, Осталось=%.2f", category, limitAmount, spentAmount, getRemainingAmount());
    }
}
