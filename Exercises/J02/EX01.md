# Java Exercises J01 - Fundamentals Practice

## Variables, Types, Loops, and Conditions

---

## Directory Structure

Create the following folder structure:

```
student_id/
└── EX/
    └── J01/
        ├── EX01/
        │   └── (Maven project files)
        ├── EX02/
        │   └── (Maven project files)
        └── EX03/
            └── (Maven project files)
```

**Important:** Replace `student_id` with your actual student ID!

---

## Setup Instructions

For **each exercise**, you will create a **separate Maven project**:

1. Open VSCode
2. Press `Ctrl+Shift+P` (Windows/Linux) or `Cmd+Shift+P` (Mac)
3. Type: **"Java: Create Java Project"**
4. Select: **"Maven"**
5. Select: **"maven-archetype-quickstart"**
6. Configure:
   - **Group ID:** `com.student` (use this for all exercises)
   - **Artifact ID:** `ex01` (change to `ex02`, `ex03` for other exercises)
   - **Version:** Press Enter (default)
7. **Save location:** Navigate to `student_id/Exercises/J01/EX01/` (adjust for each exercise)

---

## Exercise 01: Temperature Converter

### Description

Create a program that converts temperatures between Celsius and Fahrenheit.

### Requirements

1. Display a menu with three options:

   - Convert Celsius to Fahrenheit
   - Convert Fahrenheit to Celsius
   - Exit

2. Based on user choice:

   - Ask for the temperature value
   - Perform the conversion
   - Display the result with 2 decimal places
   - Return to menu (unless user chooses Exit)

3. Handle invalid menu choices

### Formulas

- **Celsius to Fahrenheit:** `F = (C × 9/5) + 32`
- **Fahrenheit to Celsius:** `C = (F - 32) × 5/9`

### Expected Output Example

```
=== Temperature Converter ===
1. Celsius to Fahrenheit
2. Fahrenheit to Celsius
3. Exit
Enter your choice: 1

Enter temperature in Celsius: 25
25.00°C = 77.00°F

=== Temperature Converter ===
1. Celsius to Fahrenheit
2. Fahrenheit to Celsius
3. Exit
Enter your choice: 2

Enter temperature in Fahrenheit: 77
77.00°F = 25.00°C

=== Temperature Converter ===
1. Celsius to Fahrenheit
2. Fahrenheit to Celsius
3. Exit
Enter your choice: 3

Goodbye!
```

### Hints

- Use `Scanner` class for user input
- Use a `while` loop to keep the menu running
- Use `if-else` or `switch` for menu choices
- Use `String.format("%.2f", value)` for formatting decimals
- Remember to import: `import java.util.Scanner;`

### Starter Code Structure

**File location:** `student_id/Exercises/J01/EX01/src/main/java/com/student/Main.java`

```java
package com.student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Your code here
    }
}
```

---

---

## Questions?

If you're stuck:

1. **First:** Try to debug yourself (use print statements!)
2. **Second:** Search online for similar problems
3. **Third:** Ask classmates (collaboration is encouraged for understanding, not copying!)

**Bad Question:** "EX03 doesn't work. Please fix it."

---

## Academic Integrity Reminder

- You may discuss **concepts** and **approaches** with classmates
- You may search online for **syntax** and **examples**
- You **MUST write your own code**
- Copying code from classmates or online sources is **plagiarism**

**Remember:** The goal is to LEARN, not just to complete. Struggling is part of the learning process!

---

## Good luck! 🚀

Remember: These exercises are designed to help you master the fundamentals. Take your time, experiment, and learn from your mistakes!
