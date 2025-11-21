package com.ecommerce.shipping;

public enum ShippingMethod implements Shippable {
    STANDARD(5.99, 5),
    EXPRESS(12.99, 2),
    OVERNIGHT(24.99, 1);

    private final double baseCost;
    private final int deliveryDays;

    ShippingMethod(double baseCost, int deliveryDays) {
        this.baseCost = baseCost;
        this.deliveryDays = deliveryDays;
    }

    @Override
    public double calculateShippingCost(double orderWeight) {
        double additionalCost = 0;
        if (orderWeight > 5) {
            additionalCost = (orderWeight - 5) * 0.50;
        }
        return baseCost + additionalCost;
    }

    @Override
    public int getEstimatedDeliveryDays() {
        return deliveryDays;
    }

    @Override
    public String getShippingMethodName() {
        return name();
    }
}