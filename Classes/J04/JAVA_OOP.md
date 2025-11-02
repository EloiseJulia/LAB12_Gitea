# Course: Introduction to Object-Oriented Programming in Java

## 1. Why Object-Oriented Programming?

### Let's Build a Video Game: The Problem

Imagine you're creating a simple RPG video game with characters. In **procedural programming** (what you know), here's what your code would look like:

```java
// Character 1
String character1Name = "Warrior";
int character1Health = 100;
int character1AttackPower = 20;
int character1X = 0;
int character1Y = 0;

// Character 2
String character2Name = "Mage";
int character2Health = 80;
int character2AttackPower = 35;
int character2X = 10;
int character2Y = 5;

// Character 3
String character3Name = "Archer";
int character3Health = 90;
int character3AttackPower = 25;
int character3X = 5;
int character3Y = 10;

// Making character 1 attack character 2
character2Health = character2Health - character1AttackPower;

// Moving character 1
character1X = character1X + 1;
character1Y = character1Y + 1;

// Is character 1 alive?
if (character1Health > 0) {
    System.out.println(character1Name + " is alive!");
}
```

### This Becomes a NIGHTMARE! 🔥

**Problems:**

1. **What if you have 100 characters?** You'd need 500+ variables!
2. **Adding a new property?** (like `mana` or `level`) - You must create 100 new variables
3. **Where's the logic?** The attack code is scattered everywhere
4. **Copy-paste hell:** The "is alive" check is repeated for every character
5. **Error-prone:** Easy to mix up `character1Health` with `character2Health`
6. **Functions are disconnected:**

```java
void attackCharacter(int attackerPower, int targetHealth) {
    // Wait, which character is attacking which?
    // How do I update the right health variable?
}
```

### The Solution: Think Like the Real World 🌍

In real life, a **warrior** is a "thing" that:

- **HAS properties:** health, attack power, position
- **CAN DO things:** attack, move, defend

This is exactly what OOP does!

```java
// Create a Character "blueprint"
public class Character {
    // Properties (what it HAS)
    String name;
    int health;
    int attackPower;
    int x, y;

    // Behaviors (what it CAN DO)
    void attack(Character target) {
        target.health = target.health - this.attackPower;
        System.out.println(name + " attacks " + target.name);
    }

    void move(int newX, int newY) {
        x = newX;
        y = newY;
    }

    boolean isAlive() {
        return health > 0;
    }
}

// Now creating characters is simple!
Character warrior = new Character();
warrior.name = "Warrior";
warrior.health = 100;
warrior.attackPower = 20;

Character mage = new Character();
mage.name = "Mage";
mage.health = 80;
mage.attackPower = 35;

// Clear, readable code
warrior.attack(mage);
warrior.move(1, 1);

if (warrior.isAlive()) {
    System.out.println(warrior.name + " is alive!");
}
```

### Why is this BETTER? ✨

| Procedural                                                        | Object-Oriented                      |
| ----------------------------------------------------------------- | ------------------------------------ |
| `character1Health = character1Health - character2AttackPower;` 😵 | `warrior.attack(mage);` ✅           |
| 500 variables for 100 characters                                  | 100 objects, clean and organized     |
| Attack logic everywhere                                           | Attack logic in ONE place            |
| Easy to make mistakes                                             | Hard to mess up                      |
| Adding a property = nightmare                                     | Adding a property = modify one class |

### Real-World Analogy 🚗

**Procedural thinking:**

- "A car has: 4 values for wheel positions, 1 value for speed, 1 value for fuel..."
- Functions: `accelerate(carSpeed)`, `brake(carSpeed)`, `refuel(carFuel)`

**OOP thinking:**

- "A car is a THING that HAS wheels, speed, fuel..."
- "A car CAN accelerate(), brake(), refuel()"

```java
// Which is clearer?
accelerate(car1Speed);              // Procedural 😕
car.accelerate();                   // OOP ✅
```

### The Key Insight 💡

**OOP allows you to model the real world naturally:**

- **Objects** = Things (warrior, car, bank account)
- **Attributes** = What they have (health, speed, balance)
- **Methods** = What they do (attack, accelerate, withdraw)

Everything is **grouped together logically**, just like in real life!

---

---

## 2. Fundamental Concepts

### 2.1 Class vs Object

**Simple analogy**:

- A **class** = the architect's blueprint for a house
- An **object** = a house built from that blueprint

```java
// CLASS = the mold, the template
public class Student {
    // Attributes (data)
    String name;
    int age;
    double average;

    // Method (behavior)
    void introduce() {
        System.out.println("My name is " + name);
    }
}
```

```java
// OBJECTS = instances created from the class
Student student1 = new Student();
student1.name = "Alice";
student1.age = 20;

Student student2 = new Student();
student2.name = "Bob";
student2.age = 22;

// Two different objects created from the same class
```

**Key point**: You can create as many objects as you want from a single class.

---

### 2.2 Attributes (instance variables)

Attributes define the **state** of an object. Each object has its own attribute values.

```java
public class Car {
    String brand;      // Attribute
    String color;      // Attribute
    int speed;         // Attribute
}
```

**Important**: Each `Car` object will have its own brand, color, and speed.

---

### 2.3 Methods

Methods define the **behavior** of an object: what it can do.

```java
public class Car {
    String brand;
    int speed;

    // Method to accelerate
    void accelerate() {
        speed = speed + 10;
    }

    // Method to display state
    void displaySpeed() {
        System.out.println("Current speed: " + speed + " km/h");
    }
}
```

---

### 2.4 Constructor: creating objects properly

**Problem**: Currently, to initialize an object, you have to do:

```java
Student s = new Student();
s.name = "Alice";
s.age = 20;
s.average = 15.5;
```

**Solution**: The constructor allows you to initialize an object in a single line.

```java
public class Student {
    String name;
    int age;
    double average;

    // CONSTRUCTOR: same name as the class, no return type
    public Student(String n, int a, double m) {
        name = n;
        age = a;
        average = m;
    }
}

// Usage
Student s = new Student("Alice", 20, 15.5);
```

**Key points**:

- If you don't create a constructor, Java provides a default one (without parameters)
- You can have multiple constructors (overloading)

---

## 3. Java Specificities

### 3.1 Encapsulation and Access Modifiers

**Principle**: Protect object data and control access.

```java
public class BankAccount {
    // PRIVATE: accessible only within this class
    private double balance;

    // PUBLIC: accessible everywhere
    public void deposit(double amount) {
        if (amount > 0) {
            balance = balance + amount;
        }
    }

    public double getBalance() {
        return balance;
    }
}
```

**Main modifiers**:

- `private`: accessible only within the class
- `public`: accessible everywhere
- (There's also `protected` and default modifier, but we'll see those later)

**Best practice rule**:

- Attributes → `private`
- Methods that should be used from outside → `public`
- Internal methods → `private`

---

### 3.2 Getters and Setters

Since attributes are `private`, how do we access them from outside?

```java
public class Person {
    private String name;
    private int age;

    // GETTER: to read the value
    public String getName() {
        return name;
    }

    // SETTER: to modify the value (with validation)
    public void setAge(int a) {
        if (a > 0 && a < 150) {
            age = a;
        }
    }

    public int getAge() {
        return age;
    }
}
```

**Advantage**: We control how data is modified (validation, business rules).

---

### 3.3 The `this` keyword

`this` refers to **the current object**.

```java
public class Student {
    private String name;

    // Without this: confusion between parameter and attribute
    public Student(String name) {
        this.name = name;  // this.name = attribute, name = parameter
    }

    public void changeName(String newName) {
        this.name = newName;
    }
}
```

**When to use it**: Especially when the parameter name is identical to the attribute name.

---

### 3.4 Static methods

A `static` method belongs to **the class** and not to objects.

```java
public class Calculator {
    // Static method: no need to create an object
    public static int add(int a, int b) {
        return a + b;
    }
}

// Usage
int result = Calculator.add(5, 3);  // No need for "new"
```

**Important difference**:

- Normal method → requires an object
- `static` method → called directly on the class

**Known examples**: `System.out.println()` or `Math.sqrt()`

---

## 4. Complete Example

```java
public class Book {
    // Private attributes
    private String title;
    private String author;
    private int numberOfPages;

    // Constructor
    public Book(String title, String author, int numberOfPages) {
        this.title = title;
        this.author = author;
        this.numberOfPages = numberOfPages;
    }

    // Getters
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    // Business method
    public void displayInfo() {
        System.out.println("Book: " + title);
        System.out.println("Author: " + author);
        System.out.println("Pages: " + numberOfPages);
    }

    // Method with logic
    public boolean isLong() {
        return numberOfPages > 500;
    }
}

// Usage
public class Main {
    public static void main(String[] args) {
        Book book1 = new Book("1984", "George Orwell", 328);
        book1.displayInfo();

        if (book1.isLong()) {
            System.out.println("It's a long novel!");
        }
    }
}
```

---

## 5. Key Points to Remember

1. **Class** = model/blueprint, **Object** = concrete instance
2. **Attributes** = data (state), **Methods** = behaviors (actions)
3. **Constructor** = initializes the object upon creation
4. **Encapsulation** = `private` attributes + `public` getters/setters
5. **`this`** = reference to the current object
6. **`static`** = belongs to the class, not to objects

---

## 6. Differences with Python and C++

| Concept              | Java               | Python              | C++                |
| -------------------- | ------------------ | ------------------- | ------------------ |
| Everything is object | Almost             | Yes                 | No                 |
| Constructor          | Same name as class | `__init__`          | Same name as class |
| Encapsulation        | `private/public`   | By convention (`_`) | `private/public`   |
| Typing               | Static strong      | Dynamic             | Static strong      |
| Memory management    | Garbage collector  | Garbage collector   | Manual (pointers)  |

---

## 7. Clean Code Principles in Java

### 7.1 Naming Conventions

**Follow Java naming conventions religiously:**

```java
// ✅ GOOD
public class BankAccount {           // Class: PascalCase
    private double accountBalance;   // Attribute: camelCase
    private static final int MAX_WITHDRAWAL = 1000;  // Constant: UPPER_SNAKE_CASE

    public void withdrawMoney() {    // Method: camelCase
        // implementation
    }
}

// ❌ BAD
public class bank_account {
    private double AccountBalance;
    private static final int maxWithdrawal = 1000;

    public void Withdraw_Money() {
        // implementation
    }
}
```

**Rules:**

- **Classes**: `PascalCase` (e.g., `UserAccount`, `PaymentProcessor`)
- **Methods and variables**: `camelCase` (e.g., `calculateTotal`, `userName`)
- **Constants**: `UPPER_SNAKE_CASE` (e.g., `MAX_SIZE`, `DEFAULT_COLOR`)
- **Packages**: lowercase (e.g., `com.company.project`)

---

### 7.2 Meaningful Names

Names should reveal intent. Avoid abbreviations and single letters (except for loops).

```java
// ✅ GOOD: Self-explanatory
public class Customer {
    private String emailAddress;
    private int numberOfPurchases;

    public boolean hasActiveSubscription() {
        return subscriptionEndDate.isAfter(LocalDate.now());
    }
}

// ❌ BAD: Unclear, abbreviated
public class Cust {
    private String email;
    private int numPurch;

    public boolean hasSub() {
        return subEndDt.isAfter(LocalDate.now());
    }
}
```

**Exception**: Loop counters can be `i`, `j`, `k` for simple iterations.

---

### 7.3 Method Size and Responsibility

**Single Responsibility Principle**: Each method should do ONE thing.

```java
// ✅ GOOD: Each method has a single, clear responsibility
public class Order {
    private List<Item> items;

    public double calculateTotalPrice() {
        return items.stream()
                   .mapToDouble(Item::getPrice)
                   .sum();
    }

    public double calculateTax() {
        return calculateTotalPrice() * 0.20;
    }

    public double calculateFinalPrice() {
        return calculateTotalPrice() + calculateTax();
    }
}

// ❌ BAD: Method does too many things
public class Order {
    public double getTotal() {
        double total = 0;
        for (Item item : items) {
            total += item.getPrice();
        }
        double tax = total * 0.20;
        double shipping = 5.99;
        if (total > 50) {
            shipping = 0;
        }
        return total + tax + shipping;
    }
}
```

**Rule of thumb**: If a method is longer than 20 lines, consider splitting it.

---

### 7.4 Avoid Magic Numbers

Replace hard-coded values with named constants.

```java
// ✅ GOOD: Named constants
public class Account {
    private static final double WITHDRAWAL_FEE_PERCENTAGE = 0.02;
    private static final double MINIMUM_BALANCE = 100.0;
    private static final int MAX_DAILY_WITHDRAWALS = 5;

    public boolean canWithdraw(double amount) {
        return balance - amount >= MINIMUM_BALANCE
               && dailyWithdrawals < MAX_DAILY_WITHDRAWALS;
    }
}

// ❌ BAD: Magic numbers everywhere
public class Account {
    public boolean canWithdraw(double amount) {
        return balance - amount >= 100.0 && dailyWithdrawals < 5;
    }
}
```

---

### 7.5 Don't Repeat Yourself (DRY)

Avoid code duplication. Extract common logic into methods.

```java
// ✅ GOOD: Reusable method
public class Student {
    private List<Double> grades;

    private double calculateAverage() {
        return grades.stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
    }

    public boolean hasPassed() {
        return calculateAverage() >= 10.0;
    }

    public String getPerformanceLevel() {
        double avg = calculateAverage();
        if (avg >= 16) return "Excellent";
        if (avg >= 14) return "Good";
        if (avg >= 10) return "Pass";
        return "Fail";
    }
}

// ❌ BAD: Repeated calculation
public class Student {
    public boolean hasPassed() {
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return (sum / grades.size()) >= 10.0;
    }

    public String getPerformanceLevel() {
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        double avg = sum / grades.size();
        // ... rest of logic
    }
}
```

---

### 7.6 Comments: When and How

**Rule**: Code should be self-explanatory. Comments explain WHY, not WHAT.

```java
// ✅ GOOD: Comment explains business logic
public class PricingEngine {
    /**
     * Applies early bird discount for bookings made 30+ days in advance.
     * Business rule: Encourage advance bookings to improve cash flow.
     */
    public double applyEarlyBirdDiscount(double price, int daysInAdvance) {
        if (daysInAdvance >= 30) {
            return price * 0.85;  // 15% discount
        }
        return price;
    }
}

// ❌ BAD: Useless comments
public class Calculator {
    // This method adds two numbers
    public int add(int a, int b) {
        // Return the sum of a and b
        return a + b;  // Adding a and b
    }
}

// ✅ GOOD: No comment needed, code is clear
public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }
}
```

---

### 7.7 Proper Indentation and Formatting

```java
// ✅ GOOD: Consistent formatting
public class Product {
    private String name;
    private double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public double calculateDiscountedPrice(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Invalid discount");
        }

        return price * (1 - discountPercentage / 100);
    }
}

// ❌ BAD: Inconsistent, messy
public class Product{
private String name;
private double price;
public Product(String name,double price){
this.name=name;
this.price=price;}
public double calculateDiscountedPrice(double discountPercentage){
if(discountPercentage<0||discountPercentage>100){throw new IllegalArgumentException("Invalid discount");}
return price*(1-discountPercentage/100);}}
```

**Use IDE auto-formatting** (IntelliJ: Ctrl+Alt+L, Eclipse: Ctrl+Shift+F)

---

### 7.8 Validation and Error Handling

Always validate input, especially in setters and public methods.

```java
// ✅ GOOD: Input validation
public class Person {
    private String name;
    private int age;

    public void setAge(int age) {
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException(
                "Age must be between 0 and 150, got: " + age
            );
        }
        this.age = age;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }
}

// ❌ BAD: No validation
public class Person {
    private String name;
    private int age;

    public void setAge(int age) {
        this.age = age;  // What if age is -5 or 999?
    }

    public void setName(String name) {
        this.name = name;  // What if name is null?
    }
}
```

---

### 7.9 Keep Classes Focused

Each class should have a single responsibility.

```java
// ✅ GOOD: Separated responsibilities
public class User {
    private String email;
    private String passwordHash;

    public String getEmail() {
        return email;
    }
}

public class UserValidator {
    public boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".");
    }
}

public class UserRepository {
    public void save(User user) {
        // Database logic
    }
}

// ❌ BAD: God class doing everything
public class User {
    private String email;
    private String password;

    public boolean isValidEmail() {
        return email.contains("@");
    }

    public void saveToDatabase() {
        // Database connection logic
        // SQL queries
    }

    public void sendWelcomeEmail() {
        // Email sending logic
    }
}
```

---

### 7.10 Use Java Collections Properly

```java
// ✅ GOOD: Use appropriate collection types
public class Classroom {
    private List<Student> students;              // Order matters
    private Set<String> uniqueStudentIds;        // No duplicates
    private Map<String, Grade> gradesByStudent;  // Key-value pairs

    public Classroom() {
        this.students = new ArrayList<>();
        this.uniqueStudentIds = new HashSet<>();
        this.gradesByStudent = new HashMap<>();
    }
}

// ❌ BAD: Arrays for dynamic collections
public class Classroom {
    private Student[] students = new Student[100];  // Fixed size, wasteful
    private int studentCount = 0;
}
```

---

### 7.11 Professional Code Example

Here's a complete example following all clean code principles:

```java
/**
 * Represents a bank account with basic operations.
 * Ensures data integrity through validation and encapsulation.
 */
public class BankAccount {
    private static final double MINIMUM_BALANCE = 0.0;
    private static final double MAXIMUM_WITHDRAWAL = 5000.0;

    private String accountNumber;
    private String ownerName;
    private double balance;

    public BankAccount(String accountNumber, String ownerName, double initialBalance) {
        validateAccountNumber(accountNumber);
        validateOwnerName(ownerName);
        validateInitialBalance(initialBalance);

        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        validateWithdrawalAmount(amount);

        if (!hasSufficientBalance(amount)) {
            throw new IllegalStateException(
                "Insufficient balance. Available: " + balance
            );
        }

        balance -= amount;
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    private boolean hasSufficientBalance(double amount) {
        return balance - amount >= MINIMUM_BALANCE;
    }

    private void validateWithdrawalAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > MAXIMUM_WITHDRAWAL) {
            throw new IllegalArgumentException(
                "Withdrawal exceeds maximum limit of " + MAXIMUM_WITHDRAWAL
            );
        }
    }

    private void validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty");
        }
    }

    private void validateOwnerName(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name cannot be empty");
        }
    }

    private void validateInitialBalance(double initialBalance) {
        if (initialBalance < MINIMUM_BALANCE) {
            throw new IllegalArgumentException(
                "Initial balance must be at least " + MINIMUM_BALANCE
            );
        }
    }
}
```

**What makes this code clean:**

- Clear naming conventions
- Single responsibility per method
- Input validation
- No magic numbers
- Proper encapsulation
- Meaningful comments only where needed

---

## 8. For Next Week

You will need to create your own classes following the principles seen today:

- Encapsulation
- Appropriate constructors
- Getters/Setters when necessary
- Methods that make sense for your objects
- **Clean code practices**

The exercises will give you guidance, but you'll need to research and experiment on your own. **You learn by coding!**
