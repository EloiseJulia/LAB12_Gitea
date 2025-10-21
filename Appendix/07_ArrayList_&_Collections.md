# Introduction to Java - Part 7

## ArrayList and Collections

---

## What is ArrayList?

**ArrayList** is a **dynamic-size collection** that can grow and shrink.

### Array vs ArrayList

| Feature | Array                 | ArrayList                                     |
| ------- | --------------------- | --------------------------------------------- |
| Size    | Fixed                 | Dynamic (grows/shrinks)                       |
| Syntax  | `int[] arr = {1,2,3}` | `ArrayList<Integer> list = new ArrayList<>()` |
| Access  | `arr[0]`              | `list.get(0)`                                 |
| Modify  | `arr[0] = 5`          | `list.set(0, 5)`                              |
| Add     | Cannot                | `list.add(5)`                                 |
| Remove  | Cannot                | `list.remove(0)`                              |
| Length  | `arr.length`          | `list.size()`                                 |

---

## Creating ArrayList

```java
import java.util.ArrayList;

// Create empty ArrayList
ArrayList<String> names = new ArrayList<>();

// Create with initial capacity
ArrayList<Integer> numbers = new ArrayList<>(100);

// Create from array
String[] array = {"Alice", "Bob"};
ArrayList<String> list = new ArrayList<>(Arrays.asList(array));
```

**Note:** `<String>` is a **type parameter** (generic) - specifies element type

---

## Basic ArrayList Operations

### Adding Elements

```java
ArrayList<String> fruits = new ArrayList<>();

// Add to end
fruits.add("apple");
fruits.add("banana");
fruits.add("cherry");
// ["apple", "banana", "cherry"]

// Insert at position
fruits.add(1, "blueberry");
// ["apple", "blueberry", "banana", "cherry"]
```

### Accessing Elements

```java
ArrayList<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");

// Get element (use .get(), not [])
String first = fruits.get(0);  // "apple"
String last = fruits.get(fruits.size() - 1);  // "banana"
```

### Modifying Elements

```java
ArrayList<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");

// Replace element
fruits.set(0, "apricot");
// ["apricot", "banana"]
```

### Removing Elements

```java
ArrayList<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");
fruits.add("cherry");

// Remove by index
fruits.remove(1);  // Removes "banana"
// ["apple", "cherry"]

// Remove by value
fruits.remove("apple");  // Removes "apple"
// ["cherry"]

// Clear all
fruits.clear();  // []
```

### Size and Checking

```java
ArrayList<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");

// Size
int size = fruits.size();  // 2 (method, not property!)

// Check if empty
boolean empty = fruits.isEmpty();  // false

// Check if contains
boolean hasApple = fruits.contains("apple");  // true
```

---

## Wrapper Classes

**ArrayList cannot store primitives directly - must use wrapper classes!**

### Primitive to Wrapper

```java
// WRONG!
// ArrayList<int> numbers = new ArrayList<>();  // ERROR!

// CORRECT - use wrapper class
ArrayList<Integer> numbers = new ArrayList<>();
ArrayList<Double> decimals = new ArrayList<>();
ArrayList<Boolean> flags = new ArrayList<>();
ArrayList<Character> letters = new ArrayList<>();
```

### Wrapper Class Table

| Primitive | Wrapper Class |
| --------- | ------------- |
| `int`     | `Integer`     |
| `double`  | `Double`      |
| `boolean` | `Boolean`     |
| `char`    | `Character`   |
| `long`    | `Long`        |
| `float`   | `Float`       |
| `byte`    | `Byte`        |
| `short`   | `Short`       |

### Autoboxing and Unboxing

```java
ArrayList<Integer> numbers = new ArrayList<>();

// Autoboxing: int → Integer (automatic)
numbers.add(5);

// Unboxing: Integer → int (automatic)
int value = numbers.get(0);
```

---

## Iterating Through ArrayList

### Traditional For Loop

```java
ArrayList<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");
fruits.add("cherry");

for (int i = 0; i < fruits.size(); i++) {
    System.out.println(fruits.get(i));
}
```

### Enhanced For Loop (For-Each)

```java
for (String fruit : fruits) {
    System.out.println(fruit);
}
```

### While Loop

```java
int i = 0;
while (i < fruits.size()) {
    System.out.println(fruits.get(i));
    i++;
}
```

---

## Common ArrayList Methods

### Finding Elements

```java
ArrayList<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");
fruits.add("cherry");

// Find index of element
int index = fruits.indexOf("banana");     // 1
int notFound = fruits.indexOf("grape");   // -1

// Find last occurrence
fruits.add("apple");
int lastIndex = fruits.lastIndexOf("apple");  // 3
```

### Sublist

```java
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(1);
numbers.add(2);
numbers.add(3);
numbers.add(4);
numbers.add(5);

// Get sublist (fromIndex inclusive, toIndex exclusive)
ArrayList<Integer> sublist = new ArrayList<>(numbers.subList(1, 4));
// [2, 3, 4]
```

### Converting ArrayList

```java
ArrayList<String> list = new ArrayList<>();
list.add("apple");
list.add("banana");

// To array
String[] array = list.toArray(new String[0]);

// To string (not pretty)
String str = list.toString();  // "[apple, banana]"
```

---

## ArrayList with Custom Objects

```java
// Define a class
class Student {
    String name;
    int age;

    public Student(String name, int age) {
        this.name = name;
        this.age = age;
    }
}

// Create ArrayList of Students
ArrayList<Student> students = new ArrayList<>();

// Add students
students.add(new Student("Alice", 20));
students.add(new Student("Bob", 22));

// Access student
Student first = students.get(0);
System.out.println(first.name);  // "Alice"

// Iterate
for (Student student : students) {
    System.out.println(student.name + " - " + student.age);
}
```

---

## Common ArrayList Algorithms

### Find Maximum

```java
public static int findMax(ArrayList<Integer> list) {
    int max = list.get(0);
    for (int num : list) {
        if (num > max) {
            max = num;
        }
    }
    return max;
}
```

### Calculate Average

```java
public static double calculateAverage(ArrayList<Integer> list) {
    int sum = 0;
    for (int num : list) {
        sum += num;
    }
    return (double) sum / list.size();
}
```

### Remove Duplicates

```java
public static ArrayList<Integer> removeDuplicates(ArrayList<Integer> list) {
    ArrayList<Integer> result = new ArrayList<>();
    for (int num : list) {
        if (!result.contains(num)) {
            result.add(num);
        }
    }
    return result;
}
```

### Filter Elements

```java
public static ArrayList<Integer> filterEven(ArrayList<Integer> list) {
    ArrayList<Integer> evens = new ArrayList<>();
    for (int num : list) {
        if (num % 2 == 0) {
            evens.add(num);
        }
    }
    return evens;
}
```

---

## ArrayList vs Array - When to Use

### Use Array When:

- Size is known and fixed
- Need maximum performance
- Working with primitives extensively
- Memory is critical

### Use ArrayList When:

- Size changes dynamically
- Need to add/remove elements frequently
- Want convenience methods
- Don't know size in advance

---

## Practical Example: Shopping Cart

```java
import java.util.ArrayList;

class Product {
    String name;
    double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }
}

class ShoppingCart {
    private ArrayList<Product> items;

    public ShoppingCart() {
        items = new ArrayList<>();
    }

    public void addItem(Product product) {
        items.add(product);
        System.out.println("Added: " + product.name);
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            Product removed = items.remove(index);
            System.out.println("Removed: " + removed.name);
        }
    }

    public double getTotal() {
        double total = 0;
        for (Product item : items) {
            total += item.price;
        }
        return total;
    }

    public void displayCart() {
        System.out.println("\n=== Shopping Cart ===");
        for (int i = 0; i < items.size(); i++) {
            Product item = items.get(i);
            System.out.println((i + 1) + ". " + item.name + " - $" + item.price);
        }
        System.out.println("Total: $" + getTotal());
        System.out.println("====================\n");
    }
}

// Usage
public class Main {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem(new Product("Laptop", 999.99));
        cart.addItem(new Product("Mouse", 29.99));
        cart.addItem(new Product("Keyboard", 79.99));

        cart.displayCart();

        cart.removeItem(1);
        cart.displayCart();
    }
}
```

---

## ArrayList Performance

### Operations Time Complexity

| Operation             | Time Complexity |
| --------------------- | --------------- |
| `add(element)`        | O(1) amortized  |
| `add(index, element)` | O(n)            |
| `get(index)`          | O(1)            |
| `set(index, element)` | O(1)            |
| `remove(index)`       | O(n)            |
| `remove(element)`     | O(n)            |
| `contains(element)`   | O(n)            |
| `size()`              | O(1)            |

**Key Insight:**

- Fast: Access by index, add to end
- Slow: Insert/remove in middle, search by value

---

## Common Mistakes

### Mistake 1: Using [] Instead of get()

```java
ArrayList<String> names = new ArrayList<>();
names.add("Alice");

// WRONG
// String name = names[0];  // ERROR!

// CORRECT
String name = names.get(0);
```

### Mistake 2: Confusing size() and length

```java
ArrayList<String> list = new ArrayList<>();
int size = list.size();  // Method with ()

String[] array = new String[5];
int length = array.length;  // Property without ()
```

### Mistake 3: Modifying While Iterating

```java
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(1);
numbers.add(2);
numbers.add(3);

// WRONG - ConcurrentModificationException
for (Integer num : numbers) {
    if (num == 2) {
        numbers.remove(num);  // ERROR!
    }
}

// CORRECT - use traditional for loop backwards
for (int i = numbers.size() - 1; i >= 0; i--) {
    if (numbers.get(i) == 2) {
        numbers.remove(i);
    }
}
```

### Mistake 4: Removing by Index with Integer

```java
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(10);
numbers.add(20);
numbers.add(30);

// Remove element with value 20
numbers.remove(Integer.valueOf(20));  // Removes value 20

// Remove element at index 1
numbers.remove(1);  // Removes element at index 1
```

---

## Other Collection Classes (Preview)

### LinkedList

- Fast insertion/deletion at both ends
- Slower random access than ArrayList

```java
import java.util.LinkedList;

LinkedList<String> list = new LinkedList<>();
list.addFirst("First");
list.addLast("Last");
```

### HashSet

- No duplicates
- No guaranteed order
- Fast lookup

```java
import java.util.HashSet;

HashSet<String> set = new HashSet<>();
set.add("apple");
set.add("banana");
set.add("apple");  // Duplicate - won't be added
// Contains: ["apple", "banana"]
```

### HashMap

- Key-value pairs
- Fast lookup by key

```java
import java.util.HashMap;

HashMap<String, Integer> ages = new HashMap<>();
ages.put("Alice", 25);
ages.put("Bob", 30);
int aliceAge = ages.get("Alice");  // 25
```

---

## Best Practices

### 1. Specify Initial Capacity if Known

```java
// If you know you'll have ~1000 elements
ArrayList<String> list = new ArrayList<>(1000);
```

### 2. Use Appropriate Collection Type

```java
// Dynamic size → ArrayList
ArrayList<String> names = new ArrayList<>();

// Fixed size → Array
String[] fixedNames = new String[10];
```

### 3. Check Before Accessing

```java
if (!list.isEmpty()) {
    String first = list.get(0);
}
```

### 4. Use Enhanced For Loop When Possible

```java
// Cleaner
for (String name : names) {
    System.out.println(name);
}

// Only use traditional if you need index
for (int i = 0; i < names.size(); i++) {
    System.out.println(i + ": " + names.get(i));
}
```

---

## Advanced ArrayList Topics

### ArrayList Capacity vs Size

```java
ArrayList<Integer> list = new ArrayList<>(100);

System.out.println(list.size());  // 0 (no elements yet)
// Capacity is 100 (space allocated)

list.add(10);
System.out.println(list.size());  // 1
```

**Capacity:** Internal array size (not directly accessible)
**Size:** Number of actual elements

### Trimming Capacity

```java
ArrayList<String> list = new ArrayList<>(1000);
list.add("apple");
list.add("banana");

// Size is 2, but capacity is 1000 (wasted space)
list.trimToSize();  // Reduce capacity to match size
```

### Converting Between Collections

```java
// ArrayList to Array
ArrayList<String> list = new ArrayList<>();
list.add("apple");
list.add("banana");
String[] array = list.toArray(new String[0]);

// Array to ArrayList
String[] array2 = {"cherry", "date"};
ArrayList<String> list2 = new ArrayList<>(Arrays.asList(array2));

// ArrayList to ArrayList (copy)
ArrayList<String> copy = new ArrayList<>(list);
```

---

## Sorting ArrayList

### Sort Numbers

```java
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(5);
numbers.add(2);
numbers.add(8);
numbers.add(1);

Collections.sort(numbers);  // [1, 2, 5, 8]
System.out.println(numbers);
```

### Sort Strings

```java
ArrayList<String> names = new ArrayList<>();
names.add("Charlie");
names.add("Alice");
names.add("Bob");

Collections.sort(names);  // [Alice, Bob, Charlie]
System.out.println(names);
```

### Reverse Sort

```java
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(5);
numbers.add(2);
numbers.add(8);

Collections.sort(numbers, Collections.reverseOrder());
System.out.println(numbers);  // [8, 5, 2]
```

### Shuffle ArrayList

```java
ArrayList<String> deck = new ArrayList<>();
deck.add("Ace");
deck.add("King");
deck.add("Queen");

Collections.shuffle(deck);  // Random order
System.out.println(deck);
```

---

## ArrayList with Objects - Deep Dive

### Example: Book Library System

```java
class Book {
    private String title;
    private String author;
    private int year;

    public Book(String title, String author, int year) {
        this.title = title;
        this.author = author;
        this.year = year;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }

    @Override
    public String toString() {
        return String.format("%s by %s (%d)", title, author, year);
    }
}

class Library {
    private ArrayList<Book> books;

    public Library() {
        books = new ArrayList<>();
    }

    public void addBook(Book book) {
        books.add(book);
        System.out.println("Added: " + book.getTitle());
    }

    public void removeBook(String title) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getTitle().equals(title)) {
                Book removed = books.remove(i);
                System.out.println("Removed: " + removed.getTitle());
                return;
            }
        }
        System.out.println("Book not found: " + title);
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
            System.out.println("Library is empty");
            return;
        }

        System.out.println("\n=== Library Catalog ===");
        for (int i = 0; i < books.size(); i++) {
            System.out.println((i + 1) + ". " + books.get(i));
        }
        System.out.println("Total books: " + books.size());
    }
}

// Usage:
public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        library.addBook(new Book("1984", "George Orwell", 1949));
        library.addBook(new Book("Animal Farm", "George Orwell", 1945));
        library.addBook(new Book("To Kill a Mockingbird", "Harper Lee", 1960));

        library.displayAllBooks();

        ArrayList<Book> orwellBooks = library.findBooksByAuthor("George Orwell");
        System.out.println("\nBooks by Orwell: " + orwellBooks.size());

        library.removeBook("1984");
        library.displayAllBooks();
    }
}
```

---

## ArrayList Algorithms

### Remove All Occurrences

```java
public static void removeAll(ArrayList<Integer> list, int value) {
    // Iterate backwards to avoid index shifting issues
    for (int i = list.size() - 1; i >= 0; i--) {
        if (list.get(i) == value) {
            list.remove(i);
        }
    }
}

// Usage:
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(1);
numbers.add(2);
numbers.add(2);
numbers.add(3);
numbers.add(2);

removeAll(numbers, 2);  // [1, 3]
```

### Find All Indices

```java
public static ArrayList<Integer> findAllIndices(ArrayList<String> list, String target) {
    ArrayList<Integer> indices = new ArrayList<>();
    for (int i = 0; i < list.size(); i++) {
        if (list.get(i).equals(target)) {
            indices.add(i);
        }
    }
    return indices;
}
```

### Merge Two Sorted Lists

```java
public static ArrayList<Integer> mergeSorted(ArrayList<Integer> list1, ArrayList<Integer> list2) {
    ArrayList<Integer> result = new ArrayList<>();
    int i = 0, j = 0;

    while (i < list1.size() && j < list2.size()) {
        if (list1.get(i) <= list2.get(j)) {
            result.add(list1.get(i));
            i++;
        } else {
            result.add(list2.get(j));
            j++;
        }
    }

    // Add remaining elements
    while (i < list1.size()) {
        result.add(list1.get(i));
        i++;
    }

    while (j < list2.size()) {
        result.add(list2.get(j));
        j++;
    }

    return result;
}
```

### Partition List

```java
public static ArrayList<ArrayList<Integer>> partition(ArrayList<Integer> list, int chunkSize) {
    ArrayList<ArrayList<Integer>> result = new ArrayList<>();

    for (int i = 0; i < list.size(); i += chunkSize) {
        int end = Math.min(i + chunkSize, list.size());
        ArrayList<Integer> chunk = new ArrayList<>(list.subList(i, end));
        result.add(chunk);
    }

    return result;
}

// Usage:
ArrayList<Integer> numbers = new ArrayList<>();
for (int i = 1; i <= 10; i++) {
    numbers.add(i);
}

ArrayList<ArrayList<Integer>> chunks = partition(numbers, 3);
// [[1, 2, 3], [4, 5, 6], [7, 8, 9], [10]]
```

---

## Other Useful Collection Interfaces

### List Interface Methods

```java
ArrayList<String> list = new ArrayList<>();

// All List implementations support these:
list.add("element");
list.get(0);
list.set(0, "new value");
list.remove(0);
list.size();
list.isEmpty();
list.contains("element");
list.indexOf("element");
list.clear();
```

### LinkedList - Alternative to ArrayList

```java
import java.util.LinkedList;

LinkedList<String> list = new LinkedList<>();

// Same as ArrayList methods, plus:
list.addFirst("first");
list.addLast("last");
list.removeFirst();
list.removeLast();
list.getFirst();
list.getLast();
```

**When to use LinkedList:**

- Frequent insertions/deletions at beginning or end
- Don't need random access by index

**When to use ArrayList:**

- Need fast random access
- Mostly adding to end
- Iterating through all elements

---

## Real-World Complete Example: Task Manager

```java
import java.util.ArrayList;
import java.util.Scanner;

class Task {
    private String description;
    private boolean completed;

    public Task(String description) {
        this.description = description;
        this.completed = false;
    }

    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }

    public void complete() {
        completed = true;
    }

    @Override
    public String toString() {
        String status = completed ? "[✓]" : "[ ]";
        return status + " " + description;
    }
}

class TaskManager {
    private ArrayList<Task> tasks;

    public TaskManager() {
        tasks = new ArrayList<>();
    }

    public void addTask(String description) {
        tasks.add(new Task(description));
        System.out.println("Task added: " + description);
    }

    public void completeTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.get(index).complete();
            System.out.println("Task completed!");
        } else {
            System.out.println("Invalid task number");
        }
    }

    public void removeTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            Task removed = tasks.remove(index);
            System.out.println("Removed: " + removed.getDescription());
        } else {
            System.out.println("Invalid task number");
        }
    }

    public void displayTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks!");
            return;
        }

        System.out.println("\n=== Your Tasks ===");
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }

        int completed = 0;
        for (Task task : tasks) {
            if (task.isCompleted()) completed++;
        }
        System.out.println("\nCompleted: " + completed + "/" + tasks.size());
    }

    public void displayPendingTasks() {
        System.out.println("\n=== Pending Tasks ===");
        int count = 0;
        for (int i = 0; i < tasks.size(); i++) {
            if (!tasks.get(i).isCompleted()) {
                System.out.println((i + 1) + ". " + tasks.get(i));
                count++;
            }
        }
        if (count == 0) {
            System.out.println("No pending tasks!");
        }
    }
}

public class TaskApp {
    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Task Manager ===");
            System.out.println("1. Add task");
            System.out.println("2. Complete task");
            System.out.println("3. Remove task");
            System.out.println("4. View all tasks");
            System.out.println("5. View pending tasks");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();  // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter task description: ");
                    String description = scanner.nextLine();
                    manager.addTask(description);
                    break;

                case 2:
                    manager.displayTasks();
                    System.out.print("Enter task number to complete: ");
                    int completeIndex = scanner.nextInt() - 1;
                    manager.completeTask(completeIndex);
                    break;

                case 3:
                    manager.displayTasks();
                    System.out.print("Enter task number to remove: ");
                    int removeIndex = scanner.nextInt() - 1;
                    manager.removeTask(removeIndex);
                    break;

                case 4:
                    manager.displayTasks();
                    break;

                case 5:
                    manager.displayPendingTasks();
                    break;

                case 6:
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option");
            }
        }
    }
}
```

---

## Collections Framework Overview

### Main Interfaces

```
Collection (interface)
├── List (interface)
│   ├── ArrayList
│   └── LinkedList
├── Set (interface)
│   ├── HashSet
│   └── TreeSet
└── Queue (interface)
    └── LinkedList
```

### Brief Introduction to Other Collections

**HashSet - No Duplicates:**

```java
HashSet<String> set = new HashSet<>();
set.add("apple");
set.add("banana");
set.add("apple");  // Ignored - duplicate
// Contains: [apple, banana]
```

**HashMap - Key-Value Pairs:**

```java
HashMap<String, Integer> ages = new HashMap<>();
ages.put("Alice", 25);
ages.put("Bob", 30);
int aliceAge = ages.get("Alice");  // 25
```

**Note:** We'll cover these in depth in advanced courses!

---

## Summary

### ArrayList Key Points

1. **Dynamic size** - grows/shrinks automatically
2. **Generic type** - specify element type: `ArrayList<String>`
3. **Methods not operators** - use `.get()` not `[]`, `.size()` not `.length`
4. **Wrapper classes** - use `Integer` not `int` for primitives
5. **Fast access** - O(1) by index
6. **Slow insertion/deletion** - O(n) in middle

### Essential Methods

| Method                | Description        |
| --------------------- | ------------------ |
| `add(E e)`            | Add to end         |
| `add(int index, E e)` | Insert at position |
| `get(int index)`      | Get element        |
| `set(int index, E e)` | Replace element    |
| `remove(int index)`   | Remove by index    |
| `remove(Object o)`    | Remove by value    |
| `size()`              | Get size           |
| `isEmpty()`           | Check if empty     |
| `contains(Object o)`  | Check if contains  |
| `indexOf(Object o)`   | Find index         |
| `clear()`             | Remove all         |

### When to Use ArrayList vs Array

**Use ArrayList when:**

- Size changes frequently
- Need to add/remove elements
- Want convenience methods
- Size unknown at start

**Use Array when:**

- Size is fixed
- Need maximum performance
- Working with primitives
- Memory is critical

---

## Next Steps

In Part 8, we'll cover:

- Packages and project organization
- Import statements
- Access modifiers
- Multi-file projects

**Continue to Part 8: Packages and Organization**
