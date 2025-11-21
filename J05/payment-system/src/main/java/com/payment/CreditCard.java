package com.payment;

public class CreditCard extends Payment implements Refundable {
    private String cvv;
    private String expirationDate;

    public CreditCard(String accountNumber, String accountHolder, String cvv, String expirationDate) {
        super(accountNumber, accountHolder);
        this.cvv = cvv;
        this.expirationDate = expirationDate;
    }

    public String getCvv() {
        return cvv;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    @Override
    public boolean validateAccount() {
        int currentYear = java.time.Year.now().getValue() % 100;
        int expYear = Integer.parseInt(expirationDate.substring(3));
        return expYear >= currentYear;
    }

    @Override
    public String getPaymentMethod() {
        return "Credit Card";
    }

    @Override
    public boolean processRefund(double amount) {
        System.out.println("Refund processed successfully");
        return true;
    }

    @Override
    public double getRefundFee() {
        return 0.02;
    }

    @Override
    public void printReceipt(double amount) {
        super.printReceipt(amount);
        System.out.println("  Card: **** **** **** " + getAccountNumber().substring(getAccountNumber().length() - 4));
    }
}