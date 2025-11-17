package com.finance.models;

import java.util.Objects;

public class Customer {
    private final String customerId;
    private final String name;
    private final String email;
    private final String city;
    private final boolean vipStatus;

    public Customer(String customerId, String name, String email, String city, boolean vipStatus) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.city = city;
        this.vipStatus = vipStatus;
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

    public String getCity() {
        return city;
    }

    public boolean isVipStatus() {
        return vipStatus;
    }

    @Override
    public String toString() {
        return String.format("Customer{customerId='%s', name='%s', email='%s', city='%s', vipStatus=%s}",
                customerId, name, email, city, vipStatus);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Customer customer = (Customer) o;
        return Objects.equals(customerId, customer.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }
}