package com.ecommerce.customer;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PremiumCustomer extends Customer {
    private LocalDate membershipStartDate;
    private boolean freeShippingEnabled;

    public PremiumCustomer(String customerId, String name, String email, LocalDate membershipStartDate) {
        super(customerId, name, email);
        this.membershipStartDate = membershipStartDate;
        this.freeShippingEnabled = true;
    }

    @Override
    public CustomerType getCustomerType() {
        return CustomerType.PREMIUM;
    }

    public LocalDate getMembershipStartDate() {
        return membershipStartDate;
    }

    public boolean hasFreeShipping() {
        return freeShippingEnabled;
    }

    @Override
    public double getDiscountRate() {
        long yearsAsMember = ChronoUnit.YEARS.between(membershipStartDate, LocalDate.now());

        if (yearsAsMember < 1) {
            return 0.05;
        } else if (yearsAsMember <= 2) {
            return 0.10;
        } else {
            return 0.15;
        }
    }

    @Override
    public String getCustomerInfo() {
        long yearsAsMember = ChronoUnit.YEARS.between(membershipStartDate, LocalDate.now());
        return String.format(
                "[%s] %s (%s)%n  Email: %s%n  Member for: %d years%n  Loyalty Points: %d%n  Discount Rate: %.0f%%%n  Free Shipping: %s",
                getCustomerId(), getName(), getCustomerType(), getEmail(), yearsAsMember,
                getLoyaltyPoints(), getDiscountRate() * 100,
                freeShippingEnabled ? "Enabled" : "Disabled");
    }

}
