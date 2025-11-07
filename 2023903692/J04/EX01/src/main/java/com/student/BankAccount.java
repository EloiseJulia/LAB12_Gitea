package com.student;

public class BankAccount {
    private final String accountNumber;
    private final String ownerName;
    private double balance;

    public BankAccount(String accountNumber, String ownerName, double initialBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty.");
        }
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name cannot be null or empty.");
        }

        this.accountNumber = accountNumber.trim();
        this.ownerName = ownerName.trim();
        if (initialBalance < 0) {
            System.out.println("Error: Initial balance cannot be negative. Setting to 0.");
            this.balance = 0.0;
        } else {
            this.balance = initialBalance;
        }
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Deposit amount must be positive.");
            return;
        }
        balance += amount;
        System.out.printf("Deposited: $%.2f%n", amount);
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be positive.");
            return;
        }
        if (balance < amount) {
            System.out.printf("Error: Insufficient balance. Available: $%.2f, Requested: $%.2f%n", balance, amount);
            return;
        }
        balance -= amount;
        System.out.printf("Withdrawn: $%.2f%n", amount);
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void displayAccountInfo() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Owner: " + ownerName);
        System.out.printf("Balance: $%.2f%n", balance);
    }
}

