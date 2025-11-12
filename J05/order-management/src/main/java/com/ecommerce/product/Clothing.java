package com.ecommerce.product;

public class Clothing extends Product {
    private String size;
    private String material;

    public Clothing(String productId, String name, double basePrice, int stockQuantity,
            String size, String material) {
        super(productId, name, basePrice, stockQuantity);
        this.size = size;
        this.material = material;
    }

    public String getSize() {
        return size;
    }

    public String getMaterial() {
        return material;
    }

    @Override
    public double calculatePrice() {
        int currentMonth = java.time.LocalDate.now().getMonthValue();
        boolean isWinter = (currentMonth >= 11 || currentMonth <= 2);
        return isWinter ? basePrice * 1.10 : basePrice;
    }

    @Override
    public boolean isEligibleForDiscount() {
        return true;
    }

    @Override
    public String getCategory() {
        return "Clothing";
    }

    @Override
    public String getProductInfo() {
        return super.getProductInfo() + String.format("%n  Size: %s | Material: %s", size, material);
    }
}
