# Introduction to Java - Part 8

## Packages and Project Organization

---

## What is a Package?

A **package** is a namespace that organizes related classes and prevents name conflicts.

### Python vs Java Organization

**Python:**

```
my_project/
├── models/
│   ├── user.py
│   └── product.py
└── services/
    └── auth.py
```

**Java:**

```
com/example/myproject/
├── models/
│   ├── User.java
│   └── Product.java
└── services/
    └── AuthService.java
```

---

## Package Declaration

**Every Java file starts with a package declaration:**

```java
package com.example.myproject.models;

public class User {
    // code
}
```

### This Tells Java:

- File belongs to `com.example.myproject.models` package
- Must be located in `com/example/myproject/models/` folder

---

## Package Naming Convention

Java uses **reverse domain naming:**

```
com.company.project.module
│   │       │       │
│   │       │       └─ Specific module/feature
│   │       └─ Project name
│   └─ Company/Organization
└─ Reverse domain
```

### Examples

- `com.google.maps.navigation`
- `org.apache.commons.lang`
- `edu.university.cs101.assignment1`
- `com.example.studentgrades.calculator`

### Why Reverse Domain?

- Ensures uniqueness worldwide
- `com.apple.music` won't conflict with `com.spotify.music`
- Industry standard convention

---

## Package and File Structure Rule

**CRITICAL:** Package name MUST match folder structure!

### If You Declare:

```java
package com.example.myproject;
```

### File MUST Be In:

```
src/main/java/com/example/myproject/YourFile.java
```

**Wrong location = Compilation error!**

---

## Import Statements

### Same Package - No Import Needed

**File: com/example/Calculator.java**

```java
package com.example;

public class Calculator {
    public static int add(int a, int b) {
        return a + b;
    }
}
```

**File: com/example/Main.java**

```java
package com.example;

public class Main {
    public static void main(String[] args) {
        int result = Calculator.add(5, 3);  // No import!
    }
}
```

### Different Package - Import Required

**File: com/example/utils/MathUtils.java**

```java
package com.example.utils;

public class MathUtils {
    public static int square(int x) {
        return x * x;
    }
}
```

**File: com/example/Main.java**

```java
package com.example;

import com.example.utils.MathUtils;  // Import required!

public class Main {
    public static void main(String[] args) {
        int result = MathUtils.square(5);
    }
}
```

---

## Import Patterns

### Import Specific Class

```java
import java.util.ArrayList;
import java.util.HashMap;
```

### Import All Classes (Not Recommended)

```java
import java.util.*;  // Imports everything
```

**Why Not Recommended?**

- Makes code less clear
- Potential naming conflicts
- Slower compilation

### Import Static Method

```java
import static java.lang.Math.sqrt;
import static java.lang.Math.PI;

// Now can use directly:
double result = sqrt(25);  // Instead of Math.sqrt(25)
double circumference = 2 * PI * radius;
```

---

## Common Java Packages

### java.lang (Automatic Import)

```java
// No import needed - automatically imported
String text = "Hello";
System.out.println(text);
Math.sqrt(25);
Integer.parseInt("42");
```

### java.util (Collections, Utilities)

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Arrays;
```

### java.io (Input/Output)

```java
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
```

### java.time (Date and Time)

```java
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
```

---

## Complete Package Example

### Project Structure

```
student-system/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── school/
                    ├── Main.java
                    ├── models/
                    │   └── Student.java
                    ├── services/
                    │   └── GradeCalculator.java
                    └── utils/
                        └── Formatter.java
```

### File 1: models/Student.java

```java
package com.school.models;

public class Student {
    private String name;
    private int[] grades;

    public Student(String name, int[] grades) {
        this.name = name;
        this.grades = grades;
    }

    public String getName() {
        return name;
    }

    public int[] getGrades() {
        return grades;
    }
}
```

### File 2: services/GradeCalculator.java

```java
package com.school.services;

public class GradeCalculator {

    public static double calculateAverage(int[] grades) {
        int sum = 0;
        for (int grade : grades) {
            sum += grade;
        }
        return (double) sum / grades.length;
    }

    public static String getLetterGrade(double average) {
        if (average >= 90) return "A";
        if (average >= 80) return "B";
        if (average >= 70) return "C";
        if (average >= 60) return "D";
        return "F";
    }
}
```

### File 3: utils/Formatter.java

```java
package com.school.utils;

public class Formatter {

    public static String formatGrade(double grade) {
        return String.format("%.2f", grade);
    }

    public static void printSeparator() {
        System.out.println("========================");
    }
}
```

### File 4: Main.java

```java
package com.school;

// Import from different packages
import com.school.models.Student;
import com.school.services.GradeCalculator;
import com.school.utils.Formatter;

public class Main {
    public static void main(String[] args) {
        // Create student
        int[] grades = {85, 92, 78, 90, 88};
        Student alice = new Student("Alice", grades);

        // Calculate average
        double avg = GradeCalculator.calculateAverage(alice.getGrades());
        String letter = GradeCalculator.getLetterGrade(avg);

        // Display results
        Formatter.printSeparator();
        System.out.println("Student: " + alice.getName());
        System.out.println("Average: " + Formatter.formatGrade(avg));
        System.out.println("Grade: " + letter);
        Formatter.printSeparator();
    }
}
```

---

## Access Modifiers and Packages

### public

**Accessible from anywhere:**

```java
package com.example;

public class Calculator {  // Accessible everywhere
    public static int add(int a, int b) {  // Accessible everywhere
        return a + b;
    }
}
```

### private

**Only within same class:**

```java
public class BankAccount {
    private double balance;  // Only accessible in BankAccount

    private void validateAmount(double amount) {  // Only in BankAccount
        // ...
    }
}
```

### protected

**Within same package + subclasses:**

```java
package com.example;

public class Animal {
    protected String name;  // Same package + subclasses
}
```

### (no modifier) - Package-Private

**Only within same package:**

```java
package com.example;

class Helper {  // Only accessible in com.example package
    static void help() {  // Only in com.example package
        // ...
    }
}
```

---

## Package Best Practices

### 1. One Public Class Per File

```java
// GOOD - Calculator.java
public class Calculator {
    // ...
}

// BAD - Multiple public classes in one file
// public class Calculator { }
// public class Helper { }  // ERROR!
```

### 2. Organize by Feature

```
com/myapp/
├── users/
│   ├── User.java
│   ├── UserService.java
│   └── UserRepository.java
├── orders/
│   ├── Order.java
│   ├── OrderService.java
│   └── OrderRepository.java
└── products/
    ├── Product.java
    ├── ProductService.java
    └── ProductRepository.java
```

### 3. Use Meaningful Package Names

```java
// GOOD
package com.company.inventory.products;

// BAD
package com.company.stuff;
package com.company.things;
```

### 4. Keep Package Hierarchy Shallow

```java
// GOOD
com.company.project.module

// BAD (too deep)
com.company.division.department.project.subproject.module.submodule
```

---

## Working with Multiple Files

### Example: Library System

**Structure:**

```
library/
└── src/main/java/com/library/
    ├── Main.java
    ├── models/
    │   └── Book.java
    └── services/
        └── Library.java
```

**models/Book.java:**

```java
package com.library.models;

public class Book {
    private String title;
    private String author;

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }
}
```

**services/Library.java:**

```java
package com.library.services;

import com.library.models.Book;
import java.util.ArrayList;

public class Library {
    private ArrayList<Book> books;

    public Library() {
        books = new ArrayList<>();
    }

    public void addBook(Book book) {
        books.add(book);
    }

    public void displayBooks() {
        for (Book book : books) {
            System.out.println(book.getTitle() + " by " + book.getAuthor());
        }
    }
}
```

**Main.java:**

```java
package com.library;

import com.library.models.Book;
import com.library.services.Library;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        library.addBook(new Book("1984", "George Orwell"));
        library.addBook(new Book("To Kill a Mockingbird", "Harper Lee"));

        library.displayBooks();
    }
}
```

---

## Common Package Mistakes

### Mistake 1: Package Doesn't Match Folder

```java
// File location: src/main/java/com/example/MyClass.java
package com.wrong.path;  // ERROR! Must be com.example

public class MyClass { }
```

### Mistake 2: Forgot to Import

```java
package com.example;

public class Main {
    public static void main(String[] args) {
        ArrayList<String> list = new ArrayList<>();  // ERROR! Need import
    }
}
```

### Mistake 3: Importing from Same Package

```java
package com.example;

import com.example.Helper;  // Unnecessary! Same package

public class Main { }
```

---

## Practical Multi-File Project Example

### Complete Student Management System

**Project Structure:**

```
student-management/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── university/
                    ├── Main.java
                    ├── models/
                    │   ├── Student.java
                    │   └── Course.java
                    ├── services/
                    │   ├── StudentService.java
                    │   └── GradeCalculator.java
                    └── utils/
                        ├── InputValidator.java
                        └── Formatter.java
```

### models/Student.java

```java
package com.university.models;

import java.util.ArrayList;

public class Student {
    private String id;
    private String name;
    private int age;
    private ArrayList<Integer> grades;

    public Student(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.grades = new ArrayList<>();
    }

    public void addGrade(int grade) {
        grades.add(grade);
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public ArrayList<Integer> getGrades() { return grades; }

    @Override
    public String toString() {
        return String.format("Student[ID=%s, Name=%s, Age=%d]", id, name, age);
    }
}
```

### models/Course.java

```java
package com.university.models;

import java.util.ArrayList;

public class Course {
    private String code;
    private String name;
    private ArrayList<Student> enrolledStudents;

    public Course(String code, String name) {
        this.code = code;
        this.name = name;
        this.enrolledStudents = new ArrayList<>();
    }

    public void enrollStudent(Student student) {
        if (!enrolledStudents.contains(student)) {
            enrolledStudents.add(student);
        }
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public ArrayList<Student> getEnrolledStudents() { return enrolledStudents; }

    @Override
    public String toString() {
        return String.format("Course[%s - %s] (%d students)",
            code, name, enrolledStudents.size());
    }
}
```

### services/GradeCalculator.java

```java
package com.university.services;

import java.util.ArrayList;

public class GradeCalculator {

    public static double calculateAverage(ArrayList<Integer> grades) {
        if (grades.isEmpty()) {
            return 0.0;
        }

        int sum = 0;
        for (int grade : grades) {
            sum += grade;
        }
        return (double) sum / grades.size();
    }

    public static String getLetterGrade(double average) {
        if (average >= 90) return "A";
        if (average >= 80) return "B";
        if (average >= 70) return "C";
        if (average >= 60) return "D";
        return "F";
    }

    public static int findHighest(ArrayList<Integer> grades) {
        if (grades.isEmpty()) {
            return 0;
        }

        int max = grades.get(0);
        for (int grade : grades) {
            if (grade > max) max = grade;
        }
        return max;
    }

    public static int findLowest(ArrayList<Integer> grades) {
        if (grades.isEmpty()) {
            return 0;
        }

        int min = grades.get(0);
        for (int grade : grades) {
            if (grade < min) min = grade;
        }
        return min;
    }
}
```

### services/StudentService.java

```java
package com.university.services;

import com.university.models.Student;
import java.util.ArrayList;

public class StudentService {
    private ArrayList<Student> students;

    public StudentService() {
        students = new ArrayList<>();
    }

    public void addStudent(Student student) {
        students.add(student);
        System.out.println("Added: " + student.getName());
    }

    public Student findStudentById(String id) {
        for (Student student : students) {
            if (student.getId().equals(id)) {
                return student;
            }
        }
        return null;
    }

    public ArrayList<Student> findStudentsByName(String name) {
        ArrayList<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (student.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(student);
            }
        }
        return result;
    }

    public ArrayList<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public void removeStudent(String id) {
        Student student = findStudentById(id);
        if (student != null) {
            students.remove(student);
            System.out.println("Removed: " + student.getName());
        } else {
            System.out.println("Student not found: " + id);
        }
    }

    public int getTotalStudents() {
        return students.size();
    }
}
```

### utils/InputValidator.java

```java
package com.university.utils;

public class InputValidator {

    public static boolean isValidStudentId(String id) {
        return id != null && id.matches("[A-Z]{2}\\d{4}");
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.length() >= 2;
    }

    public static boolean isValidAge(int age) {
        return age >= 16 && age <= 100;
    }

    public static boolean isValidGrade(int grade) {
        return grade >= 0 && grade <= 100;
    }

    public static boolean isValidCourseCode(String code) {
        return code != null && code.matches("[A-Z]{3}\\d{3}");
    }
}
```

### utils/Formatter.java

```java
package com.university.utils;

public class Formatter {

    public static void printHeader(String title) {
        int width = 50;
        String line = "=".repeat(width);

        System.out.println("\n" + line);
        System.out.println(centerText(title, width));
        System.out.println(line);
    }

    public static void printSeparator() {
        System.out.println("-".repeat(50));
    }

    public static String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    public static String formatGrade(double grade) {
        return String.format("%.2f", grade);
    }

    public static String formatPercentage(double value) {
        return String.format("%.1f%%", value);
    }
}
```

### Main.java

```java
package com.university;

import com.university.models.Student;
import com.university.models.Course;
import com.university.services.StudentService;
import com.university.services.GradeCalculator;
import com.university.utils.Formatter;
import com.university.utils.InputValidator;

import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {
        StudentService service = new StudentService();

        // Create students
        Student alice = new Student("ST2024", "Alice Johnson", 20);
        Student bob = new Student("ST2025", "Bob Smith", 22);
        Student charlie = new Student("ST2026", "Charlie Brown", 19);

        // Validate and add students
        if (InputValidator.isValidStudentId(alice.getId()) &&
            InputValidator.isValidAge(alice.getAge())) {
            service.addStudent(alice);
        }
        service.addStudent(bob);
        service.addStudent(charlie);

        // Add grades
        alice.addGrade(95);
        alice.addGrade(88);
        alice.addGrade(92);

        bob.addGrade(78);
        bob.addGrade(82);
        bob.addGrade(85);

        charlie.addGrade(90);
        charlie.addGrade(94);
        charlie.addGrade(89);

        // Display student report
        displayStudentReport(alice);
        displayStudentReport(bob);
        displayStudentReport(charlie);

        // Create course
        Course javaCourse = new Course("CSC101", "Introduction to Java");
        javaCourse.enrollStudent(alice);
        javaCourse.enrollStudent(bob);
        javaCourse.enrollStudent(charlie);

        displayCourseReport(javaCourse);

        // Summary
        Formatter.printHeader("System Summary");
        System.out.println("Total Students: " + service.getTotalStudents());
        System.out.println("Total Courses: 1");
    }

    public static void displayStudentReport(Student student) {
        Formatter.printHeader("Student Report");

        System.out.println("ID: " + student.getId());
        System.out.println("Name: " + student.getName());
        System.out.println("Age: " + student.getAge());

        ArrayList<Integer> grades = student.getGrades();
        if (!grades.isEmpty()) {
            System.out.print("Grades: ");
            for (int i = 0; i < grades.size(); i++) {
                System.out.print(grades.get(i));
                if (i < grades.size() - 1) System.out.print(", ");
            }
            System.out.println();

            double avg = GradeCalculator.calculateAverage(grades);
            String letter = GradeCalculator.getLetterGrade(avg);
            int highest = GradeCalculator.findHighest(grades);
            int lowest = GradeCalculator.findLowest(grades);

            Formatter.printSeparator();
            System.out.println("Average: " + Formatter.formatGrade(avg));
            System.out.println("Letter Grade: " + letter);
            System.out.println("Highest: " + highest);
            System.out.println("Lowest: " + lowest);
        } else {
            System.out.println("No grades recorded");
        }
    }

    public static void displayCourseReport(Course course) {
        Formatter.printHeader("Course Report");

        System.out.println("Code: " + course.getCode());
        System.out.println("Name: " + course.getName());
        System.out.println("Enrolled Students: " + course.getEnrolledStudents().size());

        Formatter.printSeparator();
        System.out.println("Students:");
        for (Student student : course.getEnrolledStudents()) {
            System.out.println("  - " + student.getName());
        }
    }
}
```

---

## Package Design Principles

### 1. Cohesion - Related Classes Together

**Good:**

```
com.university.models/     ← All data models
com.university.services/   ← All business logic
com.university.utils/      ← All utility classes
```

**Bad:**

```
com.university.stuff/      ← Random classes
com.university.things/     ← Unclear purpose
```

### 2. Separation of Concerns

**Each package has clear responsibility:**

- `models` → Data structures
- `services` → Business logic
- `utils` → Helper functions
- `controllers` → UI logic

### 3. Avoid Circular Dependencies

**Bad:**

```java
// Package A depends on Package B
package com.example.a;
import com.example.b.ClassB;

// Package B depends on Package A (circular!)
package com.example.b;
import com.example.a.ClassA;
```

**Solution:** Create a third package for shared code

---

## Advanced Package Topics

### Subpackages

```java
com.company.project/
├── models/
│   ├── user/
│   │   ├── User.java
│   │   └── UserProfile.java
│   └── product/
│       ├── Product.java
│       └── Category.java
└── services/
    ├── user/
    │   └── UserService.java
    └── product/
        └── ProductService.java
```

### Package-Private Access

```java
package com.example;

// No access modifier = package-private
class Helper {
    static void help() {
        // Only accessible within com.example package
    }
}
```

### Using Package-Private for Internal APIs

```java
package com.example.internal;

// Public class - can be used by anyone
public class PublicAPI {

    // Uses package-private helper
    public void doSomething() {
        InternalHelper.process();
    }
}

// Package-private - only for internal use
class InternalHelper {
    static void process() {
        // Implementation details
    }
}
```

---

## Build Tool Integration

### Maven Dependency Management

**Adding external libraries in pom.xml:**

```xml
<dependencies>
    <!-- JSON library -->
    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.10.1</version>
    </dependency>

    <!-- Apache Commons -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>
        <version>3.12.0</version>
    </dependency>
</dependencies>
```

**Using imported libraries:**

```java
package com.example;

import com.google.gson.Gson;  // External library
import org.apache.commons.lang3.StringUtils;

public class Main {
    public static void main(String[] args) {
        Gson gson = new Gson();
        boolean empty = StringUtils.isEmpty("test");
    }
}
```

---

## Testing Package Structure

```
src/
├── main/
│   └── java/
│       └── com/
│           └── example/
│               ├── Main.java
│               └── Calculator.java
└── test/
    └── java/
        └── com/
            └── example/
                └── CalculatorTest.java
```

**Test classes mirror main structure:**

```java
// src/main/java/com/example/Calculator.java
package com.example;

public class Calculator {
    public static int add(int a, int b) {
        return a + b;
    }
}

// src/test/java/com/example/CalculatorTest.java
package com.example;

public class CalculatorTest {
    public static void main(String[] args) {
        assert Calculator.add(2, 3) == 5;
        System.out.println("All tests passed!");
    }
}
```

---

## Summary

### Package Best Practices

1. ✅ **Use reverse domain naming** (com.company.project)
2. ✅ **Organize by feature** not by type
3. ✅ **Keep package hierarchy shallow** (3-4 levels max)
4. ✅ **One public class per file**
5. ✅ **Import specific classes** not wildcards
6. ✅ **Group related classes** together
7. ✅ **Avoid circular dependencies**

### Import Best Practices

1. ✅ **Import specific classes:** `import java.util.ArrayList;`
2. ❌ **Avoid wildcards:** `import java.util.*;`
3. ✅ **No import for same package**
4. ✅ **java.lang auto-imported** (String, System, Math)
5. ✅ **Static imports for constants/utilities**

### Access Modifiers Summary

| Modifier    | Class | Package | Subclass | World |
| ----------- | ----- | ------- | -------- | ----- |
| `public`    | ✓     | ✓       | ✓        | ✓     |
| `protected` | ✓     | ✓       | ✓        | ✗     |
| _(default)_ | ✓     | ✓       | ✗        | ✗     |
| `private`   | ✓     | ✗       | ✗        | ✗     |

### Project Organization Tips

- **models/** → Data classes (Student, Course, Book)
- **services/** → Business logic (StudentService, Library)
- **utils/** → Helper functions (Formatter, Validator)
- **controllers/** → UI/API handlers
- **exceptions/** → Custom exceptions
- **constants/** → Application constants

---

## Final Thoughts

### Why Package Organization Matters

1. **Maintainability** - Easy to find and update code
2. **Collaboration** - Team members know where to add features
3. **Reusability** - Clear interfaces between components
4. **Testing** - Easy to test isolated components
5. **Scalability** - Project can grow without chaos

### Professional Standards

All production Java projects use:

- Meaningful package names
- Proper access modifiers
- Clear separation of concerns
- Consistent naming conventions

**Master these fundamentals now - they're essential for real-world development!**

---

## Course Completion

### You've Now Learned:

✅ **Part 1:** Java & JVM fundamentals
✅ **Part 2:** Setup & Maven
✅ **Part 3:** Basic syntax
✅ **Part 4:** Methods
✅ **Part 5:** Strings
✅ **Part 6:** Arrays
✅ **Part 7:** ArrayList & Collections
✅ **Part 8:** Packages & Organization

### Next Topics (Advanced Course):

- **Object-Oriented Programming** (Inheritance, Polymorphism)
- **Interfaces & Abstract Classes**
- **Exception Handling**
- **File I/O**
- **Generics**
- **Lambda Expressions & Streams**
- **Multithreading**

**Congratulations on completing the Java fundamentals! 🎉**
