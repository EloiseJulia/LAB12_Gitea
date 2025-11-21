package com.ecommerce.product;

public class Electronics extends Product {
    private int warrantyMonths;
    private String brand;

    public Electronics(String productId, String name, double basePrice, int stockQuantity,
            int warrantyMonths, String brand) {
        super(productId, name, basePrice, stockQuantity);
        this.warrantyMonths = warrantyMonths;
        this.brand = brand;
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }

    public String getBrand() {
        return brand;
    }

    @Override
    public double calculatePrice() {
        return basePrice * 1.10;
    }

    @Override
    public boolean isEligibleForDiscount() {
        return basePrice > 100;
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }

    @Override
    public String getProductInfo() {
        return super.getProductInfo() +
                String.format("%n  Brand: %s | Warranty: %d months", brand, warrantyMonths);
    }
}
