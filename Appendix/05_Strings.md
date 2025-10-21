# Introduction to Java - Part 5

## Working with Strings

---

## String Basics

### Important Difference from Python and C++

**Python:**

```python
name = "Alice"
first_char = name[0]  # 'A'
length = len(name)    # 5
```

**C++:**

```cpp
std::string name = "Alice";
char firstChar = name[0];     // 'A'
int length = name.length();   // 5
```

**Java:**

```java
String name = "Alice";
char firstChar = name.charAt(0);  // 'A' - Must use method!
int length = name.length();       // 5
```

**Critical:** Java strings do NOT support direct indexing with `[]`

---

## Common String Methods

### Length and Access

```java
String text = "Hello World";

// Length
int len = text.length();  // 11

// Character access
char first = text.charAt(0);              // 'H'
char last = text.charAt(text.length() - 1);  // 'd'
```

### Case Conversion

```java
String text = "Hello World";

String upper = text.toUpperCase();  // "HELLO WORLD"
String lower = text.toLowerCase();  // "hello world"
```

### Checking Content

```java
String text = "Hello World";

boolean starts = text.startsWith("Hello");  // true
boolean ends = text.endsWith("World");      // true
boolean contains = text.contains("lo");     // true
boolean empty = text.isEmpty();             // false
```

### Substring

```java
String text = "Hello World";

String sub1 = text.substring(0, 5);   // "Hello"
String sub2 = text.substring(6);      // "World"
```

**Note:** `substring(start, end)` - end is exclusive!

### Finding

```java
String text = "Hello World";

int index = text.indexOf("o");          // 4 (first occurrence)
int lastIndex = text.lastIndexOf("o");  // 7 (last occurrence)
int notFound = text.indexOf("xyz");     // -1 (not found)
```

### Replacing

```java
String text = "Hello World";

String replaced = text.replace("World", "Java");  // "Hello Java"
String removed = text.replace(" ", "");           // "HelloWorld"
String replaceFirst = text.replaceFirst("l", "L"); // "HeLlo World"
```

### Trimming

```java
String padded = "  Hello World  ";
String trimmed = padded.trim();  // "Hello World"
```

### Splitting

```java
String csv = "apple,banana,cherry";
String[] fruits = csv.split(",");
// fruits = ["apple", "banana", "cherry"]

String sentence = "Hello World Java";
String[] words = sentence.split(" ");
// words = ["Hello", "World", "Java"]
```

---

## String Concatenation

### Method 1: + Operator

```java
String first = "Hello";
String second = "World";
String result = first + " " + second;  // "Hello World"

// Multiple concatenations
String message = "Age: " + 25 + ", Name: " + "Alice";
```

### Method 2: String.format

```java
String name = "Alice";
int age = 25;
String message = String.format("Name: %s, Age: %d", name, age);
// "Name: Alice, Age: 25"

// Common format specifiers:
// %s - String
// %d - integer
// %f - float/double
// %.2f - float with 2 decimal places

double price = 19.99;
String formatted = String.format("Price: $%.2f", price);
// "Price: $19.99"
```

### Method 3: StringBuilder (Efficient)

```java
StringBuilder sb = new StringBuilder();
sb.append("Hello");
sb.append(" ");
sb.append("World");
String result = sb.toString();  // "Hello World"

// Method chaining
String result2 = new StringBuilder()
    .append("Name: ")
    .append("Alice")
    .append(", Age: ")
    .append(25)
    .toString();
```

**Performance Note:** Use `StringBuilder` when concatenating many strings in a loop!

### When to Use Each Method

```java
// + operator: Simple concatenation
String greeting = "Hello " + name;

// String.format: Complex formatting
String message = String.format("Total: $%.2f (%.1f%%)", total, discount);

// StringBuilder: Loop concatenation
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i).append(" ");
}
String numbers = sb.toString();
```

---

## String Comparison

### Wrong Way (DON'T DO THIS!)

```java
String a = "hello";
String b = "hello";

if (a == b) {  // WRONG! Compares memory addresses
    // Might work sometimes, but unreliable!
}
```

### Right Way

```java
String a = "hello";
String b = "hello";

if (a.equals(b)) {  // CORRECT! Compares content
    System.out.println("Strings are equal");
}

// Case-insensitive comparison
if (a.equalsIgnoreCase(b)) {
    System.out.println("Equal (ignoring case)");
}
```

**Important:** Always use `.equals()` to compare strings, never `==`

### Why == Doesn't Work

```java
String s1 = "hello";
String s2 = new String("hello");

System.out.println(s1 == s2);        // false (different objects)
System.out.println(s1.equals(s2));   // true (same content)
```

---

## String Immutability

**Strings in Java are IMMUTABLE - they cannot be changed!**

```java
String text = "Hello";
text.toUpperCase();
System.out.println(text);  // Still "Hello"!

// Must capture the result
text = text.toUpperCase();
System.out.println(text);  // "HELLO"
```

### Why Immutability Matters

```java
String original = "Hello";
String modified = original.replace("H", "J");

System.out.println(original);  // "Hello" - unchanged
System.out.println(modified);  // "Jello" - new string
```

**Every string operation creates a NEW string!**

---

## Common String Operations

### Checking Empty Strings

```java
String text = "";

// Check if empty
if (text.isEmpty()) {
    System.out.println("String is empty");
}

// Check if null or empty
if (text == null || text.isEmpty()) {
    System.out.println("String is null or empty");
}

// Check if blank (empty or whitespace)
String whitespace = "   ";
if (whitespace.isBlank()) {  // Java 11+
    System.out.println("String is blank");
}
```

### Repeating Strings

```java
// Java 11+
String repeated = "Ha".repeat(3);  // "HaHaHa"
```

### Joining Strings

```java
String[] words = {"Hello", "World", "Java"};
String joined = String.join(" ", words);
// "Hello World Java"

String csv = String.join(",", words);
// "Hello,World,Java"
```

### Converting to String

```java
// Primitives to String
int num = 42;
String str1 = String.valueOf(num);  // "42"
String str2 = Integer.toString(num); // "42"
String str3 = "" + num;              // "42" (concatenation trick)

// Arrays to String
int[] numbers = {1, 2, 3};
String arrayStr = Arrays.toString(numbers);  // "[1, 2, 3]"
```

### Converting from String

```java
String numStr = "42";
String decimalStr = "3.14";

int num = Integer.parseInt(numStr);        // 42
double decimal = Double.parseDouble(decimalStr);  // 3.14

// Handle exceptions
try {
    int invalid = Integer.parseInt("abc");
} catch (NumberFormatException e) {
    System.out.println("Invalid number format");
}
```

---

## Character Methods

```java
char ch = 'A';

// Check character type
boolean isLetter = Character.isLetter(ch);     // true
boolean isDigit = Character.isDigit(ch);       // false
boolean isWhitespace = Character.isWhitespace(' '); // true
boolean isUpperCase = Character.isUpperCase(ch);    // true
boolean isLowerCase = Character.isLowerCase(ch);    // false

// Convert case
char lower = Character.toLowerCase(ch);  // 'a'
char upper = Character.toUpperCase('b'); // 'B'
```

---

## StringBuilder vs String

### String (Immutable)

```java
String result = "";
for (int i = 0; i < 1000; i++) {
    result += i + " ";  // Creates 1000 new String objects!
}
// SLOW - avoid in loops!
```

### StringBuilder (Mutable)

```java
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i).append(" ");  // Modifies same object
}
String result = sb.toString();
// FAST - use in loops!
```

### StringBuilder Methods

```java
StringBuilder sb = new StringBuilder("Hello");

sb.append(" World");        // "Hello World"
sb.insert(5, ",");          // "Hello, World"
sb.delete(5, 6);            // "Hello World"
sb.reverse();               // "dlroW olleH"
sb.replace(0, 5, "Goodbye"); // "Goodbye olleH"

String result = sb.toString();
```

---

## Practical Examples

### Palindrome Checker

```java
public static boolean isPalindrome(String text) {
    text = text.toLowerCase().replaceAll("[^a-z]", "");
    int left = 0;
    int right = text.length() - 1;

    while (left < right) {
        if (text.charAt(left) != text.charAt(right)) {
            return false;
        }
        left++;
        right--;
    }
    return true;
}

// Usage:
boolean result = isPalindrome("A man, a plan, a canal: Panama");
// true
```

### Word Counter

```java
public static int countWords(String text) {
    if (text == null || text.trim().isEmpty()) {
        return 0;
    }
    String[] words = text.trim().split("\\s+");
    return words.length;
}

// Usage:
int count = countWords("Hello World Java");  // 3
```

### Email Validator

```java
public static boolean isValidEmail(String email) {
    if (email == null || email.isEmpty()) {
        return false;
    }

    int atIndex = email.indexOf('@');
    int dotIndex = email.lastIndexOf('.');

    return atIndex > 0 &&
           dotIndex > atIndex + 1 &&
           dotIndex < email.length() - 1;
}

// Usage:
boolean valid = isValidEmail("user@example.com");  // true
```

### String Reverser

```java
public static String reverse(String text) {
    StringBuilder sb = new StringBuilder(text);
    return sb.reverse().toString();
}

// Or using loop:
public static String reverseManual(String text) {
    StringBuilder sb = new StringBuilder();
    for (int i = text.length() - 1; i >= 0; i--) {
        sb.append(text.charAt(i));
    }
    return sb.toString();
}
```

---

## String Best Practices

### 1. Use equals() for Comparison

```java
// GOOD
if (name.equals("Alice")) { }

// BAD
if (name == "Alice") { }
```

### 2. Check for null Before Operations

```java
// GOOD
if (text != null && text.isEmpty()) { }

// BAD - NullPointerException!
if (text.isEmpty()) { }
```

### 3. Use StringBuilder in Loops

```java
// GOOD
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i);
}

// BAD - very slow!
String result = "";
for (int i = 0; i < 1000; i++) {
    result += i;
}
```

### 4. Use String Constants

```java
// GOOD
public static final String WELCOME_MESSAGE = "Welcome!";

// Use it
System.out.println(WELCOME_MESSAGE);
```

---

## Advanced String Topics

### String Pool

**Java optimizes strings using a string pool:**

```java
String s1 = "hello";        // Created in string pool
String s2 = "hello";        // Reuses from pool
String s3 = new String("hello");  // Creates new object

System.out.println(s1 == s2);  // true (same reference)
System.out.println(s1 == s3);  // false (different objects)
System.out.println(s1.equals(s3));  // true (same content)
```

### String Interning

```java
String s1 = new String("hello");
String s2 = new String("hello");

System.out.println(s1 == s2);  // false

// Intern puts string in pool
String s3 = s1.intern();
String s4 = s2.intern();

System.out.println(s3 == s4);  // true (both from pool)
```

---

## String Performance Tips

### 1. Use StringBuilder for Loops

```java
// BAD - creates many String objects
String result = "";
for (int i = 0; i < 1000; i++) {
    result += i + " ";  // Very slow!
}

// GOOD - uses mutable StringBuilder
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i).append(" ");
}
String result = sb.toString();
```

### 2. Use equals() for Comparison

```java
// WRONG
if (name == "Alice") { }

// CORRECT
if (name.equals("Alice")) { }
```

### 3. Check for null Before Operations

```java
// WRONG - NullPointerException risk
if (text.isEmpty()) { }

// CORRECT
if (text != null && !text.isEmpty()) { }

// Or use Java 11+
if (text != null && !text.isBlank()) { }
```

### 4. Use String.format for Complex Formatting

```java
// BAD - hard to read
String message = "Name: " + name + ", Age: " + age + ", City: " + city;

// GOOD - clear and maintainable
String message = String.format("Name: %s, Age: %d, City: %s", name, age, city);
```

---

## Real-World String Examples

### Example 1: Email Validator

```java
public class EmailValidator {

    public static boolean isValidEmail(String email) {
        // Check for null or empty
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        // Check basic structure
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');

        // @ must exist and not be first
        if (atIndex <= 0) {
            return false;
        }

        // . must exist after @ and not be last
        if (dotIndex <= atIndex + 1 || dotIndex >= email.length() - 1) {
            return false;
        }

        // No spaces allowed
        if (email.contains(" ")) {
            return false;
        }

        return true;
    }

    public static void main(String[] args) {
        System.out.println(isValidEmail("user@example.com"));     // true
        System.out.println(isValidEmail("invalid.email"));        // false
        System.out.println(isValidEmail("@example.com"));         // false
        System.out.println(isValidEmail("user@.com"));            // false
        System.out.println(isValidEmail("user @example.com"));    // false
    }
}
```

### Example 2: URL Parser

```java
public class URLParser {

    public static String getProtocol(String url) {
        int index = url.indexOf("://");
        if (index == -1) {
            return null;
        }
        return url.substring(0, index);
    }

    public static String getDomain(String url) {
        int protocolEnd = url.indexOf("://");
        if (protocolEnd == -1) {
            protocolEnd = -3;  // Start from beginning
        }

        String withoutProtocol = url.substring(protocolEnd + 3);
        int pathStart = withoutProtocol.indexOf('/');

        if (pathStart == -1) {
            return withoutProtocol;
        }
        return withoutProtocol.substring(0, pathStart);
    }

    public static String getPath(String url) {
        int protocolEnd = url.indexOf("://");
        String withoutProtocol = url.substring(protocolEnd + 3);
        int pathStart = withoutProtocol.indexOf('/');

        if (pathStart == -1) {
            return "/";
        }
        return withoutProtocol.substring(pathStart);
    }

    public static void main(String[] args) {
        String url = "https://www.example.com/path/to/page";

        System.out.println("Protocol: " + getProtocol(url));  // https
        System.out.println("Domain: " + getDomain(url));      // www.example.com
        System.out.println("Path: " + getPath(url));          // /path/to/page
    }
}
```

### Example 3: Text Analyzer

```java
public class TextAnalyzer {

    public static int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String[] words = text.trim().split("\\s+");
        return words.length;
    }

    public static int countVowels(String text) {
        if (text == null) {
            return 0;
        }

        String vowels = "aeiouAEIOU";
        int count = 0;

        for (int i = 0; i < text.length(); i++) {
            if (vowels.indexOf(text.charAt(i)) != -1) {
                count++;
            }
        }
        return count;
    }

    public static int countConsonants(String text) {
        if (text == null) {
            return 0;
        }

        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c) && "aeiouAEIOU".indexOf(c) == -1) {
                count++;
            }
        }
        return count;
    }

    public static String getMostCommonWord(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        String[] words = text.toLowerCase().split("\\s+");
        String mostCommon = words[0];
        int maxCount = 0;

        for (String word : words) {
            int count = 0;
            for (String w : words) {
                if (w.equals(word)) {
                    count++;
                }
            }
            if (count > maxCount) {
                maxCount = count;
                mostCommon = word;
            }
        }

        return mostCommon;
    }

    public static void main(String[] args) {
        String text = "The quick brown fox jumps over the lazy dog";

        System.out.println("Words: " + countWords(text));
        System.out.println("Vowels: " + countVowels(text));
        System.out.println("Consonants: " + countConsonants(text));
        System.out.println("Most common: " + getMostCommonWord(text));
    }
}
```

### Example 4: Password Strength Checker

```java
public class PasswordChecker {

    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (specialChars.indexOf(c) != -1) {
                hasSpecial = true;
            }
        }

        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    public static String getPasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            return "Weak";
        }

        int score = 0;

        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;

        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*()].*")) score++;

        if (score <= 2) return "Weak";
        if (score <= 4) return "Medium";
        return "Strong";
    }

    public static void main(String[] args) {
        String[] passwords = {
            "password",
            "Password1",
            "Pass@123",
            "MyP@ssw0rd!"
        };

        for (String pwd : passwords) {
            System.out.println(pwd + ": " + getPasswordStrength(pwd));
            System.out.println("  Strong? " + isStrongPassword(pwd));
        }
    }
}
```

---

## Regular Expressions (Preview)

**Regular expressions (regex) are powerful for string matching:**

```java
// Check if string matches pattern
String email = "user@example.com";
boolean isEmail = email.matches("[a-zA-Z0-9]+@[a-zA-Z0-9]+\\.[a-zA-Z]{2,}");

// Replace using pattern
String text = "Hello 123 World 456";
String onlyLetters = text.replaceAll("[0-9]", "");  // "Hello  World "

// Split using pattern
String csv = "apple,banana,  cherry,  orange";
String[] fruits = csv.split("\\s*,\\s*");  // Splits by comma with optional spaces
```

**Note:** Regular expressions are an advanced topic we'll cover later!

---

## Common String Patterns

### Pattern 1: Capitalize First Letter

```java
public static String capitalize(String text) {
    if (text == null || text.isEmpty()) {
        return text;
    }
    return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
}

// "hello" → "Hello"
```

### Pattern 2: Title Case

```java
public static String toTitleCase(String text) {
    if (text == null || text.isEmpty()) {
        return text;
    }

    String[] words = text.toLowerCase().split(" ");
    StringBuilder result = new StringBuilder();

    for (String word : words) {
        if (!word.isEmpty()) {
            result.append(Character.toUpperCase(word.charAt(0)))
                  .append(word.substring(1))
                  .append(" ");
        }
    }

    return result.toString().trim();
}

// "hello world" → "Hello World"
```

### Pattern 3: Remove Extra Spaces

```java
public static String removeExtraSpaces(String text) {
    if (text == null) {
        return null;
    }
    return text.trim().replaceAll("\\s+", " ");
}

// "hello    world" → "hello world"
```

### Pattern 4: Count Character Occurrences

```java
public static int countChar(String text, char target) {
    if (text == null) {
        return 0;
    }

    int count = 0;
    for (int i = 0; i < text.length(); i++) {
        if (text.charAt(i) == target) {
            count++;
        }
    }
    return count;
}
```

---

## Summary

### Key Concepts

1. **Strings are immutable** - operations create new strings
2. **Use `.equals()`** for comparison, not `==`
3. **charAt() for access** - no bracket notation
4. **StringBuilder for efficiency** - when building strings in loops
5. **Always check for null** before string operations
6. **String pool optimization** - literal strings are cached

### Essential Methods

| Method                  | Purpose           | Example                  |
| ----------------------- | ----------------- | ------------------------ |
| `length()`              | Get length        | `text.length()`          |
| `charAt(i)`             | Get character     | `text.charAt(0)`         |
| `substring(start, end)` | Extract part      | `text.substring(0, 5)`   |
| `equals()`              | Compare content   | `text.equals("hello")`   |
| `contains()`            | Check if contains | `text.contains("lo")`    |
| `indexOf()`             | Find position     | `text.indexOf("l")`      |
| `replace()`             | Replace text      | `text.replace("a", "b")` |
| `split()`               | Split into array  | `text.split(",")`        |
| `trim()`                | Remove whitespace | `text.trim()`            |
| `toUpperCase()`         | Convert to upper  | `text.toUpperCase()`     |
| `toLowerCase()`         | Convert to lower  | `text.toLowerCase()`     |

---

## Next Steps

In Part 6, we'll cover:

- Arrays in detail
- Creating and manipulating arrays
- Multi-dimensional arrays
- Common array algorithms

**Continue to Part 6: Arrays**
