# Introduction to Java - Part 3

## Basic Java Syntax

---

## Basic Program Structure

### Python

```python
# No package needed
# No imports for basic code

def main():
    print("Hello, World!")

if __name__ == "__main__":
    main()
```

### C++

```cpp
#include <iostream>

int main() {
    std::cout << "Hello, World!" << std::endl;
    return 0;
}
```

### Java

```java
package com.example;  // Package declaration

import java.util.ArrayList;  // Import statements

// Public class - must match filename
public class HelloWorld {

    // Entry point - program starts here
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

### Key Points

- **Python:** Most flexible, minimal boilerplate
- **C++:** Moderate structure, `#include` for libraries
- **Java:** Most structured, package + class required
- **Critical:** Filename must match class name: `HelloWorld.java` contains `public class HelloWorld`

---

## Variables and Types

### Declaring Variables

**Python:**

```python
name = "Alice"
age = 25
height = 1.75
is_student = True
```

**C++:**

```cpp
std::string name = "Alice";
int age = 25;
double height = 1.75;
bool isStudent = true;
```

**Java:**

```java
String name = "Alice";
int age = 25;
double height = 1.75;
boolean isStudent = true;
```

---

## Primitive Types

| Type      | Size   | Range               | Example               |
| --------- | ------ | ------------------- | --------------------- |
| `byte`    | 8-bit  | -128 to 127         | `byte b = 100;`       |
| `short`   | 16-bit | -32,768 to 32,767   | `short s = 1000;`     |
| `int`     | 32-bit | -2³¹ to 2³¹-1       | `int i = 100000;`     |
| `long`    | 64-bit | -2⁶³ to 2⁶³-1       | `long l = 100000L;`   |
| `float`   | 32-bit | ~6-7 decimal digits | `float f = 3.14f;`    |
| `double`  | 64-bit | ~15 decimal digits  | `double d = 3.14159;` |
| `boolean` | 1-bit  | true or false       | `boolean b = true;`   |
| `char`    | 16-bit | Single character    | `char c = 'A';`       |

---

## Reference Types

```java
String text = "Hello";           // String object
ArrayList<Integer> numbers;      // ArrayList object
Student student = new Student(); // Custom object
```

### Key Differences

- **Primitive types:** Stored directly in memory (lowercase: `int`, `boolean`)
- **Reference types:** Store memory address (capital: `String`, `ArrayList`)

---

## Type Casting

### Implicit (Automatic)

```java
int num = 10;
double decimal = num;  // int → double (safe)
```

### Explicit (Manual)

```java
double decimal = 9.8;
int num = (int) decimal;  // double → int (loses precision)
// Result: num = 9
```

---

## Constants

```java
final int MAX_STUDENTS = 30;
final double PI = 3.14159;
final String SCHOOL_NAME = "MIT";

// MAX_STUDENTS = 40;  // ERROR: cannot reassign final variable
```

**Naming Convention:** Constants use `UPPER_SNAKE_CASE`

---

## Control Flow - If Statements

### Syntax

```java
if (condition) {
    // code
} else if (anotherCondition) {
    // code
} else {
    // code
}
```

### Example

```java
int age = 20;

if (age >= 18) {
    System.out.println("Adult");
} else if (age >= 13) {
    System.out.println("Teenager");
} else {
    System.out.println("Child");
}
```

### Comparison Operators

```java
a == b    // Equal to
a != b    // Not equal to
a > b     // Greater than
a < b     // Less than
a >= b    // Greater than or equal
a <= b    // Less than or equal
```

### Logical Operators

```java
&& // AND
|| // OR
!  // NOT

// Examples:
if (age >= 18 && hasLicense) {
    System.out.println("Can drive");
}

if (isWeekend || isHoliday) {
    System.out.println("Day off");
}

if (!isRaining) {
    System.out.println("Go outside");
}
```

---

## Control Flow - Loops

### For Loop (Traditional)

```java
// Syntax: for (initialization; condition; update)
for (int i = 0; i < 5; i++) {
    System.out.println(i);
}
// Output: 0 1 2 3 4
```

### For Loop (Enhanced - For-Each)

```java
String[] names = {"Alice", "Bob", "Charlie"};

for (String name : names) {
    System.out.println(name);
}
```

### While Loop

```java
int count = 0;

while (count < 5) {
    System.out.println(count);
    count++;
}
```

### Do-While Loop

```java
int count = 0;

do {
    System.out.println(count);
    count++;
} while (count < 5);
```

**Difference:** Do-while executes at least once, even if condition is false.

---

## Break and Continue

### Break

```java
// Break - exit loop immediately
for (int i = 0; i < 10; i++) {
    if (i == 5) {
        break;  // Stops at 5
    }
    System.out.println(i);
}
// Output: 0 1 2 3 4
```

### Continue

```java
// Continue - skip current iteration
for (int i = 0; i < 5; i++) {
    if (i == 2) {
        continue;  // Skips 2
    }
    System.out.println(i);
}
// Output: 0 1 3 4
```

---

## Switch Statements

```java
int day = 3;

switch (day) {
    case 1:
        System.out.println("Monday");
        break;
    case 2:
        System.out.println("Tuesday");
        break;
    case 3:
        System.out.println("Wednesday");
        break;
    default:
        System.out.println("Other day");
}
```

**Important:** Don't forget `break`! Without it, execution "falls through" to next case.

---

## Operators

### Arithmetic Operators

```java
int a = 10;
int b = 3;

int sum = a + b;        // 13
int diff = a - b;       // 7
int product = a * b;    // 30
int quotient = a / b;   // 3 (integer division!)
int remainder = a % b;  // 1 (modulo)

// Increment/Decrement
int x = 5;
x++;  // x = 6 (post-increment)
++x;  // x = 7 (pre-increment)
x--;  // x = 6 (post-decrement)
--x;  // x = 5 (pre-decrement)
```

### Assignment Operators

```java
int x = 10;

x += 5;   // x = x + 5  → 15
x -= 3;   // x = x - 3  → 12
x *= 2;   // x = x * 2  → 24
x /= 4;   // x = x / 4  → 6
x %= 4;   // x = x % 4  → 2
```

### Relational Operators

```java
int a = 10;
int b = 20;

boolean equal = (a == b);        // false
boolean notEqual = (a != b);     // true
boolean greater = (a > b);       // false
boolean less = (a < b);          // true
boolean greaterEq = (a >= b);    // false
boolean lessEq = (a <= b);       // true
```

### Logical Operators

```java
boolean x = true;
boolean y = false;

boolean and = x && y;   // false (AND)
boolean or = x || y;    // true (OR)
boolean not = !x;       // false (NOT)

// Short-circuit evaluation
boolean result = (x || checkSomething());  // checkSomething() not called if x is true
```

---

## Input and Output

### Output with System.out

```java
// Print with newline
System.out.println("Hello");
System.out.println("World");
// Output:
// Hello
// World

// Print without newline
System.out.print("Hello ");
System.out.print("World");
// Output: Hello World

// Formatted output
String name = "Alice";
int age = 25;
System.out.printf("Name: %s, Age: %d%n", name, age);
// Output: Name: Alice, Age: 25
```

### Input with Scanner

```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Read string
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();

        // Read integer
        System.out.print("Enter your age: ");
        int age = scanner.nextInt();

        // Read double
        System.out.print("Enter your height: ");
        double height = scanner.nextDouble();

        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Height: " + height);

        scanner.close();  // Always close!
    }
}
```

### Scanner Methods

```java
Scanner scanner = new Scanner(System.in);

String line = scanner.nextLine();      // Read entire line
String word = scanner.next();          // Read single word
int num = scanner.nextInt();           // Read integer
double dec = scanner.nextDouble();     // Read double
boolean flag = scanner.nextBoolean();  // Read boolean

// Check if input available
if (scanner.hasNextInt()) {
    int value = scanner.nextInt();
}
```

---

## Type Conversion

### Widening (Automatic)

```java
int num = 100;
long bigNum = num;      // int → long (automatic)
float decimal = num;    // int → float (automatic)
double big = num;       // int → double (automatic)
```

### Narrowing (Manual Cast)

```java
double decimal = 9.78;
int num = (int) decimal;  // 9 (loses decimal part)

long bigNum = 1000L;
int num2 = (int) bigNum;  // Cast required
```

### String Conversions

```java
// To String
int num = 42;
String str1 = String.valueOf(num);  // "42"
String str2 = Integer.toString(num); // "42"
String str3 = "" + num;              // "42"

// From String
String numStr = "42";
int value = Integer.parseInt(numStr);
double decimal = Double.parseDouble("3.14");
boolean flag = Boolean.parseBoolean("true");
```

---

## Math Operations

### Math Class

```java
// Common operations
double abs = Math.abs(-5.7);        // 5.7
double ceil = Math.ceil(3.2);       // 4.0
double floor = Math.floor(3.8);     // 3.0
double round = Math.round(3.5);     // 4.0

// Power and roots
double power = Math.pow(2, 3);      // 8.0 (2^3)
double sqrt = Math.sqrt(16);        // 4.0
double cbrt = Math.cbrt(27);        // 3.0

// Min and Max
int min = Math.min(5, 10);          // 5
int max = Math.max(5, 10);          // 10

// Random numbers
double random = Math.random();      // Random between 0.0 and 1.0
int dice = (int)(Math.random() * 6) + 1;  // Random 1-6

// Constants
double pi = Math.PI;                // 3.141592653589793
double e = Math.E;                  // 2.718281828459045
```

---

## Common Patterns

### Temperature Converter

```java
public class TemperatureConverter {
    public static double celsiusToFahrenheit(double celsius) {
        return (celsius * 9.0 / 5.0) + 32;
    }

    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32) * 5.0 / 9.0;
    }
}
```

### Even/Odd Checker

```java
public static boolean isEven(int number) {
    return number % 2 == 0;
}

public static boolean isOdd(int number) {
    return number % 2 != 0;
}
```

### Number Range Validator

```java
public static boolean isInRange(int num, int min, int max) {
    return num >= min && num <= max;
}
```

### Simple Calculator

```java
public class Calculator {
    public static double calculate(double a, double b, char operator) {
        switch (operator) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0) {
                    System.out.println("Error: Division by zero");
                    return 0;
                }
                return a / b;
            default:
                System.out.println("Invalid operator");
                return 0;
        }
    }
}
```

---

## Common Mistakes to Avoid

### Mistake 1: Integer Division

```java
int a = 5;
int b = 2;
double result = a / b;  // Result is 2.0, not 2.5!

// Fix: Cast to double
double correct = (double) a / b;  // 2.5
```

### Mistake 2: Comparing Floating Point

```java
double a = 0.1 + 0.2;
if (a == 0.3) {  // Might be false due to precision!
    // ...
}

// Fix: Use threshold
double epsilon = 0.0001;
if (Math.abs(a - 0.3) < epsilon) {
    // ...
}
```

### Mistake 3: Off-by-One Errors

```java
// Print 1 to 10
for (int i = 1; i < 10; i++) {  // WRONG: prints 1-9
    System.out.println(i);
}

for (int i = 1; i <= 10; i++) {  // CORRECT: prints 1-10
    System.out.println(i);
}
```

### Mistake 4: Infinite Loops

```java
int i = 0;
while (i < 10) {
    System.out.println(i);
    // FORGOT: i++;  → Infinite loop!
}
```

---

## Summary

### Key Points to Remember

1. **Types:** Java is statically typed - declare types explicitly
2. **Operators:** Similar to Python/C++ with some differences
3. **Control Flow:** if/else, switch, for, while, do-while
4. **Input:** Use Scanner class for user input
5. **Output:** System.out.println() for printing
6. **Math:** Math class for mathematical operations
7. **Casting:** Sometimes need explicit type conversion
