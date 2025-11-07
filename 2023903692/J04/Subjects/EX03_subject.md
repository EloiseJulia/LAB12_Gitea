# Exercise 3: Room Reservation System 🏢

**Level:** ⭐⭐⭐ Professional  
**Duration:** 1 hour  
**Learning Mode:** Autonomous (use lessons, videos, AI assistance)

---

## 🧹 Clean Code Reminders

Before you start coding, remember these professional practices:

### ✅ Naming Conventions

- **Classes**: `PascalCase` (e.g., `Room`, `Reservation`, `User`)
- **Methods/Variables**: `camelCase` (e.g., `isRoomAvailable()`, `reservationId`)
- **Constants**: `UPPER_SNAKE_CASE` (e.g., `MAX_CAPACITY`, `BOOKING_LIMIT`)

### ✅ Method Size & Responsibility

- Keep methods **under 20 lines**
- One method = one clear responsibility
- Complex logic? Split into private helper methods
- Example: `checkAvailability()` should not also create the reservation

### ✅ File Organization

```
YourName_Exercise3/
├── Room.java
├── User.java
├── Reservation.java
├── ReservationSystem.java
└── Main.java
```

- One class per file
- File name = Class name exactly
- Group related methods together in each class

### ✅ Code Quality

- Meaningful names: `availableRooms` not `list1`, `startTime` not `t1`
- Validate ALL inputs (null checks, range checks, business rules)
- No magic numbers - use named constants
- Format your code: **Ctrl+Alt+L** (IntelliJ) or **Ctrl+Shift+F** (Eclipse)

### ✅ Professional Standards

- Check for conflicts before confirming reservations
- Handle edge cases (same user, overlapping times, past dates)
- Provide clear error messages
- Think about real-world usage

---

## 📚 Required Concepts

Before starting this exercise, you need to understand:

### ✅ From Previous Exercises

- [ ] Classes and Objects
- [ ] Encapsulation and validation
- [ ] Constructors
- [ ] ArrayList and loops
- [ ] Multiple classes working together
- [ ] Search and filtering

### ✅ New Concepts for This Exercise

- [ ] **Working with dates and times** (LocalDateTime)
- [ ] **Complex business logic** (checking overlaps, conflicts)
- [ ] **Multiple object relationships** (User → Reservation → Room)
- [ ] **State management** (available vs reserved)
- [ ] **Data validation** (past dates, capacity limits)
- [ ] **Advanced searching** (by date, by user, by room)

### 📖 Where to Learn These Concepts

1. **Your course material:** Sections 2-3 + Collections
2. **Java DateTime:** Search "Java LocalDateTime tutorial"
3. **Video resources:**
   - "Java LocalDateTime explained"
   - "Java date comparison"
   - "Multiple class interaction Java"
4. **AI assistance:** Ask:
   - "How do I use LocalDateTime in Java?"
   - "How to check if two time periods overlap?"
   - "How to compare dates in Java?"

---

## 🎯 Learning Objectives

By completing this exercise, you will:

- Work with 4 interconnected classes
- Handle date/time logic professionally
- Implement complex business rules
- Validate data at multiple levels
- Create a realistic booking system
- Practice professional problem-solving

---

## 📋 Exercise Description

You need to create a room reservation system for a company. The system manages rooms, users, and reservations with time-based availability.

---

## Part 1: The `Room` Class 🚪

### Required Attributes (all `private`):

1. `roomId` (String) - Unique identifier (e.g., "A101")
2. `name` (String) - Room name (e.g., "Conference Room A")
3. `capacity` (int) - Maximum number of people
4. `hasProjector` (boolean) - Equipment availability

### Required Constructor:

- Takes all 4 parameters
- Validates that capacity > 0
- Validates that roomId and name are not null/empty

### Required Methods:

1. **Getters** for all attributes
2. **`displayInfo()`** - Display room details
3. **`canAccommodate(int numberOfPeople)`** - Returns true if room capacity is sufficient

---

## Part 2: The `User` Class 👤

### Required Attributes (all `private`):

1. `userId` (String) - Unique identifier
2. `name` (String) - User's full name
3. `email` (String) - User's email
4. `department` (String) - User's department

### Required Constructor:

- Takes all 4 parameters
- Validates non-null/non-empty strings
- Validates email contains "@"

### Required Methods:

1. **Getters** for all attributes
2. **`displayInfo()`** - Display user details

---

## Part 3: The `Reservation` Class 📅

### Required Attributes (all `private`):

1. `reservationId` (String) - Unique identifier
2. `room` (Room) - The reserved room
3. `user` (User) - The user who made the reservation
4. `startTime` (LocalDateTime) - Start date and time
5. `endTime` (LocalDateTime) - End date and time
6. `numberOfAttendees` (int) - Number of people attending

### Required Constructor:

- Takes all 6 parameters
- Validates that room and user are not null
- Validates that startTime is before endTime
- Validates that startTime is not in the past
- Validates that numberOfAttendees <= room capacity

### Required Methods:

1. **Getters** for all attributes
2. **`displayInfo()`** - Display reservation details (including room and user info)
3. **`hasConflict(Reservation other)`** - Returns true if this reservation overlaps with another
   - Must check: same room + overlapping time period
4. **`getDuration()`** - Returns duration in hours (as a double)

### 💡 Hint for Time Overlap:

Two time periods overlap if:

- Period A: [start1, end1]
- Period B: [start2, end2]
- They overlap when: start1 < end2 AND start2 < end1

---

## Part 4: The `ReservationSystem` Class 🏢

This is the main class that manages everything.

### Required Attributes (all `private`):

1. `rooms` (ArrayList<Room>) - All available rooms
2. `users` (ArrayList<User>) - All registered users
3. `reservations` (ArrayList<Reservation>) - All reservations

### Required Constructor:

- Takes system name as parameter
- Initializes all three ArrayLists

### Required Methods:

#### Room Management:

1. **`addRoom(Room room)`** - Add a room to the system
2. **`findRoomById(String roomId)`** - Find and return a room
3. **`displayAllRooms()`** - Display all rooms

#### User Management:

4. **`addUser(User user)`** - Add a user to the system
5. **`findUserById(String userId)`** - Find and return a user
6. **`displayAllUsers()`** - Display all users

#### Reservation Management:

7. **`makeReservation(Reservation reservation)`** - Create a reservation

   - Must validate: no conflicting reservations exist
   - Must validate: room capacity sufficient
   - If valid: add to list and return true
   - If invalid: print error and return false

8. **`cancelReservation(String reservationId)`** - Cancel a reservation

   - Find and remove the reservation
   - Return true if found, false if not

9. **`findReservationsByUser(String userId)`** - Return all reservations for a user

10. **`findReservationsByRoom(String roomId)`** - Return all reservations for a room

11. **`findAvailableRooms(LocalDateTime start, LocalDateTime end, int attendees)`**

    - Return rooms that:
      - Have sufficient capacity
      - Have no conflicting reservations in that time period

12. **`displayAllReservations()`** - Display all reservations

13. **`displayUpcomingReservations()`** - Display only future reservations (after current time)

14. **`getTotalReservations()`** - Return count of all reservations

---

## 💡 Hints and Guidance

### Hint 1: Working with LocalDateTime

```java
import java.time.LocalDateTime;

// Get current time
LocalDateTime now = LocalDateTime.now();

// Create specific time
LocalDateTime meetingTime = LocalDateTime.of(2025, 11, 15, 14, 30);

// Compare times
if (time1.isBefore(time2)) { }
if (time1.isAfter(time2)) { }

// Check if time is in the past
if (startTime.isBefore(LocalDateTime.now())) {
    // This is in the past
}
```

### Hint 2: Checking Time Overlap

Two reservations conflict if they're for the same room AND their times overlap.
You need to check both conditions.

### Hint 3: Finding Available Rooms

1. Loop through all rooms
2. For each room, check if it has capacity
3. Then check if it has any conflicting reservations in that time period
4. If no conflicts and sufficient capacity, add to results

### Hint 4: Checking for Conflicts

When making a new reservation:

1. Get all existing reservations for that room
2. Check if the new reservation conflicts with any of them
3. Use the `hasConflict()` method from Reservation class

### Hint 5: Filtering by Date

To display only upcoming reservations:

1. Get current time with `LocalDateTime.now()`
2. Loop through all reservations
3. Check if startTime is after current time
4. Display only those

### Hint 6: Validation Layers

Validate at multiple levels:

- In Reservation constructor (basic validation)
- In ReservationSystem.makeReservation() (business logic validation)

---

## 🧪 Testing Your Code

Create a comprehensive `Main` class to test all features:

```java
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        // Initialize system
        ReservationSystem system = new ReservationSystem("Company HQ");

        // Create rooms
        Room room1 = new Room("A101", "Small Meeting Room", 4, false);
        Room room2 = new Room("A102", "Conference Room", 12, true);
        Room room3 = new Room("B201", "Board Room", 20, true);

        system.addRoom(room1);
        system.addRoom(room2);
        system.addRoom(room3);

        // Create users
        User user1 = new User("U001", "Alice Johnson", "alice@company.com", "Engineering");
        User user2 = new User("U002", "Bob Smith", "bob@company.com", "Marketing");

        system.addUser(user1);
        system.addUser(user2);

        // Create reservations
        LocalDateTime tomorrow2pm = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);
        LocalDateTime tomorrow4pm = LocalDateTime.now().plusDays(1).withHour(16).withMinute(0);

        Reservation res1 = new Reservation("R001", room1, user1, tomorrow2pm, tomorrow4pm, 3);
        system.makeReservation(res1);

        // Test conflict - same room, overlapping time
        LocalDateTime tomorrow3pm = LocalDateTime.now().plusDays(1).withHour(15).withMinute(0);
        LocalDateTime tomorrow5pm = LocalDateTime.now().plusDays(1).withHour(17).withMinute(0);
        Reservation res2 = new Reservation("R002", room1, user2, tomorrow3pm, tomorrow5pm, 2);
        system.makeReservation(res2);  // Should fail - conflict!

        // Test success - different room
        Reservation res3 = new Reservation("R003", room2, user2, tomorrow3pm, tomorrow5pm, 8);
        system.makeReservation(res3);  // Should succeed

        // Display all reservations
        System.out.println("\n=== All Reservations ===");
        system.displayAllReservations();

        // Find available rooms
        System.out.println("\n=== Available Rooms Tomorrow 2-4pm ===");
        ArrayList<Room> available = system.findAvailableRooms(tomorrow2pm, tomorrow4pm, 5);
        for (Room room : available) {
            System.out.println(room.getName());
        }

        // Test more scenarios...
    }
}
```

### Expected Behavior:

- First reservation succeeds
- Second reservation fails (conflict detected)
- Third reservation succeeds (different room)
- Available rooms query returns only non-conflicting rooms
- All validations work correctly

---

## ✅ Validation Checklist

Before submitting, verify:

### Room Class

- [ ] All attributes private with proper getters
- [ ] Constructor validates capacity > 0
- [ ] Constructor validates non-null/non-empty strings
- [ ] `canAccommodate()` works correctly

### User Class

- [ ] All attributes private with proper getters
- [ ] Constructor validates email format
- [ ] Constructor validates non-null/non-empty strings

### Reservation Class

- [ ] All attributes private with proper getters
- [ ] Constructor validates all business rules
- [ ] `hasConflict()` correctly detects overlapping times
- [ ] `getDuration()` calculates correctly

### ReservationSystem Class

- [ ] All three ArrayLists properly initialized
- [ ] `makeReservation()` checks for conflicts
- [ ] `makeReservation()` validates capacity
- [ ] `findAvailableRooms()` filters correctly
- [ ] `findReservationsByUser()` returns all user's reservations
- [ ] `displayUpcomingReservations()` filters by current time
- [ ] All search methods handle "not found" cases

### Clean Code

- [ ] No method longer than 20 lines
- [ ] Clear method and variable names
- [ ] No code duplication
- [ ] Proper file organization (one class per file)
- [ ] Used IDE auto-format
- [ ] No magic numbers

### Professional Quality

- [ ] Handles all edge cases gracefully
- [ ] Provides clear error messages
- [ ] Prevents invalid reservations
- [ ] Works with real date/time logic

---

## 🚀 Bonus Challenges (Optional)

### Bonus 1: Reservation Duration Limits

- Add minimum duration (15 minutes)
- Add maximum duration (8 hours)
- Validate in Reservation constructor

### Bonus 2: Peak Hours Pricing

- Add `calculateCost()` method to Reservation
- Peak hours (9am-5pm): $50/hour
- Off-peak: $25/hour

### Bonus 3: Recurring Reservations

- Add method: `makeRecurringReservation(Reservation template, int numberOfWeeks)`
- Creates multiple reservations (same time, different dates)
- Checks availability for each week

### Bonus 4: Room Equipment Filtering

- Add `hasWhiteboard` attribute to Room
- Update `findAvailableRooms()` to accept equipment requirements
- Filter by equipment availability

### Bonus 5: Statistics Dashboard

- `getMostPopularRoom()` - Room with most reservations
- `getMostActiveUser()` - User with most reservations
- `getAverageReservationDuration()` - Average across all reservations
- `getRoomUtilizationRate(String roomId)` - Percentage of time booked

### Bonus 6: Waiting List

- If room unavailable, add user to waiting list
- When reservation cancelled, notify waiting list users

---

## 🔍 Common Mistakes to Avoid

### ❌ Mistake 1: Not checking for null

Always validate object references before using them.

### ❌ Mistake 2: Comparing dates with ==

Use `.isBefore()`, `.isAfter()`, or `.isEqual()` for LocalDateTime comparison.

### ❌ Mistake 3: Incomplete conflict checking

You must check BOTH same room AND overlapping time. Missing either gives wrong results.

### ❌ Mistake 4: Not initializing ArrayLists

All three ArrayLists must be initialized in the constructor.

### ❌ Mistake 5: Forgetting edge cases

- What if start time = end time?
- What if numberOfAttendees = 0?
- What if reservation is for yesterday?
  Test these scenarios!

### ❌ Mistake 6: Methods doing too much

If your `makeReservation()` is 50 lines, you need helper methods:

- `hasConflictingReservations(Reservation res)`
- `validateReservation(Reservation res)`

---

## 💬 Getting Help

### When You're Stuck:

1. **LocalDateTime issues?**

   - Search: "Java LocalDateTime tutorial"
   - Search: "Java compare two dates"
   - Ask AI: "How do I check if LocalDateTime is in the past?"

2. **Time overlap logic confusing?**

   - Draw it on paper with timeline
   - Ask AI: "Explain time interval overlap algorithm"
   - Test with simple examples first

3. **Too many conflicts?**

   - Add debug prints in `hasConflict()` method
   - Print the times being compared
   - Verify your overlap logic

4. **Methods too long?**
   - Identify distinct steps in the method
   - Extract each step into private helper method
   - Ask AI: "How to refactor long method in Java?"

### Debugging Strategy:

```java
System.out.println("=== DEBUG ===");
System.out.println("Checking conflict between:");
System.out.println("Res1: " + res1.getStartTime() + " to " + res1.getEndTime());
System.out.println("Res2: " + res2.getStartTime() + " to " + res2.getEndTime());
System.out.println("Same room? " + (res1.getRoom() == res2.getRoom()));
System.out.println("=============");
```

---

## 🎓 Learning Resources

### Essential Topics:

1. **Java LocalDateTime**

   - Creating dates/times
   - Comparing dates
   - Adding/subtracting time

2. **Complex object relationships**

   - Objects referencing other objects
   - Navigation through object graph

3. **Business logic validation**
   - Multiple validation layers
   - Checking complex conditions

### Recommended Searches:

- "Java LocalDateTime practical examples"
- "Java time overlap detection"
- "Multiple class interaction Java OOP"
- "Java business logic validation"

---

**Total: ~60 minutes**

**Note:** This is challenging! Don't worry if you need more time. Focus on understanding over speed.

---

## 🎯 Success Criteria

Your exercise is successful if:

1. ✅ All 4 classes compile without errors
2. ✅ Reservations prevent conflicts correctly
3. ✅ Past dates are rejected
4. ✅ Capacity limits are enforced
5. ✅ Available room search works accurately
6. ✅ All validations catch invalid input
7. ✅ Code is clean and well-organized (methods < 20 lines)
8. ✅ You understand the business logic

---

## 📝 Submission Guidelines

### What to Submit:

```
YourName_Exercise3/
├── Room.java
├── User.java
├── Reservation.java
├── ReservationSystem.java
└── Main.java
```

Plus:

- Screenshot of successful test runs
- Screenshot of conflict detection working
- Brief explanation of your conflict detection logic (2-3 sentences)

---

## 🏆 Professional Achievement

Completing this exercise demonstrates you can:

- ✅ Build multi-class systems
- ✅ Handle real-world business logic
- ✅ Work with dates and times
- ✅ Implement complex validation
- ✅ Think like a professional developer

**This is portfolio-quality work! Take your time and do it right.** 💪

---

**Good luck! This is the most challenging exercise yet, but you have all the skills needed. Break it down into small steps, test frequently, and use your resources wisely!** 🚀
