package com.example;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        // Create a library
        Library library = new Library("City Central Library");

        // Create some books
        Book book1 = new Book("1984", "George Orwell", "ISBN001");
        Book book2 = new Book("Animal Farm", "George Orwell", "ISBN002");
        Book book3 = new Book("To Kill a Mockingbird", "Harper Lee", "ISBN003");
        Book book4 = new Book("The Great Gatsby", "F. Scott Fitzgerald", "ISBN004");

        // Test 1: Add books to library
        System.out.println("=== Adding Books ===");
        library.addBook(book1);
        library.addBook(book2);
        library.addBook(book3);
        library.addBook(book4);

        // Test 2: Display all books
        System.out.println("\n=== All Books ===");
        library.displayAllBooks();

        // Test 3: Display stats
        System.out.println("\n=== Library Statistics ===");
        System.out.println("Total books: " + library.getTotalBooks());
        System.out.println("Available books: " + library.getAvailableBooks());

        // Test 4: Borrow a book
        System.out.println("\n=== Borrowing Books ===");
        book1.borrowBook();
        book2.borrowBook();

        // Test 5: Display available books
        System.out.println("\n=== Available Books ===");
        library.displayAvailableBooks();

        // Test 6: Try to borrow already borrowed book
        System.out.println("\n=== Trying to Borrow Again ===");
        book1.borrowBook(); // Should fail

        // Test 7: Return a book
        System.out.println("\n=== Returning Books ===");
        book1.returnBook();

        // Test 8: Find book by title
        System.out.println("\n=== Finding Book by Title ===");
        Book found = library.findBookByTitle("1984");
        if (found != null) {
            found.displayInfo();
        }

        // Test 9: Find books by author
        System.out.println("\n=== Finding Books by George Orwell ===");
        ArrayList<Book> orwellBooks = library.findBooksByAuthor("George Orwell");
        System.out.println("Found " + orwellBooks.size() + " books by George Orwell");
        for (Book book : orwellBooks) {
            System.out.println("- " + book.getTitle());
        }

        // Test 10: Remove a book
        System.out.println("\n=== Removing a Book ===");
        boolean removed = library.removeBook("ISBN004");
        System.out.println("Book removed: " + removed);
        System.out.println("Total books now: " + library.getTotalBooks());

        // Test 11: Try to find non-existent book
        System.out.println("\n=== Finding Non-Existent Book ===");
        Book notFound = library.findBookByTitle("Non Existent Book");
        System.out.println("Book found: " + (notFound != null));
    }
}
