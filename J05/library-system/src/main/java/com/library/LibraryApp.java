package com.library;

public class LibraryApp {
    public static void main(String[] args) {
        LibraryItem[] items = new LibraryItem[4];
        items[0] = new Book("Le Petit Prince", "B001", "Antoine de Saint-Exupéry");
        items[1] = new Book("Les Misérables", "B002", "Victor Hugo");
        items[2] = new Magazine("National Geographic", "M001", 245);
        items[3] = new Magazine("Time Magazine", "M002", 52);

        System.out.println("=== Library Inventory ===");
        for (LibraryItem item : items) {
            item.displayInfo();
            System.out.println();
        }

        System.out.println("=== Checking Out Items ===");
        items[0].checkOut();
        items[2].checkOut();
        System.out.println();

        System.out.println("=== Late Fee Calculation (5 days late) ===");
        int daysLate = 5;
        for (LibraryItem item : items) {
            double fee = item.calculateLateFee(daysLate);
            System.out.printf("%s late fee: $%.2f%n", item.getTitle(), fee);
        }
        System.out.println();

        System.out.println("=== Returning Items ===");
        items[0].returnItem();
        items[2].returnItem();
    }
}