package com.student;

public class Book {
    private final String title;
    private final String author;
    private final String isbn;
    private boolean isAvailable;

    public Book(String title, String author, String isbn) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty.");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be null or empty.");
        }
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be null or empty.");
        }
        this.title = title.trim();
        this.author = author.trim();
        this.isbn = isbn.trim();
        this.isAvailable = true;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public boolean borrowBook() {
        if (!isAvailable) {
            System.out.printf("Error: Book '%s' is not available.%n", title);
            return false;
        }
        isAvailable = false;
        System.out.printf("Book '%s' borrowed successfully.%n", title);
        return true;
    }

    public void returnBook() {
        if (isAvailable) {
            System.out.printf("Book '%s' was not borrowed.%n", title);
            return;
        }
        isAvailable = true;
        System.out.printf("Book '%s' returned successfully.%n", title);
    }

    public void displayInfo() {
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("ISBN: " + isbn);
        System.out.println("Status: " + (isAvailable ? "Available" : "Borrowed"));
    }
}

