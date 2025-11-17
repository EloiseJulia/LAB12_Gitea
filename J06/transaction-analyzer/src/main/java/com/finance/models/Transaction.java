package com.finance.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Transaction {
    private final String transactionId;
    private final Account account;
    private final TransactionType type;
    private final double amount;
    private final LocalDateTime timestamp;
    private final String description;
    private final String category;

    public Transaction(String transactionId, Account account, TransactionType type,
            double amount, LocalDateTime timestamp, String description, String category) {
        this.transactionId = transactionId;
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
        this.category = category;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Account getAccount() {
        return account;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public boolean isLargeTransaction() {
        return amount > 1000;
    }

    public String getMonth() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    @Override
    public String toString() {
        return String.format("Transaction{id='%s', type=%s, amount=%.2f %s, date=%s, category='%s', desc='%s'}",
                transactionId, type, amount, account.getCurrency(),
                timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE), category, description);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }
}