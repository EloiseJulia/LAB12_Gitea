package com.payment;

public interface Payable {
    boolean processPayment(double amount);

    String getPaymentMethod();

    default void printReceipt(double amount) {
        System.out.println("Receipt:");
        System.out.println("  Method: " + getPaymentMethod());
        System.out.println("  Amount: $" + String.format("%.2f", amount));
        System.out.println("  Date: " + java.time.LocalDate.now());
    }
}