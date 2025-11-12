package com.ecommerce.product;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Food extends Product {
    private LocalDate expirationDate;
    private boolean isPerishable;

    public Food(String productId, String name, double basePrice, int stockQuantity,
            LocalDate expirationDate, boolean isPerishable) {
        super(productId, name, basePrice, stockQuantity);
        this.expirationDate = expirationDate;
        this.isPerishable = isPerishable;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public boolean isPerishable() {
        return isPerishable;
    }

    @Override
    public double calculatePrice() {
        long daysUntilExpiration = java.time.temporal.ChronoUnit.DAYS.between(
                java.time.LocalDate.now(), expirationDate);

        if (daysUntilExpiration < 0) {
            return 0.0;
        }

        if (daysUntilExpiration <= 3 && daysUntilExpiration >= 0) {
            return basePrice * 0.50;
        }
        return basePrice;
    }

    @Override
    public boolean isEligibleForDiscount() {
        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        return daysUntilExpiration > 7;
    }

    @Override
    public String getCategory() {
        return "Food";
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    @Override
    public String getProductInfo() {
        String info = super.getProductInfo();
        String discountInfo = "";

        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        if (daysUntilExpiration <= 3 && daysUntilExpiration >= 0) {
            discountInfo = String.format("%n  50%% freshness discount applied! (Expires in %d days)",
                    daysUntilExpiration);
        }

        return info + String.format("[%s] %s - $%.2f (%s)%n  Expires: %s | Perishable: %s%n  Stock: %d units%s",
                productId, name, calculatePrice(), getCategory(), expirationDate,
                isPerishable ? "Yes" : "No", stockQuantity, discountInfo);
    }
}
