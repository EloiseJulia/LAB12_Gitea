package com.example.Movie;

import com.example.Movie.dto.AddRatingRequest;
import com.example.Movie.dto.MovieResponse;
import com.example.Movie.dto.RatingResponse;
import com.example.Movie.model.Movie;
import com.example.Movie.model.User;
import com.example.Movie.repository.MovieRepository;
import com.example.Movie.repository.RatingRepository;
import com.example.Movie.repository.UserRepository;
import com.example.Movie.service.MovieService;
import com.example.Movie.service.RatingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MovieRatingApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieService movieService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long testMovieId;
    private Long testUserId;

    @BeforeEach
    void setUpTestData() {
        // 1. 确保有一条电影
        if (movieRepository.count() == 0) {
            Movie m = new Movie();
            m.setTitle("Inception");
            m.setDirector("Christopher Nolan");
            m.setReleaseYear(2010);
            m.setGenre("Sci-Fi");
            testMovieId = movieRepository.save(m).getId();
        } else {
            testMovieId = movieRepository.findAll(Pageable.ofSize(1)).getContent().get(0).getId();
        }

        // 2. 确保有一个普通用户
        if (userRepository.count() == 0) {
            User u = new User();
            u.setUsername("user1");
            u.setEmail("user1@example.com");
            u.setPassword(passwordEncoder.encode("123456"));
            u.setEnabled(true);
            testUserId = userRepository.save(u).getId();
        } else {
            testUserId = userRepository.findAll(Pageable.ofSize(1)).getContent().get(0).getId();
        }
    }

    /* ---------- MovieService Tests (3) ---------- */

    @Test
    @DisplayName("MovieService: getAllMovies returns paginated list with average rating")
    void movieService_getAllMovies_returnsPageWithAverage() {
        var page = movieService.getAllMovies(Pageable.ofSize(10));
        assertThat(page).isNotNull();
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("MovieService: getMovieById throws MovieNotFoundException for invalid id")
    void movieService_getMovieById_throwsWhenNotFound() {
        assertThatThrownBy(() -> movieService.getMovieById(9999L))
                .isInstanceOf(com.example.Movie.exception.MovieNotFoundException.class)
                .hasMessageContaining("9999");
    }

    @Test
    @DisplayName("MovieService: getAverageRating returns zero when no ratings")
    void movieService_getAverageRating_zeroWhenNoRatings() {
        Double avg = movieService.getAverageRating(testMovieId);
        assertThat(avg).isEqualTo(0.0);
    }

    /* ---------- RatingService Tests (2) ---------- */

    @Test
    @DisplayName("RatingService: addRating rejects duplicate rating from same user")
    @WithMockUser(username = "user1")
    void ratingService_addRating_rejectsDuplicate() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(testMovieId);
        req.setUserId(testUserId);
        req.setStars(5);
        req.setComment("Great!");

        RatingResponse first = ratingService.addRating(req);
        assertThat(first).isNotNull();

        assertThatThrownBy(() -> ratingService.addRating(req))
                .isInstanceOf(com.example.Movie.exception.InvalidRatingException.class)
                .hasMessageContaining("already rated");
    }

    @Test
    @DisplayName("RatingService: getRatingsByMovieId returns empty page when movie has no ratings")
    void ratingService_getRatingsByMovieId_emptyWhenNoRatings() {
        var page = ratingService.getRatingsByMovieId(testMovieId, Pageable.ofSize(5));
        assertThat(page.getTotalElements()).isZero();
    }

    /* ---------- MovieController Integration Tests (2) ---------- */

    @Test
    @DisplayName("MovieController: GET /api/movies returns 200 and JSON page")
    void movieController_getAllMovies_ok() throws Exception {
        mockMvc.perform(get("/api/movies")
                       .accept(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("MovieController: GET /api/movies/{id} returns 404 for unknown id")
    void movieController_getMovieById_notFound() throws Exception {
        mockMvc.perform(get("/api/movies/9999"))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.message").value("Movie with id 9999 not found"));
    }

    /* ---------- Exception Tests (2) ---------- */

    @Test
    @DisplayName("Exception: POST /api/ratings returns 400 when stars > 5")
    @WithMockUser
    void exception_starsGreaterThanFive_returns400() throws Exception {
        String payload = """
                {
                  "movieId": %d,
                  "userId": %d,
                  "stars": 6,
                  "comment": "invalid"
                }
                """.formatted(testMovieId, testUserId);

        mockMvc.perform(post("/api/ratings")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(payload))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.stars").value("Stars must be at most 5"));
    }

    @Test
    @DisplayName("Exception: GET /api/movies/abc returns 400 for invalid id type")
    void exception_invalidIdType_returns400() throws Exception {
        mockMvc.perform(get("/api/movies/abc"))
               .andExpect(status().isBadRequest());
    }
}