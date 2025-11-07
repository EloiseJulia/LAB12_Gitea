# Exercise 1: Bank Account Management 🏦

**Level:** ⭐ Beginner  
**Duration:** 1 hour  
**Learning Mode:** Autonomous (use lessons, videos, AI assistance)

---

## 🧹 Clean Code Reminders

Before you start coding, remember these professional practices:

### ✅ Naming Conventions

- **Classes**: `PascalCase` (e.g., `Book`, `Library`)
- **Methods/Variables**: `camelCase` (e.g., `findBookByTitle()`, `isAvailable`)
- **Constants**: `UPPER_SNAKE_CASE` (e.g., `MAX_CAPACITY`)

### ✅ Method Size

- Keep methods **under 20 lines**
- One method = one responsibility
- If a method does multiple things, split it into smaller methods
- Example: If `displayAllBooks()` becomes too long, create `displayBookInfo(Book book)`

### ✅ File Organization

- Each class in its own file
- File name must match class name exactly

### ✅ Code Quality

- Use meaningful names: `foundBook` not `b`, `searchTitle` not `str`
- Validate all inputs (check for null, empty strings)
- Don't duplicate code - create helper methods
- Use your IDE's auto-format: **Ctrl+Alt+L** (IntelliJ) or **Ctrl+Shift+F** (Eclipse)

### ✅ Comments

- Good code explains itself
- Only add comments for complex business logic
- Example: `// Apply 15% discount for members` is useful
- Example: `// Loop through books` is useless

---

## 📚 Required Concepts

Before starting this exercise, you need to understand:

### ✅ Mandatory Concepts

- [ ] Classes and Objects
- [ ] Attributes (instance variables)
- [ ] Constructors
- [ ] Methods (instance methods)
- [ ] Encapsulation (`private` attributes)
- [ ] Getters and Setters
- [ ] The `this` keyword
- [ ] Method parameters and return types

### 📖 Where to Learn These Concepts

1. **Your course material:**
2. **Video resources:** Search on Bilibili
   - "Java classes and objects tutorial"
   - "Java encapsulation explained"
   - "Java getters and setters"
3. **AI assistance:** Ask your AI assistant specific questions like:
   - "How do I create a constructor in Java?"
   - "What's the difference between public and private?"
   - "How do I validate input in a setter?"

---

## 🎯 Learning Objectives

By completing this exercise, you will:

- Create your first complete Java class from scratch
- Apply encapsulation principles
- Implement data validation
- Write methods with business logic
- Practice clean code conventions

---

## 📋 Exercise Description

You need to create a `BankAccount` class that simulates a simple bank account with basic operations.

### Required Features

Your `BankAccount` class must have:

#### **Attributes** (all `private`):

1. `accountNumber` (String) - The account number
2. `ownerName` (String) - The account owner's name
3. `balance` (double) - The current balance

#### **Constructor**:

- A constructor that takes `accountNumber`, `ownerName`, and `initialBalance` as parameters
- Validate that `initialBalance` is not negative

#### **Methods**:

1. **`deposit(double amount)`** - Add money to the account

   - Validate that amount is positive
   - Add the amount to the balance
   - Print a confirmation message

2. **`withdraw(double amount)`** - Remove money from the account

   - Validate that amount is positive
   - Check if balance is sufficient
   - If yes: subtract from balance and print confirmation
   - If no: print an error message (don't modify balance)

3. **`getBalance()`** - Return the current balance

4. **`getAccountNumber()`** - Return the account number

5. **`getOwnerName()`** - Return the owner name

6. **`displayAccountInfo()`** - Print all account information in a readable format

---

## 💡 Hints and Guidance

### Hint 1: Class Structure

```java
public class BankAccount {
    // Step 1: Declare your private attributes here

    // Step 2: Create your constructor here

    // Step 3: Implement the deposit method

    // Step 4: Implement the withdraw method

    // Step 5: Implement the getters

    // Step 6: Implement displayAccountInfo
}
```

### Hint 2: Constructor Example Pattern

```java
public ClassName(Type parameter1, Type parameter2) {
    this.attribute1 = parameter1;
    this.attribute2 = parameter2;
}
```

### Hint 3: Validation Pattern

```java
public void someMethod(double amount) {
    if (amount <= 0) {
        System.out.println("Error: amount must be positive");
        return;  // Exit the method early
    }
    // Continue with normal logic
}
```

### Hint 4: Checking Sufficient Balance

```java
if (balance >= amount) {
    // Sufficient balance - proceed
} else {
    // Insufficient balance - show error
}
```

---

## 🧪 Testing Your Code

Create a `Main` class to test your `BankAccount`:

```java
public class Main {
    public static void main(String[] args) {
        // Test 1: Create an account
        BankAccount account = new BankAccount("ACC001", "Alice Smith", 1000.0);

        // Test 2: Display account info
        account.displayAccountInfo();

        // Test 3: Deposit money
        account.deposit(500.0);
        System.out.println("Balance after deposit: " + account.getBalance());

        // Test 4: Withdraw money (valid)
        account.withdraw(300.0);
        System.out.println("Balance after withdrawal: " + account.getBalance());

        // Test 5: Withdraw money (insufficient balance)
        account.withdraw(2000.0);

        // Test 6: Invalid operations
        account.deposit(-100.0);  // Should show error
        account.withdraw(-50.0);  // Should show error
    }
}
```

### Expected Output Example:

```
Account Number: ACC001
Owner: Alice Smith
Balance: $1000.0

Deposited: $500.0
Balance after deposit: 1500.0

Withdrawn: $300.0
Balance after withdrawal: 1200.0

Error: Insufficient balance. Available: $1200.0, Requested: $2000.0

Error: Deposit amount must be positive
Error: Withdrawal amount must be positive
```

---

## ✅ Validation Checklist

Before submitting, verify that your code:

### Code Structure

- [ ] Class name is `BankAccount` (PascalCase)
- [ ] All attributes are `private`
- [ ] All method names use camelCase
- [ ] Constructor name matches class name exactly

### Functionality

- [ ] Constructor initializes all attributes correctly
- [ ] Constructor validates initial balance (>= 0)
- [ ] `deposit()` validates positive amounts
- [ ] `deposit()` updates balance correctly
- [ ] `withdraw()` validates positive amounts
- [ ] `withdraw()` checks for sufficient balance
- [ ] `withdraw()` doesn't modify balance if insufficient
- [ ] All getters return correct values
- [ ] `displayAccountInfo()` prints readable information

### Clean Code

- [ ] No magic numbers (use variables for validation thresholds if needed)
- [ ] Meaningful variable names
- [ ] Proper indentation (use IDE auto-format)
- [ ] Clear error messages
- [ ] No code duplication

---

## 🚀 Bonus Challenges (Optional)

If you finish early, try adding these features:

### Bonus 1: Account Type

- Add an `accountType` attribute (String: "Savings" or "Checking")
- Different minimum balance for each type (Savings: $100, Checking: $0)

### Bonus 2: Transaction Counter

- Add a `transactionCount` attribute
- Increment it with each deposit or withdrawal
- Add a `getTransactionCount()` getter

### Bonus 3: Withdrawal Limit

- Maximum withdrawal per transaction: $1000
- Add validation in the `withdraw()` method

### Bonus 4: Account Status

- Add a `isActive` boolean attribute (default: true)
- Add `closeAccount()` and `reopenAccount()` methods
- Prevent operations if account is not active

---

## 🔍 Common Mistakes to Avoid

### ❌ Mistake 1: Making attributes public

```java
// WRONG
public class BankAccount {
    public double balance;  // ❌ Not encapsulated!
}

// CORRECT
public class BankAccount {
    private double balance;  // ✅ Encapsulated
}
```

### ❌ Mistake 2: Not validating inputs

```java
// WRONG
public void deposit(double amount) {
    balance += amount;  // ❌ What if amount is negative?
}

// CORRECT
public void deposit(double amount) {
    if (amount <= 0) {
        System.out.println("Error: amount must be positive");
        return;
    }
    balance += amount;  // ✅ Validated
}
```

### ❌ Mistake 3: Forgetting `this` keyword

```java
// WRONG (might work but confusing)
public BankAccount(String accountNumber, String ownerName, double balance) {
    accountNumber = accountNumber;  // ❌ Assigns parameter to itself!
}

// CORRECT
public BankAccount(String accountNumber, String ownerName, double balance) {
    this.accountNumber = accountNumber;  // ✅ Clear distinction
    this.ownerName = ownerName;
    this.balance = balance;
}
```

### ❌ Mistake 4: Modifying balance on failed withdrawal

```java
// WRONG
public void withdraw(double amount) {
    if (balance < amount) {
        System.out.println("Insufficient balance");
    }
    balance -= amount;  // ❌ Executes even if balance insufficient!
}

// CORRECT
public void withdraw(double amount) {
    if (balance < amount) {
        System.out.println("Insufficient balance");
        return;  // ✅ Exit early
    }
    balance -= amount;
}
```

---

## 📝 Submission Guidelines

### What to Submit:

1. `BankAccount.java` - Your class file
2. `Main.java` - Your test file with all test cases
3. Screenshot or text file of your program output

### File Naming:

- Use proper naming: `BankAccount.java` (not `bankaccount.java` or `Bank_Account.java`)
- One class per file (Java convention)

---

## 💬 Getting Help

### When You're Stuck:

1. **Read the error message carefully**

   - Java errors usually tell you exactly what's wrong
   - Google the error message

2. **Check your course material**

   - Review sections 2.1 to 3.3 of your OOP course

3. **Search for specific concepts**

   - "How to create a constructor in Java"
   - "Java validation in setter method"

4. **Ask your AI assistant**

   - Be specific: "My withdraw method is not checking balance, here's my code: [paste code]"
   - Ask for explanation, not just the answer

5. **Debug with print statements**
   ```java
   System.out.println("Balance before: " + balance);
   System.out.println("Amount: " + amount);
   balance -= amount;
   System.out.println("Balance after: " + balance);
   ```

### Good Questions to Ask:

- ✅ "Why does my constructor need the `this` keyword?"
- ✅ "How can I check if a number is positive in Java?"
- ✅ "My withdraw method isn't working, what am I doing wrong? [code]"

### Bad Questions to Ask:

- ❌ "Can you write the whole exercise for me?"
- ❌ "What's the answer?"

---

## 🎓 Learning Resources

### Recommended Order:

1. Read your course material
2. Watch a 15-20 minute Java OOP tutorial video
3. Start coding! Learn by doing
4. Use AI/documentation when stuck on specific problems

### Key Search Terms for Videos/Documentation:

- "Java class tutorial for beginners"
- "Java encapsulation example"
- "Java constructor explained"
- "Java getters and setters tutorial"

---

**Total: ~60 minutes**

---

## 🎯 Success Criteria

Your exercise is successful if:

1. ✅ All tests in `Main` run without errors
2. ✅ Output matches expected behavior
3. ✅ Code follows clean code principles
4. ✅ All validations work correctly
5. ✅ You understand WHY your code works (not just copy-paste)

---

**Good luck! Remember: The goal is to LEARN, not just to finish. Take your time to understand each concept.** 🚀

**Questions? Use your resources: course material, videos, AI assistance, and experimentation!**
