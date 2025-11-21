package com.ecommerce.discount;

public interface Discountable {
    double applyDiscount(double originalPrice);

    String getDiscountDescription();
}