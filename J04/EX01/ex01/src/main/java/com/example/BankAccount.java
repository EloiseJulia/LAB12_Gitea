package com.example;

public class BankAccount {
    String accountNumber;
    String ownerName;
    double balance;

    public BankAccount(String accountNumber, String ownerName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("\nError: Deposit amount must be positive");
            return;
        }
        this.balance += amount;
        System.out.println("\nDeposited: $" + amount);
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("\nError: Withdrawal amount must be positive");
            return;
        }
        if ((this.balance - amount) < 0) {
            System.out.println(
                    "\nError: Insufficient balance. Available: $" + getBalance() + ", Requested: $" + amount);
            return;
        }
        this.balance -= amount;
        System.out.println("\nWithdrawn: " + amount);
    }

    public double getBalance() {
        return this.balance;
    }

    public String getAccountNumber() {
        return this.accountNumber;
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public void displayAccountInfo() {
        System.out.println("\nAccount Number: " + getAccountNumber());
        System.out.println("Owner: " + getOwnerName());
        System.out.println("Balance: " + getBalance());
    }
}
