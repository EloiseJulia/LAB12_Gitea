package com.ecommerce.product;

public abstract class Product {
    protected String productId;
    protected String name;
    protected double basePrice;
    protected int stockQuantity;

    public Product(String productId, String name, double basePrice, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.basePrice = basePrice;
        this.stockQuantity = stockQuantity;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public abstract double calculatePrice();

    public abstract boolean isEligibleForDiscount();

    public abstract String getCategory();

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public void updateStock(int quantity) {
        stockQuantity += quantity;
    }

    public void reduceStock(int quantity) {
        stockQuantity -= quantity;
    }

    public String getProductInfo() {
        return String.format("[%s] %s - $%.2f (%s)%n  Stock: %d units%n  Discount Eligible: %s",
                productId, name, calculatePrice(), getCategory(), stockQuantity,
                isEligibleForDiscount() ? "Yes" : "No");
    }
}