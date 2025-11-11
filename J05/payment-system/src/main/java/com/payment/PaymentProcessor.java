package com.payment;

import java.util.HashMap;
import java.util.Map;

public class PaymentProcessor {

    public void executePayment(Payable payment, double amount) {
        payment.processPayment(amount);
    }

    public void executeRefund(Refundable payment, double amount) {
        System.out.println("\n=== Processing Refund ===");
        double fee = payment.getRefundFee();
        double feeAmount = amount * fee;
        double netRefund = amount - feeAmount;

        System.out.println("Original amount: $" + String.format("%.2f", amount));
        System.out.println("Refund fee: " + (fee * 100) + "%");
        System.out.println("Fee amount: $" + String.format("%.2f", feeAmount));
        System.out.println("Net refund: $" + String.format("%.2f", netRefund));

        payment.processRefund(netRefund);
    }

    public void generateReport(Payable[] payments) {
        Map<String, Integer> paymentCounts = new HashMap<>();

        for (Payable payment : payments) {
            String method = payment.getPaymentMethod();
            paymentCounts.put(method, paymentCounts.getOrDefault(method, 0) + 1);
        }

        System.out.println("Total Payments: " + payments.length);
        for (Map.Entry<String, Integer> entry : paymentCounts.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
        }
    }
}