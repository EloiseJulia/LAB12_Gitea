package com.example.Movie.service;

import com.example.Movie.dto.MovieResponse;
import com.example.Movie.exception.MovieNotFoundException;
import com.example.Movie.model.Movie;
import com.example.Movie.model.Rating;
import com.example.Movie.model.User;
import com.example.Movie.repository.MovieRepository;
import com.example.Movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@ActiveProfiles("test")
@Import(com.example.Movie.config.TestNoSecurityConfig.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private Rating testRating1;
    private Rating testRating2;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setEnabled(true);

        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setDirector("Christopher Nolan");
        testMovie.setReleaseYear(2010);
        testMovie.setGenre("Sci-Fi");
        testMovie.setCreatedAt(LocalDateTime.now().minusDays(1));
        testMovie.setUpdatedAt(LocalDateTime.now());
        testMovie.setDeleted(false);

        testRating1 = new Rating();
        testRating1.setId(1L);
        testRating1.setMovie(testMovie);
        testRating1.setUser(testUser);
        testRating1.setStars(5);
        testRating1.setComment("Amazing movie!");
        testRating1.setCreatedAt(LocalDateTime.now().minusHours(2));
        testRating1.setDeleted(false);

        testRating2 = new Rating();
        testRating2.setId(2L);
        testRating2.setMovie(testMovie);
        testRating2.setUser(testUser);
        testRating2.setStars(3);
        testRating2.setComment("Good but confusing");
        testRating2.setCreatedAt(LocalDateTime.now().minusHours(1));
        testRating2.setDeleted(false);

        testMovie.setRatings(Arrays.asList(testRating1, testRating2));
    }

    @Test
    void testGetMovieById_Success() {
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testMovie));
        MovieResponse response = movieService.getMovieById(1L);
        assertEquals("Inception", response.getTitle());
        assertEquals(4.0, response.getAverageRating(), 0.01);
    }

    @Test
    void testCalculateAverageRating_WithDeletedRatings() {
        Rating deletedRating = new Rating();
        deletedRating.setStars(1);
        deletedRating.setDeleted(true);
        testMovie.setRatings(Arrays.asList(testRating1, deletedRating));

        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testMovie));
        MovieResponse response = movieService.getMovieById(1L);
        assertEquals(5.0, response.getAverageRating(), 0.01);
        assertEquals(1, response.getTotalRatings());
    }

    @Test
    void testGetAverageRating_Success() {
        when(movieRepository.existsByIdAndDeletedFalse(1L)).thenReturn(true);
        when(ratingRepository.calculateAverageRating(1L)).thenReturn(4.5);

        Double averageRating = movieService.getAverageRating(1L);

        assertNotNull(averageRating);
        assertEquals(4.5, averageRating, 0.01);
        verify(movieRepository, times(1)).existsByIdAndDeletedFalse(1L);
        verify(ratingRepository, times(1)).calculateAverageRating(1L);
    }

    @Test
    void testGetAverageRating_MovieNotFound() {
        when(movieRepository.existsByIdAndDeletedFalse(1L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> movieService.getAverageRating(1L));
        verify(movieRepository, times(1)).existsByIdAndDeletedFalse(1L);
        verify(ratingRepository, never()).calculateAverageRating(any());
    }

    @Test
    void testGetAverageRating_NoRatings() {
        when(movieRepository.existsByIdAndDeletedFalse(1L)).thenReturn(true);
        when(ratingRepository.calculateAverageRating(1L)).thenReturn(null);

        Double averageRating = movieService.getAverageRating(1L);

        assertNotNull(averageRating);
        assertEquals(0.0, averageRating, 0.01);
        verify(movieRepository, times(1)).existsByIdAndDeletedFalse(1L);
        verify(ratingRepository, times(1)).calculateAverageRating(1L);
    }

    @Test
    void testGetAllMovies_Success() {
        Pageable pageable = Pageable.ofSize(10);
        Page<Movie> moviePage = new PageImpl<>(Collections.singletonList(testMovie), pageable, 1);
        when(movieRepository.findByDeletedFalse(pageable)).thenReturn(moviePage);

        Page<MovieResponse> responsePage = movieService.getAllMovies(pageable);

        assertNotNull(responsePage);
        assertEquals(1, responsePage.getTotalElements());
        MovieResponse response = responsePage.getContent().get(0);
        assertEquals(1L, response.getId());
        assertEquals("Inception", response.getTitle());
        assertEquals(4.0, response.getAverageRating(), 0.01);
        assertEquals(2, response.getTotalRatings());
        verify(movieRepository, times(1)).findByDeletedFalse(pageable);
    }

    @Test
    void testSearchMovies_Success() {
        String query = "inception";
        int limit = 5;
        when(movieRepository.findByTitleContainingIgnoreCase(query))
                .thenReturn(Arrays.asList(testMovie));

        List<MovieResponse> results = movieService.searchMovies(query, limit);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase(query);
    }

    @Test
    void testGetMoviesByGenre_Success() {
        String genre = "Sci-Fi";
        when(movieRepository.findByGenre(genre))
                .thenReturn(Arrays.asList(testMovie));

        List<MovieResponse> results = movieService.getMoviesByGenre(genre);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Sci-Fi", results.get(0).getGenre());
        verify(movieRepository, times(1)).findByGenre(genre);
    }

    @Test
    void testCreateMovie_Success() {
        Movie newMovie = new Movie();
        newMovie.setTitle("New Movie");
        newMovie.setDirector("New Director");
        newMovie.setReleaseYear(2023);
        newMovie.setGenre("Action");
        
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);

        MovieResponse response = movieService.createMovie(newMovie);

        assertNotNull(response);
        assertEquals("New Movie", response.getTitle());
        assertEquals("New Director", response.getDirector());
        assertEquals(2023, response.getReleaseYear());
        assertEquals("Action", response.getGenre());
        verify(movieRepository, times(1)).save(newMovie);
    }

    @Test
    void testUpdateMovie_Success() {
        Long movieId = 1L;
        Movie updatedDetails = new Movie();
        updatedDetails.setTitle("Updated Title");
        updatedDetails.setDirector("Updated Director");
        updatedDetails.setReleaseYear(2024);
        updatedDetails.setGenre("Drama");

        when(movieRepository.findByIdAndDeletedFalse(movieId)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MovieResponse response = movieService.updateMovie(movieId, updatedDetails);

        assertNotNull(response);
        assertEquals("Updated Title", response.getTitle());
        assertEquals("Updated Director", response.getDirector());
        assertEquals(2024, response.getReleaseYear());
        assertEquals("Drama", response.getGenre());
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(movieId);
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    void testDeleteMovie_Success() {
        Long movieId = 1L;
        when(movieRepository.findByIdAndDeletedFalse(movieId)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        movieService.deleteMovie(movieId);

        assertTrue(testMovie.getDeleted());
        assertNotNull(testMovie.getDeletedAt());
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(movieId);
        verify(movieRepository, times(1)).save(testMovie);
    }

    @Test
    void testDeleteMovie_NotFound() {
        Long movieId = 1L;
        when(movieRepository.findByIdAndDeletedFalse(movieId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(movieId));
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(movieId);
        verify(movieRepository, never()).save(any(Movie.class));
    }

    @Test
    void testCountMovies_Success() {
        when(movieRepository.count()).thenReturn(10L);

        Long count = movieService.countMovies();

        assertEquals(10L, count);
        verify(movieRepository, times(1)).count();
    }

    @Test
    void testConvertToResponse_WithNoRatings() {
        Movie movieWithoutRatings = new Movie();
        movieWithoutRatings.setId(2L);
        movieWithoutRatings.setTitle("No Ratings Movie");
        movieWithoutRatings.setDirector("Director");
        movieWithoutRatings.setReleaseYear(2023);
        movieWithoutRatings.setGenre("Comedy");
        movieWithoutRatings.setRatings(Collections.emptyList());

        when(movieRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(movieWithoutRatings));

        MovieResponse response = movieService.getMovieById(2L);

        assertNotNull(response);
        assertEquals(0.0, response.getAverageRating(), 0.01);
        assertEquals(0, response.getTotalRatings());
        assertEquals(0, response.getRecentRatings());
    }

    @Test
    void testCalculateAverageRating_EmptyList() {
        testMovie.setRatings(Collections.emptyList());

        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testMovie));
        MovieResponse response = movieService.getMovieById(1L);

        assertEquals(0.0, response.getAverageRating(), 0.01);
        assertEquals(0, response.getTotalRatings());
    }
}