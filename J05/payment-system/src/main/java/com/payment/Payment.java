package com.payment;

public abstract class Payment implements Payable {
    private String accountNumber;
    private String accountHolder;

    public Payment(String accountNumber, String accountHolder) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public abstract boolean validateAccount();

    @Override
    public boolean processPayment(double amount) {
        System.out.println("\nProcessing " + getPaymentMethod() + " payment...");

        if (validateAccount()) {
            System.out.println("Account validated successfully");
            System.out.println("Payment of $" + String.format("%.2f", amount) +
                    " processed via " + getPaymentMethod());
            printReceipt(amount);
            return true;
        } else {
            System.out.println("❌ Account validation failed");
            return false;
        }
    }
}