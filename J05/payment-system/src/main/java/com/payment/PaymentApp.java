package com.payment;

public class PaymentApp {
    public static void main(String[] args) {
        Payable[] payments = {
                new CreditCard("1234567812345678", "Pierre Dupont", "123", "12/25"),
                new DebitCard("9876543210987654", "Marie Laurent", "1234"),
                new PayPal("PAY123", "Luc Bernard", "luc@email.com"),
                new CryptoCurrency("CRYPTO001", "Sophie Moreau",
                        "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa", "Bitcoin")
        };

        PaymentProcessor processor = new PaymentProcessor();

        System.out.println("=== Processing Payments ===");
        processor.executePayment(payments[0], 150.00);
        processor.executePayment(payments[1], 75.50);
        processor.executePayment(payments[2], 100.00);
        processor.executePayment(payments[3], 200.00);

        System.out.println("\n=== Processing Refunds ===");
        double[] amounts = { 150.00, 75.50, 100.00, 200.00 };

        for (int i = 0; i < payments.length; i++) {
            if (payments[i] instanceof Refundable) {
                Refundable refundable = (Refundable) payments[i];
                processor.executeRefund(refundable, amounts[i]);
            } else {
                System.out.println(payments[i].getPaymentMethod() + " does not support refunds");
            }
        }

        System.out.println("\n=== Payment Report ===");
        processor.generateReport(payments);
    }
}