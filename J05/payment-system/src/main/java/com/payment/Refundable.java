package com.payment;

public interface Refundable {
    boolean processRefund(double amount);

    double getRefundFee();
}