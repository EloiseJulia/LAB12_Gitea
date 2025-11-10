package com.example;

import java.util.ArrayList;

public class Library {
    private String name;
    private ArrayList<Book> books;

    public Library(String name) {
        this.name = name;
        this.books = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void addBook(Book book) {
        if (book == null) {
            System.out.println("Error: Cannot add null book to library");
            return;
        }
        books.add(book);
        System.out.println("Added book: " + book.getTitle() + " by " + book.getAuthor());
    }

    public boolean removeBook(String isbn) {
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getIsbn().equals(isbn)) {
                books.remove(i);
                System.out.println("Removed book with ISBN: " + isbn);
                return true;
            }
        }
        System.out.println("Error: Book with ISBN " + isbn + " not found");
        return false;
    }

    public Book findBookByTitle(String title) {
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title)) {
                return book;
            }
        }
        return null;
    }

    public ArrayList<Book> findBooksByAuthor(String author) {
        ArrayList<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(author)) {
                result.add(book);
            }
        }
        return result;
    }

    public void displayAllBooks() {
        if (books.isEmpty()) {
            System.out.println("The library has no books.");
            return;
        }

        for (Book book : books) {
            book.displayInfo();
        }
    }

    public void displayAvailableBooks() {
        boolean hasAvailable = false;

        for (Book book : books) {
            if (book.isAvailable()) {
                book.displayInfo();
                hasAvailable = true;
            }
        }

        if (!hasAvailable) {
            System.out.println("No available books in the library.");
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
