package com.integration;

import com.example.Movie.MovieApplication; // 添加主应用类引用
import com.example.Movie.dto.AddRatingRequest;
import com.example.Movie.dto.MovieResponse;
import com.example.Movie.dto.RatingResponse;
import com.example.Movie.model.Movie;
import com.example.Movie.model.Rating;
import com.example.Movie.model.User;
import com.example.Movie.repository.MovieRepository;
import com.example.Movie.repository.RatingRepository;
import com.example.Movie.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 集成测试 - 最简单解决方案
 */
@SpringBootTest(classes = MovieApplication.class) // 显式指定主应用类
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
// 移除 @ContextConfiguration，使用 @SpringBootTest 指定 classes
class MovieApiIntegrationTest {

    /**
     * 测试配置类 - 告诉Spring从哪里扫描组件
     */
    @TestConfiguration
    @ComponentScan(basePackages = "com.example.Movie")
    static class Config {
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                    .anyRequest().permitAll()
                );
            return http.build();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepository userRepository;

    private Movie testMovie;
    private User testUser;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User();
        testUser.setUsername("integrationuser");
        testUser.setEmail("integration@test.com");
        testUser.setPassword("password");
        testUser.setEnabled(true);
        testUser.setDeleted(false);
        testUser = userRepository.save(testUser);

        testMovie = new Movie();
        testMovie.setTitle("Integration Test Movie");
        testMovie.setDirector("Integration Director");
        testMovie.setReleaseYear(2023);
        testMovie.setGenre("Integration");
        testMovie.setDeleted(false);
        testMovie = movieRepository.save(testMovie);
    }

    @Test
    void testCreateAndRetrieveMovie() throws Exception {
        String movieJson = """
            {
                "title": "New Integration Movie",
                "director": "New Integration Director",
                "releaseYear": 2024,
                "genre": "Test Genre"
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(movieJson))
                .andExpect(status().isOk())
                .andReturn();

        MovieResponse createdMovie = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                MovieResponse.class
        );

        assertNotNull(createdMovie);
        assertEquals("New Integration Movie", createdMovie.getTitle());
        assertEquals("New Integration Director", createdMovie.getDirector());
        assertEquals(2024, createdMovie.getReleaseYear());
        assertEquals("Test Genre", createdMovie.getGenre());

        mockMvc.perform(get("/api/movies/{id}", createdMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdMovie.getId()))
                .andExpect(jsonPath("$.title").value("New Integration Movie"))
                .andExpect(jsonPath("$.director").value("New Integration Director"))
                .andExpect(jsonPath("$.releaseYear").value(2024))
                .andExpect(jsonPath("$.genre").value("Test Genre"));
    }

    @Test
    void testGetAllMoviesWithPagination() throws Exception {
        for (int i = 1; i <= 15; i++) {
            Movie movie = new Movie();
            movie.setTitle("Movie " + i);
            movie.setDirector("Director " + i);
            movie.setReleaseYear(2000 + i);
            movie.setGenre("Genre " + i);
            movie.setDeleted(false);
            movieRepository.save(movie);
        }

        mockMvc.perform(get("/api/movies")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(16))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10));

        mockMvc.perform(get("/api/movies")
                .param("page", "1")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(6));
    }

    @Test
    void testAddAndRetrieveRating() throws Exception {
        AddRatingRequest ratingRequest = new AddRatingRequest();
        ratingRequest.setMovieId(testMovie.getId());
        ratingRequest.setUserId(testUser.getId());
        ratingRequest.setStars(5);
        ratingRequest.setComment("Excellent integration test!");

        String ratingJson = objectMapper.writeValueAsString(ratingRequest);

        MvcResult addResult = mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ratingJson))
                .andExpect(status().isCreated())
                .andReturn();

        RatingResponse createdRating = objectMapper.readValue(
                addResult.getResponse().getContentAsString(),
                RatingResponse.class
        );

        assertNotNull(createdRating);
        assertEquals(testMovie.getId(), createdRating.getMovieId());
        assertEquals(testMovie.getTitle(), createdRating.getMovieTitle());
        assertEquals(testUser.getId(), createdRating.getUserId());
        assertEquals(testUser.getUsername(), createdRating.getUserName());
        assertEquals(5, createdRating.getStars());
        assertEquals("Excellent integration test!", createdRating.getComment());

        mockMvc.perform(get("/api/ratings/movie/{movieId}", testMovie.getId())
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].stars").value(5))
                .andExpect(jsonPath("$.content[0].comment").value("Excellent integration test!"));

        mockMvc.perform(get("/api/movies/{id}/average", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("5.0"));
    }

    @Test
    void testAddMultipleRatingsAndCalculateAverage() throws Exception {
        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail("user2@test.com");
        user2.setPassword("password");
        user2.setEnabled(true);
        user2.setDeleted(false);
        user2 = userRepository.save(user2);

        User user3 = new User();
        user3.setUsername("user3");
        user3.setEmail("user3@test.com");
        user3.setPassword("password");
        user3.setEnabled(true);
        user3.setDeleted(false);
        user3 = userRepository.save(user3);

        addRating(testUser.getId(), 5);
        addRating(user2.getId(), 3);
        addRating(user3.getId(), 4);

        mockMvc.perform(get("/api/movies/{id}/average", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("4.0"));

        mockMvc.perform(get("/api/movies/{id}", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(4.0))
                .andExpect(jsonPath("$.totalRatings").value(3));
    }

    @Test
    void testMovieNotFoundError() throws Exception {
        mockMvc.perform(get("/api/movies/999999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Movie with id 999999 not found"));
    }

    @Test
    void testInvalidRatingError() throws Exception {
        String invalidRatingJson = """
            {
                "movieId": %d,
                "userId": %d,
                "stars": 6,
                "comment": "Test"
            }
            """.formatted(testMovie.getId(), testUser.getId());

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRatingJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.stars").value("Stars must be at most 5"));
    }

    @Test
    void testDeleteMovie() throws Exception {
        mockMvc.perform(delete("/api/movies/{id}", testMovie.getId()))
                .andExpect(status().isNoContent());

        Movie deletedMovie = movieRepository.findById(testMovie.getId()).orElseThrow();
        assertTrue(deletedMovie.getDeleted());
        assertNotNull(deletedMovie.getDeletedAt());

        mockMvc.perform(get("/api/movies/{id}", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateMovie() throws Exception {
        String updateJson = """
            {
                "title": "Updated Movie Title",
                "director": "Updated Director",
                "releaseYear": 2025,
                "genre": "Updated Genre"
            }
            """;

        mockMvc.perform(put("/api/movies/{id}", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Movie Title"))
                .andExpect(jsonPath("$.director").value("Updated Director"))
                .andExpect(jsonPath("$.releaseYear").value(2025))
                .andExpect(jsonPath("$.genre").value("Updated Genre"));

        Movie updatedMovie = movieRepository.findById(testMovie.getId()).orElseThrow();
        assertEquals("Updated Movie Title", updatedMovie.getTitle());
        assertEquals("Updated Director", updatedMovie.getDirector());
        assertEquals(2025, updatedMovie.getReleaseYear());
        assertEquals("Updated Genre", updatedMovie.getGenre());
    }

    @Test
    void testSearchMovies() throws Exception {
        Movie movie1 = createMovie("Star Wars", "George Lucas", 1977, "Sci-Fi");
        Movie movie2 = createMovie("Star Trek", "J.J. Abrams", 2009, "Sci-Fi");
        Movie movie3 = createMovie("The Godfather", "Francis Ford Coppola", 1972, "Drama");

        mockMvc.perform(get("/api/movies/search")
                .param("query", "Star")
                .param("limit", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Star Wars"))
                .andExpect(jsonPath("$[1].title").value("Star Trek"));

        mockMvc.perform(get("/api/movies/search")
                .param("query", "Godfather")
                .param("limit", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("The Godfather"));
    }

    @Test
    void testGetMoviesByGenre() throws Exception {
        createMovie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        createMovie("The Matrix", "The Wachowskis", 1999, "Sci-Fi");
        createMovie("The Godfather", "Francis Ford Coppola", 1972, "Drama");

        mockMvc.perform(get("/api/movies/genre/Sci-Fi")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].genre").value("Sci-Fi"))
                .andExpect(jsonPath("$[1].genre").value("Sci-Fi"));
    }

    @Test
    void testRatingStatistics() throws Exception {
        addRating(testUser.getId(), 5);
        addRating(testUser.getId(), 4);
        addRating(testUser.getId(), 4);
        addRating(testUser.getId(), 3);
        addRating(testUser.getId(), 1);

        mockMvc.perform(get("/api/movies/{id}/average", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("3.4"));
    }

    @Test
    void testDuplicateRatingError() throws Exception {
        addRating(testUser.getId(), 5);

        AddRatingRequest duplicateRequest = new AddRatingRequest();
        duplicateRequest.setMovieId(testMovie.getId());
        duplicateRequest.setUserId(testUser.getId());
        duplicateRequest.setStars(4);
        duplicateRequest.setComment("Duplicate");

        String duplicateJson = objectMapper.writeValueAsString(duplicateRequest);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(duplicateJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("User has already rated this movie"));
    }

    private void addRating(Long userId, Integer stars) throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(testMovie.getId());
        request.setUserId(userId);
        request.setStars(stars);
        request.setComment("Test rating: " + stars + " stars");

        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());
    }

    private Movie createMovie(String title, String director, Integer year, String genre) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setDirector(director);
        movie.setReleaseYear(year);
        movie.setGenre(genre);
        movie.setDeleted(false);
        return movieRepository.save(movie);
    }
}