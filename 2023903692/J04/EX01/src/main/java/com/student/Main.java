package com.student;

public class Main {
    public static void main(String[] args) {
        BankAccount account = new BankAccount("ACC001", "Alice Smith", 1000.0);

        account.displayAccountInfo();
        System.out.println();

        account.deposit(500.0);
        System.out.printf("Balance after deposit: %.2f%n%n", account.getBalance());

        account.withdraw(300.0);
        System.out.printf("Balance after withdrawal: %.2f%n%n", account.getBalance());

        account.withdraw(2000.0);
        System.out.println();

        account.deposit(-100.0);
        account.withdraw(-50.0);
    }
}

