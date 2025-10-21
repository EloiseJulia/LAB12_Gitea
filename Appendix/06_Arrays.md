# Introduction to Java - Part 6

## Arrays in Java

---

## What is an Array?

An array is a **fixed-size collection** of elements of the **same type**.

### Key Characteristics

- Fixed size (cannot grow or shrink)
- Elements of same type
- Indexed starting at 0
- Stored in contiguous memory

---

## Creating Arrays

### Method 1: Declare and Initialize

```java
int[] numbers = {1, 2, 3, 4, 5};
String[] names = {"Alice", "Bob", "Charlie"};
double[] prices = {9.99, 19.99, 29.99};
```

### Method 2: Declare Size, Then Assign

```java
int[] scores = new int[5];  // Creates array of 5 ints (all 0)
scores[0] = 85;
scores[1] = 92;
scores[2] = 78;
scores[3] = 90;
scores[4] = 88;
```

### Method 3: Declare First, Initialize Later

```java
String[] cities;
cities = new String[]{"Paris", "London", "Tokyo"};
```

### Default Values

```java
int[] numbers = new int[3];     // {0, 0, 0}
boolean[] flags = new boolean[3]; // {false, false, false}
String[] names = new String[3];  // {null, null, null}
```

---

## Accessing Array Elements

```java
String[] fruits = {"apple", "banana", "cherry"};

// Access by index
String first = fruits[0];   // "apple"
String last = fruits[2];    // "cherry"

// Modify element
fruits[1] = "blueberry";    // ["apple", "blueberry", "cherry"]

// Array length (property, not method!)
int size = fruits.length;   // 3 (no parentheses!)
```

**Important:** Array length is a **property** (`array.length`), not a method!

---

## Iterating Through Arrays

### Traditional For Loop

```java
int[] numbers = {10, 20, 30, 40, 50};

for (int i = 0; i < numbers.length; i++) {
    System.out.println(numbers[i]);
}
```

### Enhanced For Loop (For-Each)

```java
int[] numbers = {10, 20, 30, 40, 50};

for (int num : numbers) {
    System.out.println(num);
}
```

### When to Use Each

- **Traditional:** Need index, modify elements
- **Enhanced:** Just read values, cleaner syntax

---

## Array Operations

### Printing Arrays

```java
int[] numbers = {5, 2, 8, 1, 9};

// BAD - prints memory address
System.out.println(numbers);  // [I@15db9742

// GOOD - prints content
System.out.println(Arrays.toString(numbers));  // [5, 2, 8, 1, 9]
```

**Remember:** Must import `java.util.Arrays`

### Sorting Arrays

```java
int[] numbers = {5, 2, 8, 1, 9};

Arrays.sort(numbers);
System.out.println(Arrays.toString(numbers));  // [1, 2, 5, 8, 9]

// String arrays
String[] names = {"Charlie", "Alice", "Bob"};
Arrays.sort(names);
System.out.println(Arrays.toString(names));  // [Alice, Bob, Charlie]
```

### Filling Arrays

```java
int[] numbers = new int[5];
Arrays.fill(numbers, 10);
System.out.println(Arrays.toString(numbers));  // [10, 10, 10, 10, 10]

// Fill partial array
Arrays.fill(numbers, 1, 4, 99);  // Fill index 1-3
// [10, 99, 99, 99, 10]
```

### Copying Arrays

```java
int[] original = {1, 2, 3, 4, 5};

// Method 1: Arrays.copyOf
int[] copy1 = Arrays.copyOf(original, original.length);

// Method 2: Arrays.copyOfRange
int[] copy2 = Arrays.copyOfRange(original, 1, 4);  // [2, 3, 4]

// Method 3: clone
int[] copy3 = original.clone();
```

### Comparing Arrays

```java
int[] arr1 = {1, 2, 3};
int[] arr2 = {1, 2, 3};

// WRONG - compares references
System.out.println(arr1 == arr2);  // false

// CORRECT - compares content
System.out.println(Arrays.equals(arr1, arr2));  // true
```

### Searching Arrays

```java
int[] numbers = {1, 3, 5, 7, 9};

// Binary search (array must be sorted!)
int index = Arrays.binarySearch(numbers, 5);  // 2
int notFound = Arrays.binarySearch(numbers, 4);  // Negative value
```

---

## Multi-dimensional Arrays

### 2D Arrays (Matrix)

```java
// Create and initialize
int[][] matrix = {
    {1, 2, 3},
    {4, 5, 6},
    {7, 8, 9}
};

// Access element
int value = matrix[1][2];  // 6 (row 1, column 2)

// Create empty 2D array
int[][] grid = new int[3][4];  // 3 rows, 4 columns
```

### Iterating 2D Arrays

```java
int[][] matrix = {
    {1, 2, 3},
    {4, 5, 6},
    {7, 8, 9}
};

// Nested loop
for (int i = 0; i < matrix.length; i++) {
    for (int j = 0; j < matrix[i].length; j++) {
        System.out.print(matrix[i][j] + " ");
    }
    System.out.println();
}

// Enhanced for loop
for (int[] row : matrix) {
    for (int value : row) {
        System.out.print(value + " ");
    }
    System.out.println();
}
```

### Jagged Arrays

```java
// Arrays with different row lengths
int[][] jagged = {
    {1, 2},
    {3, 4, 5},
    {6, 7, 8, 9}
};

System.out.println(jagged[0].length);  // 2
System.out.println(jagged[1].length);  // 3
System.out.println(jagged[2].length);  // 4
```

---

## Common Array Algorithms

### Find Maximum

```java
public static int findMax(int[] arr) {
    int max = arr[0];
    for (int num : arr) {
        if (num > max) {
            max = num;
        }
    }
    return max;
}
```

### Find Minimum

```java
public static int findMin(int[] arr) {
    int min = arr[0];
    for (int num : arr) {
        if (num < min) {
            min = num;
        }
    }
    return min;
}
```

### Calculate Sum

```java
public static int sum(int[] arr) {
    int total = 0;
    for (int num : arr) {
        total += num;
    }
    return total;
}
```

### Calculate Average

```java
public static double average(int[] arr) {
    return (double) sum(arr) / arr.length;
}
```

### Search (Linear)

```java
public static int linearSearch(int[] arr, int target) {
    for (int i = 0; i < arr.length; i++) {
        if (arr[i] == target) {
            return i;  // Return index
        }
    }
    return -1;  // Not found
}
```

### Reverse Array

```java
public static void reverse(int[] arr) {
    int left = 0;
    int right = arr.length - 1;

    while (left < right) {
        // Swap elements
        int temp = arr[left];
        arr[left] = arr[right];
        arr[right] = temp;

        left++;
        right--;
    }
}
```

### Count Occurrences

```java
public static int countOccurrences(int[] arr, int target) {
    int count = 0;
    for (int num : arr) {
        if (num == target) {
            count++;
        }
    }
    return count;
}
```

---

## Array Limitations

### Fixed Size

```java
String[] names = {"Alice", "Bob"};
// names.add("Charlie");  // ERROR! Arrays don't have add()

// To add element, must create new array
String[] newNames = new String[3];
newNames[0] = names[0];
newNames[1] = names[1];
newNames[2] = "Charlie";
```

### Cannot Shrink

```java
// Can't remove elements - only set to null
String[] names = {"Alice", "Bob", "Charlie"};
names[1] = null;  // {"Alice", null, "Charlie"}
// Array still has length 3!
```

**Solution:** Use `ArrayList` for dynamic sizing!

---

## Array vs ArrayList Comparison

| Feature         | Array        | ArrayList                 |
| --------------- | ------------ | ------------------------- |
| **Size**        | Fixed        | Dynamic                   |
| **Syntax**      | `int[] arr`  | `ArrayList<Integer> list` |
| **Access**      | `arr[0]`     | `list.get(0)`             |
| **Length**      | `arr.length` | `list.size()`             |
| **Modify**      | `arr[0] = 5` | `list.set(0, 5)`          |
| **Add**         | Cannot       | `list.add(5)`             |
| **Remove**      | Cannot       | `list.remove(0)`          |
| **Primitives**  | Yes          | No (use wrappers)         |
| **Performance** | Faster       | Slightly slower           |

---

## Varargs (Variable Arguments)

**Pass variable number of arguments to a method:**

```java
public static int sum(int... numbers) {
    int total = 0;
    for (int num : numbers) {
        total += num;
    }
    return total;
}

// Usage:
int result1 = sum(1, 2, 3);           // 6
int result2 = sum(1, 2, 3, 4, 5);     // 15
int result3 = sum(10);                // 10
```

**Behind the scenes:** Varargs creates an array!

---

## Practical Examples

### Grade Statistics

```java
public class GradeStats {
    public static void analyzeGrades(int[] grades) {
        int sum = 0;
        int max = grades[0];
        int min = grades[0];

        for (int grade : grades) {
            sum += grade;
            if (grade > max) max = grade;
            if (grade < min) min = grade;
        }

        double average = (double) sum / grades.length;

        System.out.println("Average: " + average);
        System.out.println("Highest: " + max);
        System.out.println("Lowest: " + min);
    }
}
```

### Array Rotation

```java
public static void rotateRight(int[] arr, int positions) {
    int n = arr.length;
    positions = positions % n;  // Handle positions > length

    reverse(arr, 0, n - 1);
    reverse(arr, 0, positions - 1);
    reverse(arr, positions, n - 1);
}

private static void reverse(int[] arr, int start, int end) {
    while (start < end) {
        int temp = arr[start];
        arr[start] = arr[end];
        arr[end] = temp;
        start++;
        end--;
    }
}
```

---

## Advanced Array Concepts

### Arrays.asList() - Array to List

```java
String[] array = {"apple", "banana", "cherry"};

// Convert to List (fixed-size)
List<String> list = Arrays.asList(array);

// CANNOT add or remove
// list.add("orange");  // UnsupportedOperationException!

// CAN modify existing elements
list.set(0, "apricot");

// To get modifiable list
List<String> modifiableList = new ArrayList<>(Arrays.asList(array));
modifiableList.add("orange");  // Now this works!
```

### Array Cloning

```java
int[] original = {1, 2, 3, 4, 5};

// Shallow copy
int[] copy = original.clone();

// Modify copy doesn't affect original
copy[0] = 99;
System.out.println(original[0]);  // Still 1
```

**Warning:** For arrays of objects, clone() creates shallow copy!

```java
String[] original = {"apple", "banana"};
String[] copy = original.clone();

// Safe because Strings are immutable
copy[0] = "apricot";
System.out.println(original[0]);  // Still "apple"
```

---

## Array Algorithms in Detail

### Bubble Sort

```java
public static void bubbleSort(int[] arr) {
    int n = arr.length;
    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - i - 1; j++) {
            if (arr[j] > arr[j + 1]) {
                // Swap
                int temp = arr[j];
                arr[j] = arr[j + 1];
                arr[j + 1] = temp;
            }
        }
    }
}

// Usage:
int[] numbers = {64, 34, 25, 12, 22};
bubbleSort(numbers);
System.out.println(Arrays.toString(numbers));  // [12, 22, 25, 34, 64]
```

### Selection Sort

```java
public static void selectionSort(int[] arr) {
    int n = arr.length;

    for (int i = 0; i < n - 1; i++) {
        // Find minimum element in unsorted portion
        int minIndex = i;
        for (int j = i + 1; j < n; j++) {
            if (arr[j] < arr[minIndex]) {
                minIndex = j;
            }
        }

        // Swap minimum with first element
        int temp = arr[minIndex];
        arr[minIndex] = arr[i];
        arr[i] = temp;
    }
}
```

### Binary Search (Manual Implementation)

```java
public static int binarySearch(int[] arr, int target) {
    int left = 0;
    int right = arr.length - 1;

    while (left <= right) {
        int mid = left + (right - left) / 2;

        if (arr[mid] == target) {
            return mid;  // Found
        }

        if (arr[mid] < target) {
            left = mid + 1;  // Search right half
        } else {
            right = mid - 1;  // Search left half
        }
    }

    return -1;  // Not found
}

// Note: Array must be sorted!
int[] numbers = {1, 3, 5, 7, 9, 11, 13};
int index = binarySearch(numbers, 7);  // Returns 3
```

### Two Pointer Technique

```java
// Check if array has pair that sums to target
public static boolean hasPairWithSum(int[] arr, int target) {
    Arrays.sort(arr);  // Sort first

    int left = 0;
    int right = arr.length - 1;

    while (left < right) {
        int sum = arr[left] + arr[right];

        if (sum == target) {
            return true;
        } else if (sum < target) {
            left++;
        } else {
            right--;
        }
    }

    return false;
}
```

---

## Working with 2D Arrays - Advanced

### Transpose Matrix

```java
public static int[][] transpose(int[][] matrix) {
    int rows = matrix.length;
    int cols = matrix[0].length;

    int[][] result = new int[cols][rows];

    for (int i = 0; i < rows; i++) {
        for (int j = 0; j < cols; j++) {
            result[j][i] = matrix[i][j];
        }
    }

    return result;
}

// Example:
// {{1, 2, 3},     {{1, 4},
//  {4, 5, 6}}  →   {2, 5},
//                  {3, 6}}
```

### Matrix Multiplication

```java
public static int[][] multiplyMatrices(int[][] a, int[][] b) {
    int rowsA = a.length;
    int colsA = a[0].length;
    int colsB = b[0].length;

    int[][] result = new int[rowsA][colsB];

    for (int i = 0; i < rowsA; i++) {
        for (int j = 0; j < colsB; j++) {
            for (int k = 0; k < colsA; k++) {
                result[i][j] += a[i][k] * b[k][j];
            }
        }
    }

    return result;
}
```

### Spiral Matrix Traversal

```java
public static void printSpiral(int[][] matrix) {
    int rows = matrix.length;
    int cols = matrix[0].length;

    int top = 0, bottom = rows - 1;
    int left = 0, right = cols - 1;

    while (top <= bottom && left <= right) {
        // Print top row
        for (int i = left; i <= right; i++) {
            System.out.print(matrix[top][i] + " ");
        }
        top++;

        // Print right column
        for (int i = top; i <= bottom; i++) {
            System.out.print(matrix[i][right] + " ");
        }
        right--;

        // Print bottom row
        if (top <= bottom) {
            for (int i = right; i >= left; i--) {
                System.out.print(matrix[bottom][i] + " ");
            }
            bottom--;
        }

        // Print left column
        if (left <= right) {
            for (int i = bottom; i >= top; i--) {
                System.out.print(matrix[i][left] + " ");
            }
            left++;
        }
    }
}
```

---

## Real-World Array Examples

### Example 1: Grade Management System

```java
public class GradeManager {

    public static void printGradeReport(String[] names, int[] grades) {
        System.out.println("=== Grade Report ===");

        for (int i = 0; i < names.length; i++) {
            String letter = getLetterGrade(grades[i]);
            System.out.printf("%s: %d (%s)%n", names[i], grades[i], letter);
        }

        double avg = calculateAverage(grades);
        System.out.printf("Class Average: %.2f%n", avg);
    }

    public static double calculateAverage(int[] grades) {
        int sum = 0;
        for (int grade : grades) {
            sum += grade;
        }
        return (double) sum / grades.length;
    }

    public static String getLetterGrade(int score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    public static void main(String[] args) {
        String[] students = {"Alice", "Bob", "Charlie", "Diana"};
        int[] grades = {95, 87, 72, 64};

        printGradeReport(students, grades);
    }
}
```

### Example 2: Sales Tracker

```java
public class SalesTracker {

    public static void analyzeSales(double[] sales) {
        double total = 0;
        double max = sales[0];
        double min = sales[0];

        for (double sale : sales) {
            total += sale;
            if (sale > max) max = sale;
            if (sale < min) min = sale;
        }

        double average = total / sales.length;

        System.out.println("=== Sales Analysis ===");
        System.out.printf("Total Sales: $%.2f%n", total);
        System.out.printf("Average Sale: $%.2f%n", average);
        System.out.printf("Best Day: $%.2f%n", max);
        System.out.printf("Worst Day: $%.2f%n", min);

        // Count days above average
        int aboveAverage = 0;
        for (double sale : sales) {
            if (sale > average) {
                aboveAverage++;
            }
        }
        System.out.printf("Days Above Average: %d/%d%n", aboveAverage, sales.length);
    }

    public static void main(String[] args) {
        double[] weeklySales = {1250.50, 980.00, 1450.75, 1100.25, 1350.00, 890.50, 1600.00};
        analyzeSales(weeklySales);
    }
}
```

### Example 3: Seating Chart

```java
public class SeatingChart {

    public static void printSeatingChart(String[][] seats) {
        System.out.println("=== Seating Chart ===");
        System.out.println("    A      B      C      D");

        for (int i = 0; i < seats.length; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < seats[i].length; j++) {
                String seat = seats[i][j] != null ? seats[i][j] : "[___]";
                System.out.printf("%-7s", seat);
            }
            System.out.println();
        }
    }

    public static boolean bookSeat(String[][] seats, int row, int col, String name) {
        if (row < 0 || row >= seats.length || col < 0 || col >= seats[0].length) {
            System.out.println("Invalid seat!");
            return false;
        }

        if (seats[row][col] != null) {
            System.out.println("Seat already taken!");
            return false;
        }

        seats[row][col] = name;
        System.out.println("Seat booked for " + name);
        return true;
    }

    public static void main(String[] args) {
        String[][] cinema = new String[5][4];  // 5 rows, 4 columns

        bookSeat(cinema, 0, 0, "Alice");
        bookSeat(cinema, 0, 1, "Bob");
        bookSeat(cinema, 2, 2, "Charlie");

        printSeatingChart(cinema);
    }
}
```

---

## Performance Considerations

### Time Complexity

| Operation          | Array    | ArrayList      |
| ------------------ | -------- | -------------- |
| Access by index    | O(1)     | O(1)           |
| Search (unsorted)  | O(n)     | O(n)           |
| Search (sorted)    | O(log n) | O(log n)       |
| Insert at end      | N/A      | O(1) amortized |
| Insert at position | N/A      | O(n)           |
| Delete             | N/A      | O(n)           |

### Space Complexity

- **Array:** Fixed size allocated at creation
- **ArrayList:** Dynamic - grows as needed (typically 1.5x when full)

### When to Use Arrays

✅ **Use Arrays When:**

- Size is known and fixed
- Need maximum performance
- Working with primitives (int, double, etc.)
- Memory efficiency is critical

❌ **Don't Use Arrays When:**

- Size changes frequently
- Need to insert/remove elements often
- Don't know size in advance
- Need collection methods (contains, indexOf, etc.)

---

## Common Array Pitfalls

### Pitfall 1: Index Out of Bounds

```java
int[] numbers = {1, 2, 3};

// WRONG
// int value = numbers[3];  // ArrayIndexOutOfBoundsException!

// CORRECT - always check bounds
if (index >= 0 && index < numbers.length) {
    int value = numbers[index];
}
```

### Pitfall 2: Null Array vs Empty Array

```java
int[] nullArray = null;
int[] emptyArray = new int[0];

// nullArray.length;  // NullPointerException!
int size = emptyArray.length;  // 0 - OK

// Always check for null first
if (array != null && array.length > 0) {
    // Safe to use
}
```

### Pitfall 3: Comparing Arrays

```java
int[] a = {1, 2, 3};
int[] b = {1, 2, 3};

// WRONG
if (a == b) { }  // false - compares references!

// CORRECT
if (Arrays.equals(a, b)) { }  // true - compares content
```

### Pitfall 4: Modifying Array During Iteration

```java
// WRONG - can cause issues
for (int i = 0; i < array.length; i++) {
    if (condition) {
        // Can't remove from array!
    }
}

// Use ArrayList if you need to modify while iterating
```

---

## Array Best Practices

### 1. Initialize with Meaningful Size

```java
// GOOD - know the size
int[] grades = new int[30];  // Class of 30 students

// Use ArrayList if size unknown
ArrayList<Integer> dynamicGrades = new ArrayList<>();
```

### 2. Use Enhanced For Loop When Possible

```java
// Cleaner
for (int num : numbers) {
    System.out.println(num);
}

// Only use traditional if you need index
for (int i = 0; i < numbers.length; i++) {
    System.out.println(i + ": " + numbers[i]);
}
```

### 3. Validate Input

```java
public static int findMax(int[] arr) {
    if (arr == null || arr.length == 0) {
        throw new IllegalArgumentException("Array cannot be null or empty");
    }

    int max = arr[0];
    for (int num : arr) {
        if (num > max) max = num;
    }
    return max;
}
```

### 4. Use Arrays Utility Class

```java
// Sort
Arrays.sort(numbers);

// Binary search (on sorted array)
int index = Arrays.binarySearch(numbers, target);

// Fill
Arrays.fill(numbers, 0);

// Copy
int[] copy = Arrays.copyOf(numbers, numbers.length);

// Compare
boolean equal = Arrays.equals(arr1, arr2);

// Convert to string
String str = Arrays.toString(numbers);
```

---

## Summary

### Key Concepts

1. **Fixed Size** - Cannot grow or shrink after creation
2. **Zero-Indexed** - First element at index 0
3. **Same Type** - All elements must be same type
4. **length Property** - Use `.length` (not `.length()`)
5. **Arrays Utility** - Use `Arrays` class for common operations

### Essential Operations

| Operation  | Syntax                             |
| ---------- | ---------------------------------- |
| Create     | `int[] arr = new int[5];`          |
| Initialize | `int[] arr = {1, 2, 3};`           |
| Access     | `arr[0]`                           |
| Modify     | `arr[0] = 10;`                     |
| Length     | `arr.length`                       |
| Loop       | `for (int x : arr)`                |
| Sort       | `Arrays.sort(arr)`                 |
| Search     | `Arrays.binarySearch(arr, target)` |
| Print      | `Arrays.toString(arr)`             |
| Copy       | `Arrays.copyOf(arr, length)`       |
| Compare    | `Arrays.equals(arr1, arr2)`        |

### Remember

- ✓ Arrays have fixed size
- ✓ Check bounds before accessing
- ✓ Use `Arrays.toString()` to print
- ✓ Use `Arrays.equals()` to compare
- ✓ Consider ArrayList for dynamic sizing
- ✓ Sort before binary search

---

## Next Steps

In Part 7, we'll cover:

- ArrayList in detail
- Dynamic collections
- Wrapper classes
- Common collection operations

**Continue to Part 7: ArrayList and Collections**
