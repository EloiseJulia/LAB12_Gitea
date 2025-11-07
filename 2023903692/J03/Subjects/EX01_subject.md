# J02 2: Primitives, Wrappers & Control Structures

## Practical Exercises

## Exercise 1: Type Converter Utility

### Objective

Create a program that converts between different numeric types and demonstrates understanding of primitives, wrappers, and type conversion.

### Requirements

Create a program `TypeConverter.java` that:

1. **Displays a menu** with conversion options:

   ```
   === Type Converter ===
   1. String to Integer
   2. String to Double
   3. Integer to Binary String
   4. Double to Integer (with precision loss warning)
   5. Byte to Hexadecimal String
   6. Check if String is valid number
   7. Exit
   ```

2. **For each option**, implement the following:

   - **Option 1**: Parse a String to Integer

     - Handle invalid input (NumberFormatException)
     - Show the result as both primitive `int` and wrapper `Integer`

   - **Option 2**: Parse a String to Double

     - Handle invalid input
     - Display with 2 decimal places

   - **Option 3**: Convert an integer to binary representation

     - Use `Integer.toBinaryString()`
     - Also show the decimal value

   - **Option 4**: Convert Double to Integer

     - Warn user about potential precision loss
     - Show both the original double and resulting int

   - **Option 5**: Convert a byte to hexadecimal

     - Use `Integer.toHexString()`
     - Handle byte range (-128 to 127)

   - **Option 6**: Check if a String is a valid number

     - Try to parse as Integer, if fails try Double
     - Report if it's a valid integer, valid double, or invalid

   - **Option 7**: Exit the program

3. **Input validation**:
   - Menu choice must be 1-7
   - Handle all potential parsing errors gracefully
   - Use appropriate loop to keep menu running

### Example Output

```
=== Type Converter ===
1. String to Integer
2. String to Double
3. Integer to Binary String
4. Double to Integer (with precision loss warning)
5. Byte to Hexadecimal String
6. Check if String is valid number
7. Exit

Enter your choice: 1
Enter a string to convert to integer: 42
Success!
  Primitive int: 42
  Wrapper Integer: 42
  Can be null: No (primitive) / Yes (wrapper)

Enter your choice: 4
Enter a double value: 3.14159
⚠️  Warning: Converting to int will lose decimal precision!
  Original double: 3.14
  Converted int: 3
  Lost precision: 0.14

Enter your choice: 6
Enter a string to check: 123.45
✓ Valid double number: 123.45
✗ Not a valid integer

Enter your choice: 7
Goodbye!
```

### Grading Criteria

- **Menu and loop structure**
  - Menu displays correctly
  - Loop continues until exit chosen
- **Error handling**
  - All NumberFormatExceptions caught
  - Invalid menu choices handled
  - Appropriate error messages displayed
- **Type conversions**
  - All 6 conversion options work correctly
  - Proper use of wrapper methods (parseInt, parseDouble, etc.)
  - Correct casting where needed
- **Code quality**
  - Clear variable names
  - Proper use of primitives vs wrappers
  - Clean, readable code structure

---
