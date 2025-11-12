package com.ecommerce;

import com.ecommerce.product.*;
import com.ecommerce.customer.*;
import com.ecommerce.discount.*;
import com.ecommerce.shipping.*;
import com.ecommerce.order.*;
import java.time.LocalDate;

public class ECommerceApp {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("E-COMMERCE ORDER MANAGEMENT SYSTEM");
        System.out.println("========================================\n");

        System.out.println("--- PRODUCT CATALOG ---");
        Electronics laptop = new Electronics("E001", "Gaming Laptop", 1200.00, 10, 24, "ASUS");
        Electronics phone = new Electronics("E002", "Smartphone", 800.00, 15, 12, "Samsung");
        Clothing tshirt = new Clothing("C001", "Cotton T-Shirt", 25.00, 50, "L", "Cotton");
        Clothing jacket = new Clothing("C002", "Winter Jacket", 120.00, 20, "M", "Polyester");
        Food apple = new Food("F001", "Organic Apples", 5.00, 100,
                LocalDate.now().plusDays(10), false);
        Food bread = new Food("F002", "Fresh Bread", 3.50, 50,
                LocalDate.now().plusDays(2), true);

        System.out.println(laptop.getProductInfo() + "\n");
        System.out.println(phone.getProductInfo() + "\n");
        System.out.println(tshirt.getProductInfo() + "\n");
        System.out.println(jacket.getProductInfo() + "\n");
        System.out.println(apple.getProductInfo() + "\n");
        System.out.println(bread.getProductInfo() + "\n");

        System.out.println("--- CUSTOMER INFORMATION ---");
        Customer regularCustomer = new Customer("C001", "Antoine Dubois", "antoine@email.com");
        PremiumCustomer premiumCustomer = new PremiumCustomer("P001", "Camille Martin",
                "camille@email.com", LocalDate.now().minusYears(2));

        System.out.println(regularCustomer.getCustomerInfo() + "\n");
        System.out.println(premiumCustomer.getCustomerInfo() + "\n");

        Discountable percentOff = new PercentageDiscount(0.20);
        Discountable bogoOff = new BuyOneGetOneDiscount("C001");

        System.out.println("========================================");
        System.out.println("CREATING ORDER #ORD001 (Regular Customer)");
        System.out.println("========================================");

        Order order1 = new Order("ORD001", regularCustomer, ShippingMethod.STANDARD);
        System.out.println("Customer: " + regularCustomer.getName());
        System.out.println("Shipping: " + ShippingMethod.STANDARD.getShippingMethodName() +
                " (" + ShippingMethod.STANDARD.getEstimatedDeliveryDays() + " days)");

        System.out.println("\nAdding Items:");
        order1.addItem(new OrderItem(laptop, 1));
        order1.addItem(new OrderItem(tshirt, 2, percentOff));

        for (OrderItem item : order1.getItems()) {
            System.out.println(item.getItemSummary());
        }

        System.out.println("\nOrder Summary:");
        System.out.println(String.format("  Subtotal: $%.2f", order1.calculateSubtotal()));
        System.out.println(String.format("  Customer Discount: $%.2f", order1.calculateCustomerDiscount()));
        System.out.println(String.format("  Shipping Cost: $%.2f", order1.calculateShippingCost()));
        System.out.println("  ---------------------------------");
        System.out.println(String.format("  TOTAL: $%.2f", order1.calculateTotal()));

        System.out.println("\nConfirming order...");
        order1.confirmOrder();
        System.out.println("  ✓ Order confirmed");
        System.out.println("  ✓ Stock updated");

        System.out.println("\n========================================");
        System.out.println("CREATING ORDER #ORD002 (Premium Customer)");
        System.out.println("========================================");

        Order order2 = new Order("ORD002", premiumCustomer, ShippingMethod.EXPRESS);
        System.out.println("Customer: " + premiumCustomer.getName());
        System.out.println("Shipping: " + ShippingMethod.EXPRESS.getShippingMethodName() +
                " (" + ShippingMethod.EXPRESS.getEstimatedDeliveryDays() + " days)");

        System.out.println("\nAdding Items:");
        order2.addItem(new OrderItem(phone, 1));
        order2.addItem(new OrderItem(jacket, 1));
        order2.addItem(new OrderItem(bread, 3));

        for (OrderItem item : order2.getItems()) {
            System.out.println(item.getItemSummary());
        }

        System.out.println("\nOrder Summary:");
        System.out.println(String.format("  Subtotal: $%.2f", order2.calculateSubtotal()));
        System.out.println(String.format("  Customer Discount (%.0f%%): -$%.2f",
                premiumCustomer.getDiscountRate() * 100, order2.calculateCustomerDiscount()));
        System.out.println(String.format("  Shipping Cost: $%.2f (FREE for Premium)", order2.calculateShippingCost()));
        System.out.println("  ---------------------------------");
        System.out.println(String.format("  TOTAL: $%.2f", order2.calculateTotal()));

        System.out.println("\nConfirming order...");
        order2.confirmOrder();
        System.out.println("  ✓ Order confirmed");
        System.out.println("  ✓ Stock updated");

        System.out.println("\n========================================");
        System.out.println("SHIPPING ORDERS");
        System.out.println("========================================");

        order1.shipOrder();
        System.out.println("✓ Order ORD001 shipped (Status: " + order1.getStatus() + ")");

        order2.shipOrder();
        System.out.println("✓ Order ORD002 shipped (Status: " + order2.getStatus() + ")");

        System.out.println("\n========================================");
        System.out.println("DELIVERING ORDERS");
        System.out.println("========================================");

        order1.deliverOrder();
        System.out.println("✓ Order ORD001 delivered");
        System.out.println("  Loyalty points earned: " + (int) (order1.calculateTotal() / 10));

        order2.deliverOrder();
        System.out.println("✓ Order ORD002 delivered");
        System.out.println("  Loyalty points earned: " + (int) (order2.calculateTotal() / 10));

        System.out.println("\n========================================");
        System.out.println("FINAL STOCK LEVELS");
        System.out.println("========================================");

        System.out.println("Gaming Laptop: " + laptop.getStockQuantity() + " units remaining");
        System.out.println("Smartphone: " + phone.getStockQuantity() + " units remaining");
        System.out.println("Cotton T-Shirt: " + tshirt.getStockQuantity() + " units remaining");
        System.out.println("Winter Jacket: " + jacket.getStockQuantity() + " units remaining");
        System.out.println("Fresh Bread: " + bread.getStockQuantity() + " units remaining");

        System.out.println("\n" + order1.generateInvoice());
        System.out.println(order2.generateInvoice());
    }
}