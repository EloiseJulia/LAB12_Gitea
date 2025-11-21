package com.ecommerce.discount;

public class BuyOneGetOneDiscount implements Discountable {
    private String applicableProductId;

    public BuyOneGetOneDiscount(String applicableProductId) {
        this.applicableProductId = applicableProductId;
    }

    public String getApplicableProductId() {
        return applicableProductId;
    }

    @Override
    public double applyDiscount(double originalPrice) {
        return originalPrice * 0.5;
    }

    @Override
    public String getDiscountDescription() {
        return "Buy One Get One 50% OFF";
    }
}
