package com.example;

public class Book {
    String title;
    String author;
    String isnb;
    boolean isAvailable;

    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isnb = isbn;
        this.isAvailable = true;
    }

    public String getTitle() {
        return this.title;
    }

    public String getAuthor() {
        return this.author;
    }

    public String getIsnb() {
        return this.isnb;
    }

    public boolean isAvailable() {
        return this.isAvailable;
    }

    public boolean borrowBook() {
        if (isAvailable()) {
            this.isAvailable = false;
            System.out.println("Book '" + this.title + "' borrowed successfully");
            return true;
        } else {
            System.out.println("Error: Book '" + this.title + "' is not available");
            return false;
        }
    }

    public void returnBook() {
        if (!this.isAvailable) {
            this.isAvailable = true;
            System.out.println("Book '" + this.title + "' returned successfully");
        } else {
            System.out.println("Book '" + this.title + "' wasn't borrowed");
        }
    }

    public void displayInfo() {

    }
}
