package com.ecommerce.shipping;

public interface Shippable {
    double calculateShippingCost(double orderWeight);

    int getEstimatedDeliveryDays();

    String getShippingMethodName();
}