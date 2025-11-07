package com.student;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Library library = new Library("City Central Library");

        Book book1 = new Book("1984", "George Orwell", "ISBN001");
        Book book2 = new Book("Animal Farm", "George Orwell", "ISBN002");
        Book book3 = new Book("To Kill a Mockingbird", "Harper Lee", "ISBN003");
        Book book4 = new Book("The Great Gatsby", "F. Scott Fitzgerald", "ISBN004");

        System.out.println("=== Adding Books ===");
        library.addBook(book1);
        library.addBook(book2);
        library.addBook(book3);
        library.addBook(book4);

        System.out.println("\n=== All Books ===");
        library.displayAllBooks();

        System.out.println("=== Library Statistics ===");
        System.out.println("Total books: " + library.getTotalBooks());
        System.out.println("Available books: " + library.getAvailableBooks());

        System.out.println("\n=== Borrowing Books ===");
        book1.borrowBook();
        book2.borrowBook();

        System.out.println("\n=== Available Books ===");
        library.displayAvailableBooks();

        System.out.println("\n=== Trying to Borrow Again ===");
        book1.borrowBook();

        System.out.println("\n=== Returning Books ===");
        book1.returnBook();

        System.out.println("\n=== Finding Book by Title ===");
        Book found = library.findBookByTitle("1984");
        if (found != null) {
            found.displayInfo();
            System.out.println();
        } else {
            System.out.println("Book not found.");
        }

        System.out.println("=== Finding Books by George Orwell ===");
        ArrayList<Book> orwellBooks = new ArrayList<>(library.findBooksByAuthor("George Orwell"));
        System.out.println("Found " + orwellBooks.size() + " books by George Orwell");
        for (Book book : orwellBooks) {
            System.out.println("- " + book.getTitle());
        }

        System.out.println("\n=== Removing a Book ===");
        boolean removed = library.removeBook("ISBN004");
        System.out.println("Book removed: " + removed);
        System.out.println("Total books now: " + library.getTotalBooks());

        System.out.println("\n=== Finding Non-Existent Book ===");
        Book notFound = library.findBookByTitle("Non Existent Book");
        System.out.println("Book found: " + (notFound != null));
    }
}

