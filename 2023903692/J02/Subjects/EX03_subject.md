## Exercise 03: Number Pattern Generator

### Description

Create a program that generates various number patterns based on user input.

### Requirements

1. Display a menu with five pattern options:

   - **Pattern 1:** Right-aligned triangle
   - **Pattern 2:** Left-aligned triangle
   - **Pattern 3:** Pyramid
   - **Pattern 4:** Diamond
   - **Exit**

2. For patterns 1-4:

   - Ask user: **"Enter number of rows:"** (between 1 and 10)
   - Validate input
   - Generate and display the pattern
   - Return to menu

3. Loop until user chooses Exit

### Pattern Details

**Pattern 1: Right-aligned triangle (5 rows)**

```
    1
   12
  123
 1234
12345
```

**Pattern 2: Left-aligned triangle (5 rows)**

```
1
12
123
1234
12345
```

**Pattern 3: Pyramid (5 rows)**

```
    1
   121
  12321
 1234321
123454321
```

**Pattern 4: Diamond (5 rows for top half)**

```
    1
   121
  12321
 1234321
123454321
 1234321
  12321
   121
    1
```

### Expected Output Example

```
=== Pattern Generator ===
1. Right-aligned triangle
2. Left-aligned triangle
3. Pyramid
4. Diamond
5. Exit
Enter your choice: 1

Enter number of rows (1-10): 5

    1
   12
  123
 1234
12345

=== Pattern Generator ===
1. Right-aligned triangle
2. Left-aligned triangle
3. Pyramid
4. Diamond
5. Exit
Enter your choice: 3

Enter number of rows (1-10): 4

   1
  121
 12321
1234321

=== Pattern Generator ===
1. Right-aligned triangle
2. Left-aligned triangle
3. Pyramid
4. Diamond
5. Exit
Enter your choice: 5

Goodbye!
```

### Hints

**General approach:**

- Use **nested loops** (loop inside a loop)
- Outer loop = rows
- Inner loops = spaces and numbers

**For Pattern 1 (Right-aligned triangle):**

```java
for (int row = 1; row <= numRows; row++) {
    // Print spaces (decreasing)
    // Print numbers (increasing)
    // Print newline
}
```

**For Pattern 3 (Pyramid):**

```java
for (int row = 1; row <= numRows; row++) {
    // Print spaces
    // Print ascending numbers (1 to row)
    // Print descending numbers (row-1 to 1)
    // Print newline
}
```

**For Pattern 4 (Diamond):**

- Generate pyramid (top half)
- Generate inverted pyramid (bottom half)
- Use two separate loops

### Key Concepts to Practice

- Nested loops
- Pattern recognition
- String building with loops
- Mathematical relationships (spaces vs numbers)
- Menu-driven programs

---

