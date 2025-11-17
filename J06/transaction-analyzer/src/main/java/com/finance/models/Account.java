package com.finance.models;

import java.util.Objects;

public class Account {
    private final String accountId;
    private final Customer customer;
    private double balance;
    private final String currency;
    private final String accountType;

    public Account(String accountId, Customer customer, double balance, String currency, String accountType) {
        this.accountId = accountId;
        this.customer = customer;
        this.balance = balance;
        this.currency = currency;
        this.accountType = accountType;
    }

    public String getAccountId() {
        return accountId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public String getAccountType() {
        return accountType;
    }

    public void updateBalance(double amount) {
        this.balance += amount;
    }

    @Override
    public String toString() {
        return String.format("Account{accountId='%s', customer=%s, balance=%.2f, currency='%s', accountType='%s'}",
                accountId, customer.getName(), balance, currency, accountType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Account account = (Account) o;
        return Objects.equals(accountId, account.accountId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountId);
    }
}