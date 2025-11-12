package com.finance.core.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {
    private final String id;
    private final TransactionType type;
    private final String category;
    private final double amount;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(String id, TransactionType type, String category, double amount, String description, LocalDateTime timestamp) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %.2f (%s) - %s", timestamp, type.getDisplayName(), amount, category, description);
    }
}
