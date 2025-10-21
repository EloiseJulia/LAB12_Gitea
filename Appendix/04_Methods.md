# Introduction to Java - Part 4

## Methods in Java

---

## Method Syntax

### Python

```python
def add(a, b):
    return a + b

def greet(name):
    print(f"Hello, {name}")
```

### Java

```java
// Method with return value
public static int add(int a, int b) {
    return a + b;
}

// Method with no return value
public static void greet(String name) {
    System.out.println("Hello, " + name);
}
```

---

## Method Signature Explained

```java
public static int add(int a, int b)
  │      │     │   │    │      │
  │      │     │   │    │      └─ Parameter type
  │      │     │   │    └─ Parameter name
  │      │     │   └─ Method name
  │      │     └─ Return type (void = no return)
  │      └─ static = called without object instance
  └─ public = accessible from anywhere
```

---

## Access Modifiers

| Modifier    | Description                         |
| ----------- | ----------------------------------- |
| `public`    | Accessible from anywhere            |
| `private`   | Only within same class              |
| `protected` | Within same package + subclasses    |
| _(none)_    | Package-private (same package only) |

---

## Method Examples

```java
public class Calculator {

    // Returns a value
    public static int multiply(int x, int y) {
        return x * y;
    }

    // Void - no return
    public static void printResult(int result) {
        System.out.println("Result: " + result);
    }

    // Multiple parameters
    public static double calculateAverage(int a, int b, int c) {
        return (a + b + c) / 3.0;
    }

    // Boolean return
    public static boolean isEven(int number) {
        return number % 2 == 0;
    }
}
```

---

## Calling Methods

```java
public class Main {
    public static void main(String[] args) {
        // Call method and store result
        int product = Calculator.multiply(5, 3);

        // Call void method
        Calculator.printResult(product);

        // Use result directly
        if (Calculator.isEven(10)) {
            System.out.println("10 is even");
        }

        // Chain method calls
        double avg = Calculator.calculateAverage(10, 20, 30);
        System.out.println("Average: " + avg);
    }
}
```

---

## Method Overloading

**You can have multiple methods with the same name but different parameters:**

```java
public class MathUtils {

    // Method 1: Two integers
    public static int add(int a, int b) {
        return a + b;
    }

    // Method 2: Three integers
    public static int add(int a, int b, int c) {
        return a + b + c;
    }

    // Method 3: Two doubles
    public static double add(double a, double b) {
        return a + b;
    }
}

// Usage:
int sum1 = MathUtils.add(5, 10);           // Calls method 1
int sum2 = MathUtils.add(5, 10, 15);       // Calls method 2
double sum3 = MathUtils.add(5.5, 10.5);    // Calls method 3
```

**Key:** Java chooses which method based on parameter types and count.

---

## Return Statements

### Single Return

```java
public static int abs(int number) {
    if (number < 0) {
        return -number;
    }
    return number;
}
```

### Multiple Returns

```java
public static String getGrade(int score) {
    if (score >= 90) return "A";
    if (score >= 80) return "B";
    if (score >= 70) return "C";
    if (score >= 60) return "D";
    return "F";
}
```

### Void Methods

```java
public static void printMessage(String message) {
    System.out.println(message);
    return;  // Optional for void methods
}
```

---

## Parameters vs Arguments

### Parameters

**Variables in method definition:**

```java
public static int add(int a, int b) {  // a and b are parameters
    return a + b;
}
```

### Arguments

**Values passed when calling:**

```java
int result = add(5, 10);  // 5 and 10 are arguments
```

---

## Pass by Value

**Java always passes by value (copies the value):**

### Primitives

```java
public static void changeValue(int x) {
    x = 100;  // Changes local copy only
}

int num = 5;
changeValue(num);
System.out.println(num);  // Still 5!
```

### Objects

```java
public static void changeArray(int[] arr) {
    arr[0] = 100;  // Changes the object itself
}

int[] numbers = {1, 2, 3};
changeArray(numbers);
System.out.println(numbers[0]);  // 100 - object was modified!
```

**Why?** The reference (memory address) is passed by value, but you can still modify the object it points to.

---

## Variable Scope

```java
public class ScopeExample {

    static int classVariable = 10;  // Class scope

    public static void method1() {
        int localVar = 5;  // Method scope

        if (localVar > 0) {
            int blockVar = 3;  // Block scope
            System.out.println(blockVar);  // OK
        }

        // System.out.println(blockVar);  // ERROR! Out of scope
        System.out.println(localVar);  // OK
        System.out.println(classVariable);  // OK
    }

    public static void method2() {
        // System.out.println(localVar);  // ERROR! Different method
        System.out.println(classVariable);  // OK - class scope
    }
}
```

---

## Recursive Methods

**A method that calls itself:**

```java
public class Recursion {

    // Calculate factorial
    public static int factorial(int n) {
        if (n <= 1) {
            return 1;  // Base case
        }
        return n * factorial(n - 1);  // Recursive call
    }

    // Calculate Fibonacci
    public static int fibonacci(int n) {
        if (n <= 1) {
            return n;  // Base case
        }
        return fibonacci(n - 1) + fibonacci(n - 2);
    }
}

// Usage:
int fact = Recursion.factorial(5);  // 120
int fib = Recursion.fibonacci(6);   // 8
```

**Important:** Always have a base case to stop recursion!

---

## Common Method Patterns

### Validation Method

```java
public static boolean isValidEmail(String email) {
    return email != null && email.contains("@") && email.contains(".");
}
```

### Conversion Method

```java
public static double celsiusToFahrenheit(double celsius) {
    return (celsius * 9.0 / 5.0) + 32;
}
```

### Search Method

```java
public static int findMax(int[] numbers) {
    int max = numbers[0];
    for (int num : numbers) {
        if (num > max) {
            max = num;
        }
    }
    return max;
}
```

### Utility Method

```java
public static void printArray(int[] arr) {
    System.out.print("[");
    for (int i = 0; i < arr.length; i++) {
        System.out.print(arr[i]);
        if (i < arr.length - 1) {
            System.out.print(", ");
        }
    }
    System.out.println("]");
}
```

---

## Method Documentation

### Javadoc Comments

**Best practice:** Document your methods with Javadoc

```java
/**
 * Calculates the factorial of a number.
 *
 * @param n the number to calculate factorial for
 * @return the factorial of n
 * @throws IllegalArgumentException if n is negative
 */
public static long factorial(int n) {
    if (n < 0) {
        throw new IllegalArgumentException("n must be non-negative");
    }
    if (n <= 1) {
        return 1;
    }
    return n * factorial(n - 1);
}
```

### Javadoc Tags

| Tag           | Purpose                   | Example                                             |
| ------------- | ------------------------- | --------------------------------------------------- |
| `@param`      | Describe parameter        | `@param name the user's name`                       |
| `@return`     | Describe return value     | `@return the sum of a and b`                        |
| `@throws`     | Describe exception        | `@throws IllegalArgumentException if input invalid` |
| `@see`        | Reference to related item | `@see #otherMethod()`                               |
| `@since`      | Version introduced        | `@since 1.0`                                        |
| `@deprecated` | Mark as obsolete          | `@deprecated Use newMethod() instead`               |

---

## Advanced Method Concepts

### Default Parameter Values (Not Supported!)

**Java does NOT support default parameter values like Python!**

```python
# Python - has default parameters
def greet(name="Guest"):
    print(f"Hello, {name}")
```

```java
// Java - NO default parameters
// Must use method overloading instead

public static void greet() {
    greet("Guest");  // Call overloaded version
}

public static void greet(String name) {
    System.out.println("Hello, " + name);
}
```

### Variable Number of Arguments (Varargs)

**Pass unlimited arguments of same type:**

```java
public static int sum(int... numbers) {
    int total = 0;
    for (int num : numbers) {
        total += num;
    }
    return total;
}

// Usage:
int result1 = sum(1, 2, 3);              // 6
int result2 = sum(1, 2, 3, 4, 5);        // 15
int result3 = sum(10);                   // 10
int result4 = sum();                     // 0
```

**Rules:**

- Only ONE varargs parameter per method
- Must be the LAST parameter

```java
// CORRECT
public static void print(String prefix, int... numbers) { }

// WRONG - varargs must be last
// public static void print(int... numbers, String suffix) { }
```

---

## Method Best Practices

### 1. Single Responsibility

**Each method should do ONE thing:**

```java
// BAD - does too much
public static void processUser(String name, int age) {
    // Validates
    if (age < 0) return;
    // Prints
    System.out.println(name);
    // Calculates
    int yearBorn = 2024 - age;
    // Stores
    saveToDatabase(name, age);
}

// GOOD - separate concerns
public static boolean isValidAge(int age) {
    return age >= 0;
}

public static void printUser(String name) {
    System.out.println(name);
}

public static int calculateBirthYear(int age) {
    return 2024 - age;
}
```

### 2. Meaningful Names

```java
// BAD
public static int calc(int x, int y) {
    return x * y;
}

// GOOD
public static int calculateArea(int width, int height) {
    return width * height;
}
```

### 3. Keep Methods Short

**Aim for 10-20 lines per method. If longer, split it up.**

```java
// BAD - too long
public static void processOrder() {
    // 100 lines of code...
}

// GOOD - split into smaller methods
public static void processOrder() {
    validateOrder();
    calculateTotal();
    applyDiscount();
    processPayment();
    sendConfirmation();
}
```

### 4. Avoid Side Effects

**Pure functions:** Don't modify parameters or global state

```java
// BAD - modifies parameter
public static void addTen(int[] arr) {
    for (int i = 0; i < arr.length; i++) {
        arr[i] += 10;  // Modifies original array!
    }
}

// GOOD - returns new array
public static int[] addTen(int[] arr) {
    int[] result = new int[arr.length];
    for (int i = 0; i < arr.length; i++) {
        result[i] = arr[i] + 10;
    }
    return result;
}
```

### 5. Validate Input

**Always check parameters:**

```java
public static double divide(double a, double b) {
    if (b == 0) {
        throw new IllegalArgumentException("Cannot divide by zero");
    }
    return a / b;
}

public static int findIndex(int[] arr, int target) {
    if (arr == null || arr.length == 0) {
        throw new IllegalArgumentException("Array cannot be null or empty");
    }
    // ... search logic
}
```

---

## Common Method Patterns

### 1. Factory Methods

**Create and return objects:**

```java
public static Student createStudent(String name, int age) {
    Student student = new Student();
    student.setName(name);
    student.setAge(age);
    return student;
}
```

### 2. Predicate Methods

**Return boolean (usually start with is/has):**

```java
public static boolean isPrime(int n) {
    if (n <= 1) return false;
    for (int i = 2; i <= Math.sqrt(n); i++) {
        if (n % i == 0) return false;
    }
    return true;
}

public static boolean hasVowel(String text) {
    String vowels = "aeiouAEIOU";
    for (char c : text.toCharArray()) {
        if (vowels.indexOf(c) != -1) return true;
    }
    return false;
}
```

### 3. Transformation Methods

**Convert one type to another:**

```java
public static String arrayToString(int[] arr) {
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < arr.length; i++) {
        sb.append(arr[i]);
        if (i < arr.length - 1) sb.append(", ");
    }
    sb.append("]");
    return sb.toString();
}
```

### 4. Aggregation Methods

**Combine multiple values into one:**

```java
public static int sum(int[] numbers) {
    int total = 0;
    for (int num : numbers) {
        total += num;
    }
    return total;
}

public static String concatenate(String[] words) {
    StringBuilder sb = new StringBuilder();
    for (String word : words) {
        sb.append(word);
    }
    return sb.toString();
}
```

---

## Testing Methods

### Manual Testing

```java
public class MethodTest {
    public static void main(String[] args) {
        // Test add method
        assert add(2, 3) == 5 : "add(2,3) should be 5";
        assert add(-1, 1) == 0 : "add(-1,1) should be 0";

        // Test isEven
        assert isEven(4) == true : "4 is even";
        assert isEven(5) == false : "5 is odd";

        System.out.println("All tests passed!");
    }

    public static int add(int a, int b) {
        return a + b;
    }

    public static boolean isEven(int n) {
        return n % 2 == 0;
    }
}
```

**Note:** Run with `-ea` flag to enable assertions

---

## Real-World Example: Temperature Calculator

```java
public class TemperatureConverter {

    /**
     * Converts Celsius to Fahrenheit.
     *
     * @param celsius temperature in Celsius
     * @return temperature in Fahrenheit
     */
    public static double celsiusToFahrenheit(double celsius) {
        return (celsius * 9.0 / 5.0) + 32;
    }

    /**
     * Converts Fahrenheit to Celsius.
     *
     * @param fahrenheit temperature in Fahrenheit
     * @return temperature in Celsius
     */
    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32) * 5.0 / 9.0;
    }

    /**
     * Converts Celsius to Kelvin.
     *
     * @param celsius temperature in Celsius
     * @return temperature in Kelvin
     */
    public static double celsiusToKelvin(double celsius) {
        return celsius + 273.15;
    }

    /**
     * Checks if temperature is freezing point of water.
     *
     * @param celsius temperature in Celsius
     * @return true if at freezing point (0°C)
     */
    public static boolean isFreezing(double celsius) {
        return celsius <= 0;
    }

    /**
     * Checks if temperature is boiling point of water.
     *
     * @param celsius temperature in Celsius
     * @return true if at boiling point (100°C)
     */
    public static boolean isBoiling(double celsius) {
        return celsius >= 100;
    }

    /**
     * Formats temperature with unit.
     *
     * @param temp temperature value
     * @param unit temperature unit (C, F, or K)
     * @return formatted string
     */
    public static String format(double temp, char unit) {
        return String.format("%.1f°%c", temp, unit);
    }
}

// Usage:
public class Main {
    public static void main(String[] args) {
        double celsius = 25.0;

        double fahrenheit = TemperatureConverter.celsiusToFahrenheit(celsius);
        double kelvin = TemperatureConverter.celsiusToKelvin(celsius);

        System.out.println(TemperatureConverter.format(celsius, 'C'));
        System.out.println(TemperatureConverter.format(fahrenheit, 'F'));
        System.out.println(TemperatureConverter.format(kelvin, 'K'));

        if (TemperatureConverter.isFreezing(celsius)) {
            System.out.println("Water is frozen!");
        } else if (TemperatureConverter.isBoiling(celsius)) {
            System.out.println("Water is boiling!");
        } else {
            System.out.println("Water is liquid.");
        }
    }
}
```

---

## Common Mistakes

### Mistake 1: Forgetting Return Statement

```java
// WRONG - compile error
public static int add(int a, int b) {
    int sum = a + b;
    // Missing return!
}

// CORRECT
public static int add(int a, int b) {
    int sum = a + b;
    return sum;
}
```

### Mistake 2: Wrong Return Type

```java
// WRONG - returns int, declared as void
public static void calculate(int x) {
    return x * 2;  // ERROR!
}

// CORRECT
public static int calculate(int x) {
    return x * 2;
}
```

### Mistake 3: Not Using Return Value

```java
public static int square(int x) {
    return x * x;
}

// WRONG - result is lost
square(5);

// CORRECT - store or use result
int result = square(5);
System.out.println(result);
```

### Mistake 4: Modifying Parameters

```java
// Confusing - modifies parameter
public static void increment(int x) {
    x++;  // Only changes local copy!
}

int num = 5;
increment(num);
System.out.println(num);  // Still 5!
```

---

## Summary

### Key Concepts

1. **Method Signature:** Return type, name, parameters
2. **Return Statement:** Send value back to caller
3. **void:** Method returns nothing
4. **static:** Method belongs to class, not object
5. **Overloading:** Same name, different parameters
6. **Scope:** Variables only exist within their block
7. **Recursion:** Method calling itself
8. **Varargs:** Variable number of arguments

### Remember

- ✓ Methods must have return type (or void)
- ✓ Method name should describe what it does
- ✓ Keep methods short and focused
- ✓ Validate input parameters
- ✓ Document with Javadoc
- ✓ Test your methods

---

## Next Steps

In Part 5, we'll cover:

- String manipulation in detail
- String methods and operations
- StringBuilder for efficiency
- Common string patterns

**Continue to Part 5: Working with Strings**
