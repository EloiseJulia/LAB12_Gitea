
## Exercise 3: Game Score Manager

### Objective
Create a game score tracking system that demonstrates mastery of all control structures (including do-while, break, continue, switch expressions) and the differences between primitives and wrappers.

### Requirements

Create a program `GameScoreManager.java` that manages scores for multiple players in a game:

1. **Main Menu** (use modern switch expression with `→`):
   ```
   === Game Score Manager ===
   1. Add player score
   2. View all scores
   3. Find player by score range
   4. Calculate statistics
   5. Reset scores
   6. Exit
   ```

2. **Data Storage**:
   - Use `ArrayList<Integer>` for scores (wrapper, can be null)
   - Use `ArrayList<String>` for player names
   - Parallel arrays: index i has player name and score

3. **Feature Implementation**:

   **A. Add player score (Option 1)**:
   - Use **do-while loop** to validate player name (cannot be empty)
   - Use **do-while loop** to validate score (0-100 range)
   - Allow adding null score (player registered but no score yet)
   - Ask: "Has player scored yet? (y/n)"
     - If 'n': store `null` in ArrayList (demonstrate wrapper can be null)
     - If 'y': ask for score (0-100)

   **B. View all scores (Option 2)**:
   - Use **for-each loop** to display all players
   - Use **continue** to skip players with null scores
   - Display format: `Player: John | Score: 85`
   - Display format for null: `Player: Jane | Score: Not yet scored`
   - Show total count and count of players who haven't scored

   **C. Find by score range (Option 3)**:
   - Ask for min and max score
   - Use **traditional for loop** with index
   - Use **break** if 5 matches found (don't show more)
   - Display message: "Showing first 5 matches only" if stopped early
   - Skip null scores with **continue**

   **D. Calculate statistics (Option 4)**:
   - Count: scored players vs not scored (null vs not null)
   - Average score (only for players with scores, not null)
   - Highest score
   - Lowest score
   - **Handle edge case**: All scores are null
   - **Demonstrate**: null check on wrappers (`score == null`)

   **E. Reset scores (Option 5)**:
   - Ask for confirmation (y/n) using **do-while**
   - Use **switch expression** (modern `→` syntax) to handle choice:
     ```java
     String result = switch (choice) {
         case "y", "Y" -> "All scores reset!";
         case "n", "N" -> "Reset cancelled.";
         default -> "Invalid choice.";
     };
     ```
   - If confirmed, set all scores to null (not remove, just nullify)

4. **Main Menu Logic**:
   - Use **modern switch expression** with `→` for menu
   - Return a status message from each case
   - Print the status message after switch
   - Example structure:
     ```java
     String message = switch (choice) {
         case 1 -> { /* add player logic */ yield "Player added!"; }
         case 2 -> { /* view logic */ yield "Scores displayed."; }
         // ... etc
     };
     System.out.println(message);
     ```

### Example Output

```
=== Game Score Manager ===
1. Add player score
2. View all scores
3. Find player by score range
4. Calculate statistics
5. Reset scores
6. Exit

Choose option: 1

Enter player name (cannot be empty): 
[user enters nothing]
❌ Name cannot be empty!

Enter player name (cannot be empty): John

Has player scored yet? (y/n): y

Enter score (0-100): 150
❌ Score must be between 0 and 100!

Enter score (0-100): 85
✓ Player John added with score 85

Choose option: 1
Enter player name: Jane
Has player scored yet? (y/n): n
✓ Player Jane added (no score yet)

Choose option: 2

--- All Scores ---
Player: John | Score: 85
Player: Jane | Score: Not yet scored
---
Total players: 2
Players without scores: 1

Choose option: 3
Enter minimum score: 80
Enter maximum score: 90

--- Players in range 80-90 ---
1. John: 85

Choose option: 4

--- Statistics ---
Total players: 2
Players scored: 1
Players not scored: 1

Scores only (excluding nulls):
  Average: 85.0
  Highest: 85
  Lowest: 85

Choose option: 5
⚠️  This will reset all scores to 'not scored'. Continue? (y/n): y
✓ All scores reset!

Choose option: 6
Goodbye!
```

### Key Requirements to Demonstrate

✅ **do-while loops**: For input validation (at least 2 places)  
✅ **break statement**: Stop after finding 5 matches  
✅ **continue statement**: Skip null scores in iteration  
✅ **Modern switch expression** with `→`: For menu and reset confirmation  
✅ **Wrapper null handling**: Store and check for null Integer values  
✅ **All loop types**: while (menu), do-while (validation), for (indexed), for-each (display)

### Grading Criteria

- **Switch expression usage**
  - Modern `→` syntax used correctly
  - At least 2 switch expressions in program
  
- **do-while loops**
  - Input validation with do-while (name and score)
  - Loops until valid input received
  
- **break and continue**
  - break used to limit search results
  - continue used to skip null scores
  - Clear comments explaining why used
  
- **Wrapper null handling**
  - Correctly stores null in ArrayList<Integer>
  - Properly checks for null before using values
  - Demonstrates understanding of wrapper vs primitive
  
- **All control structures**
  - Uses: while, do-while, for, for-each appropriately
  
- **Code quality**
  - Clean structure
  - Clear variable names
  - Appropriate comments on control flow

### Tips for This Exercise

💡 **Modern switch expression syntax**:
```java
// Old style (don't use this)
switch (x) {
    case 1:
        System.out.println("One");
        break;
    default:
        System.out.println("Other");
}

// New style (use this!)
String result = switch (x) {
    case 1 -> "One";
    default -> "Other";
};
System.out.println(result);

// With code block and yield
String result = switch (x) {
    case 1 -> {
        // multiple statements
        yield "One";
    }
    default -> "Other";
};
```

💡 **Wrapper null checks**:
```java
Integer score = null;  // Valid for wrapper
if (score == null) {
    System.out.println("No score yet");
} else {
    System.out.println("Score: " + score);
}
```

💡 **break vs continue**:
- `break`: Exit the loop completely
- `continue`: Skip to next iteration

---

## Bonus Challenge

Extend **Exercise 2** to include:

1. **Overflow detection**: 
   - Detect if any operations caused overflow
   - Warn the user when this happens

2. **Type conversion recommendations**:
   - Show what data would be lost if user converts from double to int
   - Calculate precision loss percentage

3. **Advanced statistics**:
   - Median value
   - Standard deviation
   - Mode (most frequent value)

---

## Tips for Success

✅ **Use the right collection**: `ArrayList<Integer>` or `ArrayList<Double>` (not primitive arrays)

✅ **Remember**: Collections need wrapper objects, not primitives

✅ **Error handling**: Wrap parsing operations in try-catch blocks

✅ **Use wrapper utilities**: `Integer.parseInt()`, `Double.parseDouble()`, `Integer.MAX_VALUE`, etc.

✅ **Choose control structures wisely**: 
   - Menu → switch or if-else
   - Validation → do-while
   - Processing collections → for-each

✅ **Test edge cases**: Empty input, invalid format, extreme values

Good luck! 🚀