# J09 Lab: Movie Rating API - Mini Project

**Objective:** Build a small REST API from scratch applying Clean Code principles  
**Goal:** Practice for your final project

---

## 🎯 What You'll Build

A **Movie Rating API** where users can:

- View all movies
- View a specific movie with its details
- Add ratings to movies (1-5 stars)
- View all ratings for a movie
- Get the average rating for a movie

**Important:** This is practice! You should code everything yourself following the principles from today's lecture.

---

## 📋 API Requirements

Your API must support these 5 endpoints:

| Method | Endpoint                       | Description                 | Returns                             |
| ------ | ------------------------------ | --------------------------- | ----------------------------------- |
| GET    | `/api/movies`                  | Get all movies              | List of movies with average ratings |
| GET    | `/api/movies/{id}`             | Get movie details           | Movie details with average rating   |
| POST   | `/api/ratings`                 | Add a rating to a movie     | Created rating details              |
| GET    | `/api/ratings/movie/{movieId}` | Get all ratings for a movie | List of ratings                     |
| GET    | `/api/movies/{id}/average`     | Get average rating          | Average rating as number            |

---

## 🗂️ Required Project Structure

Create this package structure:

```
src/main/java/com/movies/
├── controller/
│   ├── MovieController.java
│   └── RatingController.java
├── service/
│   ├── MovieService.java
│   └── RatingService.java
├── repository/
│   ├── MovieRepository.java
│   └── RatingRepository.java
├── model/
│   ├── Movie.java
│   └── Rating.java
├── dto/
│   ├── MovieResponse.java
│   ├── AddRatingRequest.java
│   └── RatingResponse.java
├── exception/
│   ├── MovieException.java
│   ├── MovieNotFoundException.java
│   ├── InvalidRatingException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
└── MovieApplication.java
```

---

## 🚀 Step-by-Step Instructions

💡 **Important:** Remember to import necessary classes as you code. Your IDE will help with auto-import (Alt+Enter in IntelliJ, Ctrl+Shift+O in Eclipse). Common imports you'll need:

- `java.time.LocalDateTime`
- `javax.validation.constraints.*` (for @NotNull, @Min, @Max, etc.)
- `javax.servlet.http.HttpServletRequest`
- `org.springframework.validation.annotation.Validated`

---

### Step 1: Setup Spring Boot Project (5 minutes)

1. Create new Spring Boot project with these dependencies:

   - Spring Web
   - Spring Data JPA
   - H2 Database
   - Validation

2. Configure `application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:moviedb
spring.datasource.driverClassName=org.h2.Driver
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

---

### Step 2: Create Entities (10 minutes)

#### Movie Entity

Create a `Movie` entity with:

- `id` (Long, auto-generated)
- `title` (String)
- `director` (String)
- `releaseYear` (Integer)
- `genre` (String)
- `ratings` (One-to-Many relationship with Rating)

**Requirements:**

- Use `@Entity` annotation
- Use `@Id` and `@GeneratedValue` for the id
- Use `@OneToMany(mappedBy = "movie")` for ratings relationship
- Add a **no-arg constructor** (required by JPA)
- Add a **constructor with parameters** (title, director, releaseYear, genre) - excludes id and ratings
- Add getters and setters

#### Rating Entity

Create a `Rating` entity with:

- `id` (Long, auto-generated)
- `movie` (Many-to-One relationship with Movie)
- `userName` (String)
- `stars` (Integer, should be 1-5)
- `comment` (String, optional)
- `createdAt` (LocalDateTime)

**Requirements:**

- Use `@Entity` annotation
- Use `@ManyToOne` and `@JoinColumn(name = "movie_id")` for movie relationship
- Add constructors, getters, setters

⚠️ **Clean Code Check:**

- Are all field names clear and descriptive?
- Did you avoid abbreviations?

---

### Step 3: Create Repositories (5 minutes)

Create two repository interfaces:

#### MovieRepository

- Extend `JpaRepository<Movie, Long>`
- Add custom query method to find movies by genre
- Add custom query method to find movies by release year

#### RatingRepository

- Extend `JpaRepository<Rating, Long>`
- Add custom query method to find all ratings by movie ID

💡 **Hint:** Spring Data JPA can generate queries from method names like `findByGenre(String genre)`

**✅ Checkpoint:** After this step, try running your application. Check the H2 console at `http://localhost:8080/h2-console` (use credentials from application.properties). You should see the `Movie` and `Rating` tables created automatically by Hibernate.

---

### Step 4: Create DTOs (15 minutes)

**Remember:** Never expose `@Entity` classes directly in your API!

#### AddRatingRequest

This DTO is used when someone adds a new rating (POST request).

**Required fields:**

- `movieId` (Long) - with `@NotNull` validation
- `userName` (String) - with `@NotBlank` and `@Size(min=2, max=50)` validation
- `stars` (Integer) - with `@NotNull`, `@Min(1)`, and `@Max(5)` validation
- `comment` (String, optional) - with `@Size(max=500)` validation

Add appropriate validation error messages in English!

#### MovieResponse

This DTO is returned when getting movie information.

**Required fields:**

- `id` (Long)
- `title` (String)
- `director` (String)
- `releaseYear` (Integer)
- `genre` (String)
- `averageRating` (Double) - can be null if no ratings
- `totalRatings` (Integer)

#### RatingResponse

This DTO is returned when getting rating information.

**Required fields:**

- `id` (Long)
- `userName` (String)
- `stars` (Integer)
- `comment` (String)
- `createdAt` (LocalDateTime)

⚠️ **Clean Code Check:**

- Did you use clear, descriptive names?
- Did you add getters and setters?
- Did you add constructors?

---

### Step 5: Create Custom Exceptions (10 minutes)

#### Base Exception

Create `MovieException` that extends `RuntimeException`:

- Constructor that takes a String message
- Pass the message to the parent constructor

#### Specific Exceptions

Create two specific exception classes that extend `MovieException`:

1. **MovieNotFoundException**

   - Constructor takes a Long id
   - Message should be: "Movie with id {id} not found"

2. **InvalidRatingException**
   - Constructor takes a String message
   - Pass message to parent
   - Use this when business rules are violated (though validation should catch most cases)

#### ErrorResponse Class

Create a class to standardize error responses with these fields:

- `timestamp` (LocalDateTime) - set to now in constructor
- `status` (int) - HTTP status code
- `error` (String) - error type
- `message` (String) - error message
- `path` (String) - request path

Add a constructor that takes (status, error, message, path) and sets timestamp automatically.
Add getters for all fields.

#### GlobalExceptionHandler

Create a class with `@RestControllerAdvice` that handles:

1. **MovieNotFoundException**

   - Should return 404 (NOT_FOUND)
   - Use `@ExceptionHandler(MovieNotFoundException.class)`
   - Return `ResponseEntity<ErrorResponse>`

2. **InvalidRatingException**

   - Should return 400 (BAD_REQUEST)

3. **MethodArgumentNotValidException** (for validation errors)

   - Should return 400 (BAD_REQUEST)
   - Extract validation error messages from `ex.getBindingResult().getFieldErrors()`

4. **Generic Exception**
   - Should return 500 (INTERNAL_SERVER_ERROR)
   - Message: "An unexpected error occurred"

💡 **Hint:** Each handler method needs `HttpServletRequest` parameter to get the request URI

⚠️ **Clean Code Check:**

- Are your exception names clear?
- Do they follow the naming pattern (NounException)?

---

### Step 6: Create Services (10 minutes)

#### MovieService

Create a service class with `@Service` annotation.

**Required methods:**

1. `List<MovieResponse> getAllMovies()`

   - Get all movies from repository
   - For each movie, calculate average rating
   - Convert to MovieResponse DTOs
   - Return list

2. `MovieResponse getMovieById(Long id)`

   - Find movie by id
   - If not found, throw MovieNotFoundException
   - Calculate average rating
   - Convert to MovieResponse DTO
   - Return response

3. `Double getAverageRating(Long movieId)`
   - Check if movie exists (throw exception if not)
   - Get all ratings for this movie
   - Calculate average of stars
   - Return average (or **null** if no ratings yet)

**Helper method to create:**

- `MovieResponse convertToResponse(Movie movie)`
  - Convert Movie entity to MovieResponse DTO
  - Calculate and set averageRating
  - Count and set totalRatings

⚠️ **Remember:**

- No magic numbers! Create constants: `private static final int MIN_RATING = 1;`
- Keep methods short (< 20 lines)
- Each method should do ONE thing

#### RatingService

Create a service class with `@Service` annotation.

**Required methods:**

1. `RatingResponse addRating(AddRatingRequest request)`

   - Validate that movie exists (throw MovieNotFoundException if not)
   - Create new Rating entity
   - Set all fields (movie, userName, stars, comment)
   - Set createdAt to LocalDateTime.now()
   - Save rating to repository
   - Convert to RatingResponse DTO
   - Return response

2. `List<RatingResponse> getRatingsByMovieId(Long movieId)`
   - Validate that movie exists (throw exception if not)
   - Get all ratings for this movie from repository
   - Convert each rating to RatingResponse DTO
   - Return list

**Helper method to create:**

- `RatingResponse convertToResponse(Rating rating)`
  - Convert Rating entity to RatingResponse DTO

⚠️ **Clean Code Check:**

- Did you inject repositories using constructor injection?
- Are your method names verbs?
- Did you extract conversion logic into separate methods?

---

- Save rating to repository
- Convert to RatingResponse DTO
- Return response

2. `List<RatingResponse> getRatingsByMovieId(Long movieId)`
   - Validate that movie exists
   - Get all ratings for this movie from repository
   - Convert each rating to RatingResponse DTO
   - Return list

---

### Step 7: Create Controllers (5 minutes)

#### MovieController

Create a controller with `@RestController` and `@RequestMapping("/api/movies")`.

**Required endpoints:**

1. `GET /api/movies` → `getAllMovies()`

   - Call movieService.getAllMovies()
   - Return ResponseEntity.ok() with the list

2. `GET /api/movies/{id}` → `getMovieById(@PathVariable Long id)`

   - Call movieService.getMovieById(id)
   - Return ResponseEntity.ok() with the movie

3. `GET /api/movies/{id}/average` → `getAverageRating(@PathVariable Long id)`
   - Call movieService.getAverageRating(id)
   - Return ResponseEntity.ok() with the average

#### RatingController

Create a controller with `@RestController` and `@RequestMapping("/api/ratings")`.

**Required endpoints:**

1. `POST /api/ratings` → `addRating(@Valid @RequestBody AddRatingRequest request)`

   - Call ratingService.addRating(request)
   - Return ResponseEntity.status(HttpStatus.CREATED) with the rating

2. `GET /api/ratings/movie/{movieId}` → `getRatingsByMovie(@PathVariable Long movieId)`
   - Call ratingService.getRatingsByMovieId(movieId)
   - Return ResponseEntity.ok() with the list

⚠️ **Clean Code Check:**

- Are your controllers thin? (No business logic!)
- Did you use proper HTTP status codes?
- Did you use @Valid for validation?

**✅ Checkpoint:** After this step, run your application. Try accessing `http://localhost:8080/api/movies` - it should return an empty list `[]` (no data yet). This confirms your endpoints are working!

---

### Step 8: Add Test Data (5 minutes)

In your `MovieApplication.java` main class, add a `@Bean` method to insert test data:

```java
@Bean
CommandLineRunner initDatabase(MovieRepository movieRepo) {
    return args -> {
        // Create and save 3 movies using your Movie constructor
        // Example with constructor: new Movie(title, director, year, genre)
        // Or use setters if you prefer

        movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
        movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
        movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
    };
}
```

**Note:** Adjust the Movie constructor call based on how you created your constructor in Step 2.

---

## 🧪 Testing Your API

Use REST client to test:

### Test 1: Get all movies

```
GET http://localhost:8080/api/movies
```

Expected: List of 3 movies with averageRating = null (no ratings yet)

### Test 2: Get movie by ID

```
GET http://localhost:8080/api/movies/1
```

Expected: Movie details with id 1

### Test 3: Get movie with invalid ID

```
GET http://localhost:8080/api/movies/999
```

Expected: 404 error with ErrorResponse format

### Test 4: Add a rating

```
POST http://localhost:8080/api/ratings
Content-Type: application/json

{
    "movieId": 1,
    "userName": "John Doe",
    "stars": 5,
    "comment": "Amazing movie!"
}
```

Expected: 201 CREATED with rating details

### Test 5: Add invalid rating (test validation)

```
POST http://localhost:8080/api/ratings
Content-Type: application/json

{
    "movieId": 1,
    "userName": "A",
    "stars": 6,
    "comment": ""
}
```

Expected: 400 BAD REQUEST with validation error messages

### Test 6: Get ratings for a movie

```
GET http://localhost:8080/api/ratings/movie/1
```

Expected: List of ratings for movie 1

### Test 7: Get average rating

```
GET http://localhost:8080/api/movies/1/average
```

Expected: Average rating number (e.g., 5.0)

### Test 8: Add more ratings with different stars

Add ratings with 3, 4, and 5 stars, then check the average updates correctly.

---

## ✅ Final Checklist

Before submitting, verify:

### Clean Code & Architecture

- [ ] All classes have clear, descriptive names
- [ ] All methods have clear, descriptive names (verbs for actions)
- [ ] All variables have clear, descriptive names (nouns)
- [ ] No magic numbers (1, 5, etc. should be constants)
- [ ] All methods are short (< 20 lines each)
- [ ] Each class has Single Responsibility
- [ ] Proper package structure (controller/service/repository/model/dto/exception)
- [ ] **All comments and strings in English**

### Exception Handling

- [ ] Custom exception classes created
- [ ] GlobalExceptionHandler with @RestControllerAdvice
- [ ] ErrorResponse class with consistent format
- [ ] Correct HTTP status codes (404, 400, 500)
- [ ] Clear, helpful error messages

### DTO Pattern

- [ ] Request DTOs with validation annotations
- [ ] Response DTOs with all necessary fields
- [ ] No @Entity classes exposed in controllers
- [ ] Mapping methods (entity → DTO) in services
- [ ] Validation works (test with invalid data)

### Functionality

- [ ] All 5 endpoints work correctly
- [ ] Can view all movies
- [ ] Can view specific movie
- [ ] Can add ratings
- [ ] Can view ratings for a movie
- [ ] Average rating calculates correctly
- [ ] Error handling works (test with invalid IDs)

### Code Quality

- [ ] Code compiles without errors
- [ ] No unused imports
- [ ] Consistent code formatting
- [ ] Constructor injection used (not @Autowired on fields)

---

## 🚀 Bonus Challenges (Optional)

If you finish early and want extra practice:

### Bonus 1: Add Logging (5-10 min)

- Import SLF4J Logger in your services
- Add log statements:
  - `log.info()` when rating is added successfully
  - `log.warn()` when movie not found
  - `log.error()` for unexpected errors

### Bonus 2: Add Query Filtering (10 min)

- Add endpoint: `GET /api/movies?genre=Sci-Fi`
- Add endpoint: `GET /api/movies?year=1999`
- Implement in service using existing repository methods

### Bonus 3: Add MovieDetailsResponse (10 min)

- Create new DTO that includes the movie AND its ratings
- Add endpoint: `GET /api/movies/{id}/details`
- Should return movie info with embedded list of ratings

### Bonus 4: Write Unit Tests (10 min)

Write 2-3 tests for your service:

- Test successful rating creation
- Test MovieNotFoundException is thrown
- Test average calculation

---

## 💡 Hints (Only look if stuck!)

### Hint 1: Entity Relationships

```java
// In Movie entity
@OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
private List<Rating> ratings = new ArrayList<>();

// In Rating entity
@ManyToOne
@JoinColumn(name = "movie_id")
private Movie movie;
```

---

### Hint 2: Calculate Average Rating

```java
public Double getAverageRating(Long movieId) {
    List<Rating> ratings = ratingRepository.findByMovieId(movieId);
    if (ratings.isEmpty()) {
        return null;  // No ratings yet
    }
    double sum = ratings.stream()
        .mapToInt(Rating::getStars)
        .sum();
    return sum / ratings.size();
}
```

---

### Hint 3: Validation Error Handling

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponse> handleValidationErrors(
    MethodArgumentNotValidException ex, HttpServletRequest request) {

    String errors = ex.getBindingResult().getFieldErrors().stream()
        .map(error -> error.getField() + ": " + error.getDefaultMessage())
        .collect(Collectors.joining(", "));

    ErrorResponse errorResponse = new ErrorResponse(
        HttpStatus.BAD_REQUEST.value(),
        "Validation Failed",
        errors,
        request.getRequestURI()
    );

    return ResponseEntity.badRequest().body(errorResponse);
}
```

---

### Hint 4: Constructor Injection

```java
@Service
public class MovieService {
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository,
                       RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
}
```

---

## 🎯 Expected Time Breakdown

- Step 1: Setup (5 min)
- Step 2: Entities (10 min)
- Step 3: Repositories (5 min)
- Step 4: DTOs (15 min)
- Step 5: Exceptions (10 min)
- Step 6: Services (10 min)
- Step 7: Controllers (5 min)
- Step 8: Test Data & Testing (5-10 min)

**Total: ~60 minutes**

---

## 📚 What You're Practicing

This mini-project covers:
✅ Clean Code principles (naming, short methods, no magic numbers)
✅ Exception handling (custom exceptions, global handler)
✅ DTO pattern (separation of concerns)
✅ Layered architecture (Controller → Service → Repository)
✅ REST API design (proper HTTP methods and status codes)
✅ Validation (Bean Validation annotations)

**These are the exact skills needed for your final project!**

The main differences with your final project:

- More complex domain (restaurants, tables, time slots)
- More business rules (availability, capacity, overlapping)
- Authentication with JWT (J10 - next class!)

---

## 🔗 What's Next?

- **J10:** Security & Authentication (JWT)
- **J11-J12:** Final Project Development
- **Evaluation:**

**Good luck! 🚀**
