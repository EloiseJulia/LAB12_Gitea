# Java Self-Learning Exercise

## Create Your Own Programming Challenges

## [gitee invitation](https://gitee.com/professor_baptiste/java-2025/invite_link?invite=6955991ca0cc86b6b524b9da4d402fd9b976b5e1c3c065eae511b1509403e86e6a6fce55a4ae9f5d427a56d8f320fd28)

## Objective

The goal of this exercise is to develop **autonomy** and **self-learning skills**. You will:

1. Review the course materials (Appendix 01 to 08) (take your time)
2. Create your own exercise subjects
3. Solve your own exercises
4. Document your learning process

**This exercise teaches you how to learn independently - the most valuable skill in programming.**

---

## Learning Outcomes

By completing this exercise, you will:

- ✅ Learn to identify knowledge gaps
- ✅ Practice creating clear problem statements
- ✅ Develop problem-solving strategies
- ✅ Build confidence in independent learning
- ✅ Strengthen understanding through teaching yourself

---

## Repository Structure

### Create Your Branch

Create a branch and folder with your **student ID** as the name:

```
git checkout -b 2025010203
```

Replace `2025010203` with your actual student ID.

### Folder Structure

```
2025010203/
J01/
├── Subjects/
│   ├── EX01_subject.md
│   ├── EX02_subject.md
│   └── EX03_subject.md
├── EX01/
│   ├── pom.xml
│   └── src/main/java/...
├── EX02/
│   ├── pom.xml
│   └── src/main/java/...
└── EX03/
    ├── pom.xml
    └── src/main/java/...
```

---

## Instructions

### Phase 1: Review Course Materials (30 minutes)

1. **Read through Parts 1-8** of the Java course
2. **Identify topics** you want to practice
3. **Take notes** on concepts that need reinforcement
4. **List skills** you want to develop

**Topics covered in course:**

- Part 1: Java & JVM fundamentals
- Part 2: Setup & Maven
- Part 3: Basic syntax & control flow
- Part 4: Methods
- Part 5: Strings
- Part 6: Arrays
- Part 7: ArrayList & Collections
- Part 8: Packages & Organization

---

### Phase 2: Create Exercise Subjects (30 minutes)

Create **3 exercise subjects** of increasing difficulty.

#### Requirements for Each Subject

Each subject file (`EXxx_subject.md`) must contain:

1. **Title** - Clear, descriptive name
2. **Objective** - What skill does this exercise practice?
3. **Learning Goals** - What will you learn?
4. **Concepts Used** - List Java concepts (arrays, methods, etc.)
5. **Problem Statement** - Clear description of what to build
6. **Requirements** - Specific features to implement
7. **Example Output** - Show what the program should produce
8. **Bonus Challenges** (optional) - Extra features for deeper learning

#### Difficulty Levels

**EX01 - Beginner (Parts 3-4)**

- Basic syntax, variables, simple methods
- Example: Calculator, Temperature Converter, Grade Calculator

**EX02 - Intermediate (Parts 5-7)**

- Strings, Arrays, ArrayList
- Example: Student Grade Manager, Text Analyzer, Shopping List

**EX03 - Advanced (Parts 6-8)**

- Multiple classes, packages, complete application
- Example: Library System, Student Management, Contact Manager

---

### Phase 3: Write Subject Files (45 minutes)

Create each subject file in the `Subjects/` folder.

#### Subject Template

```markdown
# EX0X - [Exercise Title]

## Objective

[What skill does this exercise practice?]

## Learning Goals

- Goal 1
- Goal 2
- Goal 3

## Concepts Used

- Concept 1 (from Part X)
- Concept 2 (from Part Y)
- Concept 3 (from Part Z)

## Problem Statement

[Describe the problem to solve in 2-3 sentences]

## Requirements

### Mandatory Features

1. Feature 1
2. Feature 2
3. Feature 3

### Technical Requirements

- Use [specific Java concept]
- Create [specific method/class]
- Handle [specific scenario]

## Example Output
```

[Show what the program should output]

```

## Test Cases
1. Test case 1: Input → Expected output
2. Test case 2: Input → Expected output
3. Test case 3: Input → Expected output

## Bonus Challenges (Optional)
- [ ] Bonus 1
- [ ] Bonus 2

## Hints
- Hint 1
- Hint 2

## Estimated Time
[Your estimate: 30 min, 1 hour, etc.]
```

---

### Phase 4: Implement Solutions (2-4 hours)

For each exercise:

1. **Create Maven Project**

   ```bash
   cd J01
   # Use VSCode: Java: Create Java Project → Maven
   # Name it EX01, EX02, EX03
   ```

2. **Plan Before Coding**

   - Break problem into smaller steps
   - Identify which concepts to use
   - Sketch out method signatures

3. **Implement Solution**

   - Write clean, readable code
   - Use meaningful variable names
   - Add comments for complex logic

4. **Test Thoroughly**

   - Test with all test cases from subject
   - Test edge cases (empty input, negative numbers, etc.)
   - Verify output matches requirements

5. **Refactor**
   - Simplify complex code
   - Remove duplicate code
   - Improve method names

---

### Phase 5: Self-Reflection (30 minutes)

Create a file `REFLECTION.md` in `J01/` folder:

```markdown
# Self-Learning Reflection

## Student ID

[Your student ID]

## Date

[Date completed]

## Exercises Created

### EX01 - [Title]

- **Difficulty:** Easy/Medium/Hard
- **Time estimated:** Xh
- **Time actual:** Xh
- **Concepts practiced:** [list]
- **Challenges faced:** [describe]
- **What I learned:** [describe]

### EX02 - [Title]

- **Difficulty:** Easy/Medium/Hard
- **Time estimated:** Xh
- **Time actual:** Xh
- **Concepts practiced:** [list]
- **Challenges faced:** [describe]
- **What I learned:** [describe]

### EX03 - [Title]

- **Difficulty:** Easy/Medium/Hard
- **Time estimated:** Xh
- **Time actual:** Xh
- **Concepts practiced:** [list]
- **Challenges faced:** [describe]
- **What I learned:** [describe]

## Overall Learning

### What I Learned

1. [Key learning 1]
2. [Key learning 2]
3. [Key learning 3]

### Topics I Need to Review

1. [Topic 1 - Part X]
2. [Topic 2 - Part Y]

### Questions for Instructor

1. [Question 1]
2. [Question 2]

## Self-Assessment

### Before This Exercise

- Confidence level: [1-10]
- Understanding of Java: [1-10]

### After This Exercise

- Confidence level: [1-10]
- Understanding of Java: [1-10]

## Next Steps

[What will you study next?]
```

---

## Example Subject File

### EX01_subject.md

```markdown
# EX01 - Temperature Converter

## Objective

Practice methods, user input, and basic calculations

## Learning Goals

- Create and call methods with parameters
- Use Scanner for user input
- Perform mathematical calculations
- Format output with printf

## Concepts Used

- Methods (Part 4)
- Variables and types (Part 3)
- Math operations (Part 3)
- Scanner class (Part 3)

## Problem Statement

Create a temperature conversion program that converts between Celsius, Fahrenheit, and Kelvin. The program should ask the user which conversion they want and then perform the calculation.

## Requirements

### Mandatory Features

1. Display a menu with conversion options
2. Read user's choice
3. Read temperature value from user
4. Perform conversion using appropriate method
5. Display result with 2 decimal places

### Technical Requirements

- Create separate methods for each conversion
- Use Scanner for input
- Use printf for formatted output
- Validate that user enters valid menu choice

## Example Output
```

=== Temperature Converter ===

1. Celsius to Fahrenheit
2. Fahrenheit to Celsius
3. Celsius to Kelvin
4. Kelvin to Celsius
   Choose option: 1

Enter temperature in Celsius: 25
Result: 25.00°C = 77.00°F

```

## Test Cases
1. 0°C → 32°F
2. 100°C → 212°F
3. 25°C → 298.15K
4. 273.15K → 0°C

## Bonus Challenges
- [ ] Add Fahrenheit to Kelvin conversion
- [ ] Add input validation (reject invalid temperatures)
- [ ] Allow multiple conversions without restarting program
- [ ] Add historical temperature records (array/ArrayList)

## Hints
- Formula C to F: (C × 9/5) + 32
- Formula F to C: (F - 32) × 5/9
- Formula C to K: C + 273.15
- Use switch statement for menu

## Estimated Time
45 minutes
```

---

## Grading Criteria

### Subject Quality (40%)

- [ ] Clear problem statements
- [ ] Appropriate difficulty progression
- [ ] Complete requirements
- [ ] Good test cases
- [ ] Relevant to course materials

### Implementation (40%)

- [ ] Code runs without errors
- [ ] Meets all requirements
- [ ] Clean, readable code
- [ ] Good variable/method names
- [ ] Proper package structure

### Reflection (20%)

- [ ] Honest self-assessment
- [ ] Identifies learning outcomes
- [ ] Recognizes areas for improvement
- [ ] Thoughtful analysis

---

## Submission Guidelines

### What to Submit

1. **Three exercise subjects** in `Subjects/` folder
2. **Three implementations** (EX01-EX03 folders)
3. **Reflection document** (`REFLECTION.md`)
4. **Push to your branch**

### Git Commands

```bash
# Create and switch to your branch
git checkout -b [your-student-id]

# Add your work
git add 2025010203/J01/

# Commit with clear message
git commit -m "Complete J01 self-learning exercises"

# Push to your branch
git push origin [your-student-id]
```

### Submission Checklist

- [ ] Created branch with student ID
- [ ] Created J01 folder with proper structure
- [ ] 3 subject files in Subjects/ folder
- [ ] 3 working Java projects (EX01-EX03)
- [ ] Each project compiles and runs
- [ ] REFLECTION.md completed
- [ ] All files committed and pushed

---

## Tips for Success

### Creating Good Subjects

✅ **Do:**

- Start simple, build complexity
- Tie exercises to specific course topics
- Include clear examples
- Provide test cases
- Make it personally interesting

❌ **Don't:**

- Make exercises too easy or too hard
- Copy exercises from online sources
- Skip the planning phase
- Forget to test your solutions

### Problem-Solving Strategy

1. **Understand** - Read the problem carefully
2. **Plan** - Break it into steps
3. **Implement** - Write code one step at a time
4. **Test** - Verify each step works
5. **Refactor** - Improve the code
6. **Reflect** - What did you learn?

### When You Get Stuck

1. **Re-read the course material** - The answer is usually there
2. **Break the problem smaller** - Solve one piece at a time
3. **Write pseudocode** - Plan in plain language first
4. **Test incrementally** - Don't write everything then test
5. **Ask specific questions** - "How do I...?" not "It doesn't work"

---

## Learning Resources

### Course Materials (Parts 1-8)

Your primary resource - everything you need is there!

### Documentation

- Java SE Documentation: https://docs.oracle.com/en/java/
- Java Tutorials: https://docs.oracle.com/javase/tutorial/

### When to Ask for Help

- After trying for 30+ minutes
- After re-reading relevant course section
- After attempting to debug yourself
- With specific questions, not "fix my code"

---

---

## Why This Exercise Matters

### Skills You're Developing

1. **Self-Learning** - Essential for your career
2. **Problem Decomposition** - Breaking complex problems down
3. **Critical Thinking** - Evaluating your own understanding
4. **Documentation** - Writing clear specifications
5. **Self-Assessment** - Honest evaluation of skills

### Real-World Application

In professional software development:

- You'll often need to learn new technologies independently
- You'll write specifications and requirements
- You'll need to test your own code
- You'll continuously assess and improve your skills

**This exercise simulates real-world autonomous learning!**

---

## Example Repository Structure

```
repository/
├── 2025010203/              ← Your branch name
│   └── J01/
│       ├── Subjects/
│       │   ├── EX01_subject.md
│       │   ├── EX02_subject.md
│       │   └── EX03_subject.md
│       ├── EX01/
│       │   ├── pom.xml
│       │   └── src/
│       │       └── main/
│       │           └── java/
│       │               └── com/
│       │                   └── student/
│       │                       └── Main.java
│       ├── EX02/
│       │   ├── pom.xml
│       │   └── src/...
│       ├── EX03/
│       │   ├── pom.xml
│       │   └── src/...
│       └── REFLECTION.md
```

---

## Exercise Ideas by Difficulty

### Beginner (EX01) - Parts 3-4

- **Calculator**: Basic arithmetic operations with methods
- **Grade Calculator**: Convert numeric grades to letter grades
- **Number Guessing Game**: Random numbers and user input
- **Temperature Converter**: Convert between temperature scales
- **Simple Quiz**: Ask questions and track score

### Intermediate (EX02) - Parts 5-7

- **Text Analyzer**: Count words, vowels, most common word
- **Password Strength Checker**: Validate password requirements
- **Grade Manager**: Store and analyze multiple student grades
- **Shopping Cart**: Add items, calculate total with discounts
- **Contact List**: Store and search contacts with ArrayList

### Advanced (EX03) - Parts 6-8

- **Library System**: Books, borrowing, multiple classes
- **Student Management**: Students, courses, grades, packages
- **Task Manager**: Create, complete, organize tasks
- **Inventory System**: Products, categories, stock management
- **Banking System**: Accounts, transactions, balance tracking

---

## Frequently Asked Questions

**Q: Can I use concepts from later parts for earlier exercises?**
A: Yes! But ensure earlier exercises are simpler than later ones.

**Q: What if my exercise is too easy/hard?**
A: That's okay! It's part of learning. Note it in your reflection.

**Q: Can I work with a classmate?**
A: Create subjects independently, but you can discuss approaches.

**Q: What if I can't solve my own exercise?**
A: Simplify it! Or ask for help. This is a learning opportunity.

**Q: How creative can I be?**
A: Very! Make exercises interesting to YOU. You'll learn more.

**Q: Can I create more than 3 exercises?**
A: Absolutely! But 3 high-quality exercises are better than 5 rushed ones.

---

## Final Words

**Remember:** The goal is not perfection - it's LEARNING.

- It's okay if your first exercise subjects aren't perfect
- It's okay if you struggle with implementation
- It's okay to revise your subjects after trying to solve them
- It's okay to ask for help

**The process of creating and solving your own exercises will teach you more than any pre-made exercise could.**

**Good luck, and enjoy the learning journey! 🚀**
