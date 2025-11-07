package com.student;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final String name;
    private final List<Book> books;

    public Library(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Library name cannot be null or empty.");
        }
        this.name = name.trim();
        this.books = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void addBook(Book book) {
        if (book == null) {
            System.out.println("Error: Cannot add a null book to the library.");
            return;
        }
        books.add(book);
        System.out.printf("Added book: %s by %s%n", book.getTitle(), book.getAuthor());
    }

    public boolean removeBook(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            System.out.println("Error: ISBN cannot be null or empty.");
            return false;
        }
        String trimmedIsbn = isbn.trim();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getIsbn().equalsIgnoreCase(trimmedIsbn)) {
                books.remove(i);
                System.out.printf("Removed book with ISBN %s%n", trimmedIsbn);
                return true;
            }
        }
        System.out.printf("Error: No book found with ISBN %s%n", trimmedIsbn);
        return false;
    }

    public Book findBookByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return null;
        }
        String target = title.trim();
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(target)) {
                return book;
            }
        }
        return null;
    }

    public List<Book> findBooksByAuthor(String author) {
        List<Book> matches = new ArrayList<>();
        if (author == null || author.trim().isEmpty()) {
            return matches;
        }
        String target = author.trim();
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(target)) {
                matches.add(book);
            }
        }
        return matches;
    }

    public void displayAllBooks() {
        if (books.isEmpty()) {
            System.out.println("The library has no books yet.");
            return;
        }
        for (Book book : books) {
            book.displayInfo();
            System.out.println();
        }
    }

    public void displayAvailableBooks() {
        boolean hasAvailable = false;
        for (Book book : books) {
            if (book.isAvailable()) {
                book.displayInfo();
                System.out.println();
                hasAvailable = true;
            }
        }
        if (!hasAvailable) {
            System.out.println("No books are currently available.");
        }
    }

    public int getTotalBooks() {
        return books.size();
    }

    public int getAvailableBooks() {
        int count = 0;
        for (Book book : books) {
            if (book.isAvailable()) {
                count++;
            }
        }
        return count;
    }
}

