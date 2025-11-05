package com.example;

public class Main {
    public static void main(String[] args) {
        // Test 1: Create an account
        BankAccount account = new BankAccount("ACC001", "Alice Smith", 1000.0);

        // Test 2: Display account info
        account.displayAccountInfo();

        // Test 3: Deposit money
        account.deposit(500.0);
        System.out.println("Balance after deposit: " + account.getBalance());

        // Test 4: Withdraw money (valid)
        account.withdraw(300.0);
        System.out.println("Balance after withdrawal: " + account.getBalance());

        // Test 5: Withdraw money (insufficient balance)
        account.withdraw(2000.0);

        // Test 6: Invalid operations
        account.deposit(-100.0); // Should show error
        account.withdraw(-50.0); // Should show error
    }
}