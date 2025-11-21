package com.ecommerce.order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.customer.Customer;
import com.ecommerce.customer.PremiumCustomer;
import com.ecommerce.shipping.Shippable;

public class Order {
    private String orderId;
    private Customer customer;
    private List<OrderItem> items;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private Shippable shippingMethod;

    public Order(String orderId, Customer customer, Shippable shippingMethod) {
        this.orderId = orderId;
        this.customer = customer;
        this.shippingMethod = shippingMethod;
        this.items = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Shippable getShippingMethod() {
        return shippingMethod;
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    public double calculateSubtotal() {
        return items.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
    }

    public double calculateShippingCost() {
        double totalWeight = items.stream()
                .mapToDouble(item -> item.getQuantity())
                .sum();

        if (customer instanceof PremiumCustomer) {
            PremiumCustomer premium = (PremiumCustomer) customer;
            if (premium.hasFreeShipping()) {
                return 0.0;
            }
        }

        return shippingMethod.calculateShippingCost(totalWeight);
    }

    public double calculateCustomerDiscount() {
        double subtotal = calculateSubtotal();
        return subtotal * customer.getDiscountRate();
    }

    public double calculateTotal() {
        return calculateSubtotal() - calculateCustomerDiscount() + calculateShippingCost();
    }

    public void confirmOrder() {
        if (status == OrderStatus.PENDING) {
            status = OrderStatus.CONFIRMED;
            for (OrderItem item : items) {
                item.getProduct().reduceStock(item.getQuantity());
            }
        }
    }

    public void shipOrder() {
        if (status == OrderStatus.CONFIRMED) {
            status = OrderStatus.SHIPPED;
        }
    }

    public void deliverOrder() {
        if (status == OrderStatus.SHIPPED) {
            status = OrderStatus.DELIVERED;
            int points = (int) (calculateTotal() / 10);
            customer.addLoyaltyPoints(points);
        }
    }

    public void cancelOrder() {
        if (status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED) {
            status = OrderStatus.CANCELLED;
            for (OrderItem item : items) {
                item.getProduct().updateStock(item.getQuantity());
            }
        }
    }

    public String generateInvoice() {
        StringBuilder invoice = new StringBuilder();
        invoice.append("========================================\n");
        invoice.append(String.format("INVOICE - ORDER #%s\n", orderId));
        invoice.append("========================================\n");
        invoice.append(String.format("Date: %s\n", orderDate));
        invoice.append(String.format("Customer: %s (%s)\n", customer.getName(), customer.getEmail()));
        invoice.append(String.format("Status: %s\n\n", status));

        invoice.append("Items:\n");
        for (OrderItem item : items) {
            invoice.append(item.getItemSummary()).append("\n");
        }

        invoice.append("\n");
        invoice.append(String.format("Subtotal: $%.2f\n", calculateSubtotal()));
        invoice.append(String.format("Customer Discount: -$%.2f\n", calculateCustomerDiscount()));
        invoice.append(String.format("Shipping (%s): $%.2f\n",
                shippingMethod.getShippingMethodName(), calculateShippingCost()));
        invoice.append("--------------------------------\n");
        invoice.append(String.format("TOTAL: $%.2f\n\n", calculateTotal()));

        if (status == OrderStatus.DELIVERED) {
            invoice.append(String.format("Loyalty Points Earned: %d\n", (int) (calculateTotal() / 10)));
            invoice.append(String.format("New Balance: %d points\n", customer.getLoyaltyPoints()));
        }

        return invoice.toString();
    }
}
