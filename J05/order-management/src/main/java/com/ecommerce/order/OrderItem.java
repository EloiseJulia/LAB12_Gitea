package com.ecommerce.order;

import com.ecommerce.discount.Discountable;
import com.ecommerce.product.Product;

public class OrderItem {
    private Product product;
    private int quantity;
    private Discountable discount;

    public OrderItem(Product product, int quantity) {
        this(product, quantity, null);
    }

    public OrderItem(Product product, int quantity, Discountable discount) {
        this.product = product;
        this.quantity = quantity;
        this.discount = discount;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public Discountable getDiscount() {
        return discount;
    }

    public double getSubtotal() {
        double price = product.calculatePrice();
        double itemTotal = price * quantity;

        if (discount != null) {
            itemTotal = discount.applyDiscount(itemTotal);
        }

        return itemTotal;
    }

    public String getItemSummary() {
        double price = product.calculatePrice();
        double itemTotal = getSubtotal();

        String discountInfo = "";
        if (discount != null) {
            discountInfo = String.format(" (%s)", discount.getDiscountDescription());
        }

        return String.format("  %dx %s @ $%.2f = $%.2f%s",
                quantity, product.getName(), price, itemTotal, discountInfo);
    }
}
