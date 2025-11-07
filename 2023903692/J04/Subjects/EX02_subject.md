# Exercise 2: Library Book Management 📚

**Level:** ⭐⭐ Intermediate  
**Duration:** 1 hour  
**Learning Mode:** Autonomous (use lessons, videos, AI assistance)

---

## 🧹 Clean Code Reminders

Before you start coding, remember these professional practices:

### ✅ Naming Conventions

- **Classes**: `PascalCase` (e.g., `Book`, `Library`)
- **Methods/Variables**: `camelCase` (e.g., `findBookByTitle()`, `isAvailable`)
- **Constants**: `UPPER_SNAKE_CASE` (e.g., `MAX_CAPACITY`)

### ✅ Method Size

- Keep methods **under 20 lines**
- One method = one responsibility
- If a method does multiple things, split it into smaller methods
- Example: If `displayAllBooks()` becomes too long, create `displayBookInfo(Book book)`

### ✅ File Organization

```
YourName_Exercise2/
├── Book.java        // One class per file
├── Library.java     // File name = Class name
└── Main.java
```

- Each class in its own file
- File name must match class name exactly

### ✅ Code Quality

- Use meaningful names: `foundBook` not `b`, `searchTitle` not `str`
- Validate all inputs (check for null, empty strings)
- Don't duplicate code - create helper methods
- Use your IDE's auto-format: **Ctrl+Alt+L** (IntelliJ) or **Ctrl+Shift+F** (Eclipse)

### ✅ Comments

- Good code explains itself
- Only add comments for complex business logic
- Example: `// Apply 15% discount for members` is useful
- Example: `// Loop through books` is useless

---

## 📚 Required Concepts

Before starting this exercise, you need to understand:

### ✅ From Exercise 1 (Review if needed)

- [ ] Classes and Objects
- [ ] Attributes and Methods
- [ ] Constructors
- [ ] Encapsulation
- [ ] Getters and Setters
- [ ] The `this` keyword

### ✅ New Concepts for This Exercise

- [ ] **Multiple classes working together**
- [ ] **ArrayList** (dynamic lists)
- [ ] **Object references** (storing objects in lists)
- [ ] **For loops** and **enhanced for loops**
- [ ] **Boolean methods** (methods returning true/false)
- [ ] **Object comparison** (comparing object attributes)
- [ ] **null checking**

### 📖 Where to Learn These Concepts

1. **Your course material:** Section 2, 3, and Collections introduction
2. **Video resources:** Search on Bilibili/YouTube:
   - "Java ArrayList tutorial"
   - "Java ArrayList add remove"
   - "Java for each loop"
   - "Java multiple classes example"
3. **AI assistance:** Ask questions like:
   - "How do I create an ArrayList in Java?"
   - "How do I loop through an ArrayList?"
   - "How do I find an object in a list by its property?"
   - "How do two classes interact in Java?"

---

## 🎯 Learning Objectives

By completing this exercise, you will:

- Work with multiple classes that interact
- Use ArrayList to manage collections of objects
- Implement search and filtering logic
- Practice composition (a class containing other objects)
- Write methods that work with collections

---

## 📋 Exercise Description

You need to create a library management system with two classes: `Book` and `Library`.

---

## Part 1: The `Book` Class 📖

### Required Attributes (all `private`):

1. `title` (String) - The book's title
2. `author` (String) - The book's author
3. `isbn` (String) - International Standard Book Number (unique identifier)
4. `isAvailable` (boolean) - Whether the book is available for borrowing

### Required Constructor:

- Takes `title`, `author`, and `isbn` as parameters
- Sets `isAvailable` to `true` by default
- Validates that none of the String parameters are null or empty

### Required Methods:

1. **`getTitle()`** - Returns the title

2. **`getAuthor()`** - Returns the author

3. **`getIsbn()`** - Returns the ISBN

4. **`isAvailable()`** - Returns whether the book is available

5. **`borrowBook()`**

   - If book is available: set `isAvailable` to false, print success message, return true
   - If book is not available: print error message, return false

6. **`returnBook()`**

   - If book is not available: set `isAvailable` to true, print success message
   - If book is already available: print message that book wasn't borrowed

7. **`displayInfo()`** - Print all book information in a readable format

---

## Part 2: The `Library` Class 🏛️

### Required Attributes (all `private`):

1. `name` (String) - The library's name
2. `books` (ArrayList<Book>) - A list of all books in the library

### Required Constructor:

- Takes `name` as parameter
- Initializes the `books` ArrayList as empty

### Required Methods:

1. **`getName()`** - Returns the library name

2. **`addBook(Book book)`**

   - Add the book to the library
   - Print confirmation message
   - Validate that book is not null

3. **`removeBook(String isbn)`**

   - Search for book by ISBN
   - If found: remove it and return true
   - If not found: print error message and return false

4. **`findBookByTitle(String title)`**

   - Search for a book by title (case-insensitive)
   - Return the Book object if found
   - Return null if not found

5. **`findBooksByAuthor(String author)`**

   - Return an ArrayList of all books by this author
   - Return empty list if no books found
   - Search should be case-insensitive

6. **`displayAllBooks()`**

   - Print information for all books in the library
   - If library is empty, print appropriate message

7. **`displayAvailableBooks()`**

   - Print only books that are available for borrowing
   - If no available books, print appropriate message

8. **`getTotalBooks()`** - Return the total number of books

9. **`getAvailableBooks()`** - Return the number of available books

---

## 💡 Hints and Guidance

### Hint 1: Creating an ArrayList

You need to import ArrayList and initialize it in the constructor:

```java
import java.util.ArrayList;

private ArrayList<Book> books;

// In constructor:
this.books = new ArrayList<>();
```

### Hint 2: Basic ArrayList Operations

```java
// To add an element:
myList.add(element);

// To get the size:
myList.size();

// To get an element at index i:
myList.get(i);

// To remove an element at index i:
myList.remove(i);
```

### Hint 3: Two Ways to Loop Through ArrayList

```java
// Method 1: Enhanced for loop (easier)
for (Book book : books) {
    // Access each book
}

// Method 2: With index (needed when you want to remove)
for (int i = 0; i < books.size(); i++) {
    Book book = books.get(i);
    // Access each book
}
```

### Hint 4: String Comparison

```java
// DON'T use ==
// USE .equals() or .equalsIgnoreCase()

string1.equalsIgnoreCase(string2);  // Ignores case
```

### Hint 5: Searching Pattern

To find something in a list:

1. Loop through all elements
2. Check if the element matches your criteria
3. Return the element if found
4. Return null (or empty list) if not found

### Hint 6: Removing from List

When removing, you need the index. Use a traditional for loop (not enhanced for loop).

### Hint 7: Counting Pattern

To count elements with a condition:

1. Create a counter variable = 0
2. Loop through all elements
3. If element matches condition, increment counter
4. Return counter

---

## 🧪 Testing Your Code

Create a `Main` class to test your system:

```java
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
        book1.borrowBook();  // Should fail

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
```

### Expected Output Example:

```
=== Adding Books ===
Added book: 4242 by George Croissant
Added book: Animal by George Croissant
Added book: Harry Potter by Teacher Baptiste
Added book: The Great Gatsby by Teacher Baptiste

=== All Books ===
Title: 4242
Author: George Croissant
ISBN: ISBN001
Status: Available

Title: Animal
Author: George Croissant
ISBN: ISBN002
Status: Available

[... more books ...]

=== Library Statistics ===
Total books: 4
Available books: 4

=== Borrowing Books ===
Book '4242' borrowed successfully
Book 'Animal' borrowed successfully

=== Available Books ===
Title: Harry Potte
Author: Teacher Baptiste
ISBN: ISBN003
Status: Available

[... more available books ...]

=== Trying to Borrow Again ===
Error: Book '4242' is not available

=== Returning Books ===
Book '4242' returned successfully

[... etc ...]
```

---

## ✅ Validation Checklist

Before submitting, verify that your code:

### Book Class

- [ ] All attributes are private
- [ ] Constructor validates non-null/non-empty strings
- [ ] `borrowBook()` checks availability before changing status
- [ ] `returnBook()` handles both borrowed and already-available cases
- [ ] All getters work correctly
- [ ] `displayInfo()` shows readable information

### Library Class

- [ ] `books` ArrayList is properly initialized
- [ ] `addBook()` validates non-null book
- [ ] `removeBook()` finds and removes by ISBN correctly
- [ ] `findBookByTitle()` is case-insensitive
- [ ] `findBooksByAuthor()` returns all matching books
- [ ] `findBooksByAuthor()` is case-insensitive
- [ ] `displayAllBooks()` handles empty library
- [ ] `displayAvailableBooks()` filters correctly
- [ ] Statistics methods (`getTotalBooks`, `getAvailableBooks`) return correct counts

### Clean Code

- [ ] Proper naming conventions (camelCase for methods/variables)
- [ ] No code duplication
- [ ] Meaningful variable names
- [ ] Proper indentation
- [ ] Clear and helpful messages to user

---

## 🚀 Bonus Challenges (Optional)

If you finish early, try adding these features:

### Bonus 1: Publication Year

- Add `publicationYear` (int) attribute to Book
- Add method in Library: `findBooksByYearRange(int startYear, int endYear)`

### Bonus 2: Book Categories

- Add `category` (String) attribute to Book (e.g., "Fiction", "Science", "History")
- Add method in Library: `findBooksByCategory(String category)`

### Bonus 3: Borrower Tracking

- Add `borrowerName` (String) attribute to Book
- Modify `borrowBook()` to accept borrower name
- Add method: `findBooksBorrowedBy(String borrowerName)`

### Bonus 4: Search by Partial Title

- Modify `findBookByTitle()` to find books containing the search term
- Example: searching "kill" finds "To Kill a Mockingbird"

### Bonus 5: Sort Books

- Add method: `displayBooksSortedByTitle()` - Display books in alphabetical order
- Hint: You'll need to learn about Collections.sort() or create your own sorting

### Bonus 6: Maximum Capacity

- Add `maxCapacity` attribute to Library
- Prevent adding books if library is at capacity

---

## 🔍 Common Mistakes to Avoid

### ❌ Mistake 1: Forgetting to initialize ArrayList

```java
// WRONG - books is null!
private ArrayList<Book> books;

// CORRECT - initialize in constructor
this.books = new ArrayList<>();
```

### ❌ Mistake 2: Not checking for null

Always check if a parameter is null before using it:

```java
if (book == null) {
    // Handle error
    return;
}
```

### ❌ Mistake 3: Using == for String comparison

```java
// WRONG - compares memory addresses
if (book.getTitle() == title) { }

// CORRECT - compares content
if (book.getTitle().equals(title)) { }

// EVEN BETTER - ignores case
if (book.getTitle().equalsIgnoreCase(title)) { }
```

### ❌ Mistake 4: Modifying list while iterating

You can't use enhanced for loop when removing elements. You need to use traditional for loop with index.

### ❌ Mistake 5: Not initializing result ArrayList

When creating a method that returns ArrayList, initialize it at the start:

```java
ArrayList<Book> results = new ArrayList<>();  // Do this first!
```

### ❌ Mistake 6: Missing return statement

Every code path must return a value. If no match found, return `null` or empty list.

---

## 📝 Submission Guidelines

### What to Submit:

1. `Book.java` - Your Book class
2. `Library.java` - Your Library class
3. `Main.java` - Your test file with all test cases
4. Screenshot or text file of your program output

### File Structure:

```
YourName_Exercise2/
├── Book.java
├── Library.java
└── Main.java
```

---

## 💬 Getting Help

### When You're Stuck:

1. **ArrayList issues?**

   - Search: "Java ArrayList tutorial"
   - Ask AI: "How do I add/remove/find elements in ArrayList?"

2. **Loop problems?**

   - Search: "Java for each loop ArrayList"
   - Ask AI: "How do I iterate through an ArrayList in Java?"

3. **Search not working?**

   - Check if you're using `.equals()` or `.equalsIgnoreCase()`
   - Ask AI: "How to compare strings in Java?"

4. **NullPointerException?**
   - Check if you initialized your ArrayList
   - Check if you're handling null returns from methods
   - Ask AI: "What causes NullPointerException in Java?"

### Debugging Tips:

```java
// Add print statements to see what's happening
public Book findBookByTitle(String title) {
    System.out.println("Searching for: " + title);
    System.out.println("Library has " + books.size() + " books");

    for (Book book : books) {
        System.out.println("Checking: " + book.getTitle());
        if (book.getTitle().equalsIgnoreCase(title)) {
            System.out.println("Found match!");
            return book;
        }
    }
    System.out.println("No match found");
    return null;
}
```

---

## 🎓 Learning Resources

### Key Topics to Research:

1. **Java ArrayList basics**

   - Creating an ArrayList
   - Adding elements: `add()`
   - Removing elements: `remove()`
   - Getting size: `size()`
   - Accessing elements: `get(index)`

2. **Java loops with collections**

   - Enhanced for loop (for-each)
   - Traditional for loop with index

3. **String comparison in Java**

   - `equals()` vs `==`
   - `equalsIgnoreCase()`

4. **Working with null**
   - Checking for null: `if (object == null)`
   - NullPointerException and how to avoid it

### Recommended Search Terms:

- "Java ArrayList add remove"
- "Java for each loop"
- "Java String equals vs =="
- "Java ArrayList contains"
- "Java multiple classes example"

---

**Total: ~60 minutes**

---

## 🎯 Success Criteria

Your exercise is successful if:

1. ✅ Both classes compile without errors
2. ✅ All test cases in Main run correctly
3. ✅ Books can be added, removed, and found
4. ✅ Borrowing and returning works properly
5. ✅ Search methods are case-insensitive
6. ✅ No NullPointerExceptions occur
7. ✅ Code is clean and well-organized
8. ✅ You understand how the two classes interact

---

## 🔗 Relationship Between Classes

**Understanding class composition:**

```
Library HAS-A collection of Books
   ↓
Library contains ArrayList<Book>
   ↓
Library methods call Book methods
   ↓
Example: library.displayAllBooks() calls book.displayInfo() for each book
```

This is called **composition**: one class contains instances of another class.

---

**Good luck! This exercise is more complex, but you'll learn essential skills for working with collections and multiple classes!** 🚀

**Remember: Take breaks, debug systematically, and use your resources wisely!**
