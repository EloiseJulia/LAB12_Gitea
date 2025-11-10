package com.library;

public abstract class LibraryItem {
    private String title;
    private String itemId;
    private boolean isAvailable;

    public LibraryItem(String title, String itemId) {
        this.title = title;
        this.itemId = itemId;
        this.isAvailable = true;
    }

    public String getTitle() {
        return title;
    }

    public String getItemId() {
        return itemId;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public abstract String getItemType();

    public abstract double calculateLateFee(int daysLate);

    public void checkOut() {
        if (isAvailable) {
            isAvailable = false;
            System.out.println(title + " has been checked out.");
        } else {
            System.out.println(title + " is already checked out.");
        }
    }

    public void returnItem() {
        if (!isAvailable) {
            isAvailable = true;
            System.out.println(title + " has been returned.");
        } else {
            System.out.println(title + " is already available.");
        }
    }

    public void displayInfo() {
        System.out.println("Type: " + getItemType());
        System.out.println("Title: " + title);
        System.out.println("ID: " + itemId);
        System.out.println("Status: " + (isAvailable ? "Available" : "Checked Out"));
    }
}
