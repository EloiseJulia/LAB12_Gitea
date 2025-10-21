## Exercise 02: Grade Statistics Calculator

### Description

Create a program that calculates statistics for a student's grades across multiple subjects.

### Requirements

1. Ask the user: **"How many subjects?"**

2. For each subject, ask the user to enter a grade (0-100)

3. Store all grades in an array

4. Calculate and display:

   - **Highest grade**
   - **Lowest grade**
   - **Average grade** (2 decimal places)
   - **Number of passing grades** (>= 60)
   - **Number of failing grades** (< 60)
   - **Overall status:** "PASS" if average >= 60, "FAIL" otherwise

5. Display all grades entered

### Input Validation

- Reject grades outside the range 0-100
- Ask user to re-enter invalid grades

### Expected Output Example

```
How many subjects? 5

Enter grade for subject 1: 85
Enter grade for subject 2: 92
Enter grade for subject 3: 58
Enter grade for subject 4: 76
Enter grade for subject 5: 105
Invalid grade! Must be between 0 and 100.
Enter grade for subject 5: 88

=== Grade Statistics ===
All grades: 85, 92, 58, 76, 88

Highest grade: 92
Lowest grade: 58
Average grade: 79.80

Passing grades (>= 60): 4
Failing grades (< 60): 1

Overall Status: PASS
```

### Hints

- Use an array to store grades: `int[] grades = new int[numSubjects];`
- Use a `for` loop to collect grades
- Use another `for` loop to calculate statistics
- Track highest/lowest using variables that update in the loop
- Count passing/failing grades with an `if` statement inside the loop

### Key Concepts to Practice

- Arrays
- For loops
- If-else conditions
- Variables and accumulation
- Input validation with while loop

---
