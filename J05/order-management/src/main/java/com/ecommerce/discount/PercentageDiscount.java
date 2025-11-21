package com.ecommerce.discount;

public class PercentageDiscount implements Discountable {
    private double discountPercentage;

    public PercentageDiscount(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    @Override
    public double applyDiscount(double originalPrice) {
        return originalPrice * (1 - discountPercentage);
    }

    @Override
    public String getDiscountDescription() {
        return String.format("%.0f%% OFF", discountPercentage * 100);
    }
}
