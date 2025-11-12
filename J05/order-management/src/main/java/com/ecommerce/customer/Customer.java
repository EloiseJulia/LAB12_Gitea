package com.ecommerce.customer;

public class Customer {
    private String customerId;
    private String name;
    private String email;
    private CustomerType customerType;
    private int loyaltyPoints;

    public Customer(String customerId, String name, String email) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.customerType = CustomerType.REGULAR;
        this.loyaltyPoints = 0;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        this.loyaltyPoints += points;
    }

    public boolean redeemLoyaltyPoints(int points) {
        if (points <= loyaltyPoints) {
            this.loyaltyPoints -= points;
            return true;
        }
        return false;
    }

    public double getDiscountRate() {
        return 0.0;
    }

    public String getCustomerInfo() {
        return String.format("[%s] %s (%s)%n  Email: %s%n  Loyalty Points: %d%n  Discount Rate: %.0f%%",
                customerId, name, customerType, email, loyaltyPoints, getDiscountRate() * 100);
    }
}
