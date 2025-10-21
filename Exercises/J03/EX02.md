## Exercise 2: Data Type Analyzer

### Objective

Create a program that analyzes a series of numbers and demonstrates deep understanding of primitives, wrappers, type ranges, and collections.

### Requirements

Create a program `DataAnalyzer.java` that:

1. **Prompts the user** to enter numbers (one per line)

   - Allow entering mixed integers and decimals
   - Stop when user enters "done"
   - Must store numbers appropriately (hint: use ArrayList with wrapper)

2. **After all numbers entered**, analyze and display:

   **A. Type Classification:**

   - How many can fit in `byte` range (-128 to 127)
   - How many need `short` range (-32,768 to 32,767)
   - How many need `int` range
   - How many need `long` range
   - How many need `double` (have decimals)

   **B. Basic Statistics:**

   - Count of numbers entered
   - Sum (as double)
   - Average (as double)
   - Minimum value
   - Maximum value

   **C. Special Values:**

   - Count of perfect squares (1, 4, 9, 16, 25, ...)
   - Count of even numbers
   - Count of odd numbers
   - Count of negative numbers

   **D. Type Recommendation:**

   - Suggest the smallest primitive type that can hold ALL values
   - Explain why (range considerations)

3. **Handle edge cases**:
   - Empty list (no numbers entered)
   - Invalid number format
   - Very large or very small numbers
   - Division by zero for average (shouldn't happen, but be safe)

### Example Output

```
=== Data Type Analyzer ===
Enter numbers (one per line, 'done' to finish):
> 127
> 128
> 3.14
> 16
> -50
> 1000000000
> done

--- Analysis Results ---

📊 Type Classification:
  Byte range (-128 to 127): 2 numbers (127, -50)
  Short range (-32,768 to 32,767): 1 number (128)
  Int range: 1 number (16)
  Long range: 1 number (1000000000)
  Requires Double: 1 number (3.14)

📈 Statistics:
  Total numbers: 6
  Sum: 1000000225.14
  Average: 166666704.19
  Minimum: -50.0
  Maximum: 1000000000.0

🔍 Special Values:
  Perfect squares: 1 (16)
  Even numbers: 4
  Odd numbers: 2
  Negative numbers: 1

💡 Type Recommendation:
  Recommended: ArrayList<Double>
  Reason: Contains decimal values (3.14), cannot use integer types

  If all were integers:
    Recommended: ArrayList<Long>
    Reason: Largest value (1000000000) exceeds int range
```

### Example Output (Edge Case - Empty):

```
=== Data Type Analyzer ===
Enter numbers (one per line, 'done' to finish):
> done

⚠️  No numbers entered. Nothing to analyze.
```

### Grading Criteria

- **Input handling**
  - Correctly reads multiple numbers
  - Stops on "done"
  - Stores in appropriate collection (ArrayList with wrapper)
- **Type classification**
  - Correctly identifies which range each number fits
  - Uses proper wrapper constants (Byte.MIN_VALUE, Integer.MAX_VALUE, etc.)
  - Distinguishes integers from decimals
- **Statistics calculation**
  - All calculations correct
  - Proper use of primitive types for calculations
  - Handles edge cases (empty list, single value)
- **Special values detection**
  - Perfect squares detected correctly
  - Even/odd/negative counts accurate
- **Code quality**
  - Clean code structure
  - Good variable names
  - Appropriate comments

---

## Submission Guidelines

1. **File naming**:

   - `TypeConverter.java`
   - `DataAnalyzer.java`
   - `GameScoreManager.java`

2. **Code requirements**:

   - Each file must compile without errors
   - Include your name and date at the top
   - Add comments explaining your logic

3. **Testing**:

   - Test with valid inputs
   - Test with invalid inputs
   - Test edge cases (empty, very large numbers, etc.)

4. **What to submit**:
   - Both `.java` source files
   - A brief text file explaining:
     - Which primitive types you used and why
     - Where you used wrappers and why
     - What control structures you chose and why

---
