package com.payment;

public class PayPal extends Payment {
    private String email;

    public PayPal(String accountNumber, String accountHolder, String email) {
        super(accountNumber, accountHolder);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean validateAccount() {
        return email.contains("@") && email.contains(".");
    }

    @Override
    public String getPaymentMethod() {
        return "PayPal";
    }

    @Override
    public void printReceipt(double amount) {
        super.printReceipt(amount);
        System.out.println("  Email: " + email);
    }
}