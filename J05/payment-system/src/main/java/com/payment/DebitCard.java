package com.payment;

public class DebitCard extends Payment implements Refundable {
    private String pin;

    public DebitCard(String accountNumber, String accountHolder, String pin) {
        super(accountNumber, accountHolder);
        this.pin = pin;
    }

    public String getPin() {
        return pin;
    }

    @Override
    public boolean validateAccount() {
        return pin.length() == 4;
    }

    @Override
    public String getPaymentMethod() {
        return "Debit Card";
    }

    @Override
    public boolean processRefund(double amount) {
        System.out.println("Refund processed successfully");
        return true;
    }

    @Override
    public double getRefundFee() {
        return 0.0;
    }

    @Override
    public void printReceipt(double amount) {
        super.printReceipt(amount);
        System.out.println("  Account: ****" + getAccountNumber().substring(getAccountNumber().length() - 4));
    }
}