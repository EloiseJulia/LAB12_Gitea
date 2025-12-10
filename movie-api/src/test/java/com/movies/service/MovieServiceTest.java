package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService Unit Tests")
public class MovieServiceTest {

    @InjectMocks
    private MovieService movieService;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    private Movie mockMovie1;
    private Rating mockRating1;
    private Rating mockRating2;

    @BeforeEach
    void setUp() {
        mockMovie1 = new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama");
        mockMovie1.setId(1L);

        mockRating1 = new Rating();
        mockRating1.setId(10L);
        mockRating1.setMovie(mockMovie1);
        mockRating1.setStars(5);

        mockRating2 = new Rating();
        mockRating2.setId(11L);
        mockRating2.setMovie(mockMovie1);
        mockRating2.setStars(4);
    }

    @Test
    @DisplayName("GIVEN existing movies WHEN getAllMovies THEN return list of MovieResponse with average ratings")
    void getAllMovies_ShouldReturnListOfMoviesWithRatings() {
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("Pulp Fiction");
        List<Movie> allMovies = Arrays.asList(mockMovie1, movie2);

        when(movieRepository.findAll()).thenReturn(allMovies);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(mockRating1, mockRating2));
        when(ratingRepository.findByMovieId(2L)).thenReturn(Collections.emptyList());

        List<MovieResponse> result = movieService.getAllMovies();

        assertNotNull(result);
        assertEquals(2, result.size());

        MovieResponse response1 = result.get(0);
        assertEquals("The Shawshank Redemption", response1.getTitle());
        assertEquals(2, response1.getTotalRatings());
        assertEquals(4.5, response1.getAverageRating());

        MovieResponse response2 = result.get(1);
        assertEquals("Pulp Fiction", response2.getTitle());
        assertEquals(0, response2.getTotalRatings());
        assertNull(response2.getAverageRating(), "Average rating should be null if no ratings exist");

        verify(movieRepository, times(1)).findAll();
        verify(ratingRepository, times(2)).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("GIVEN valid movie ID WHEN getMovieById THEN return correct MovieResponse")
    void getMovieById_ShouldReturnMovieResponse_WhenIdExists() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(mockMovie1));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(mockRating1, mockRating2));

        MovieResponse result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("The Shawshank Redemption", result.getTitle());
        assertEquals(4.5, result.getAverageRating());
    }

    @Test
    @DisplayName("GIVEN non-existent movie ID WHEN getMovieById THEN throw MovieNotFoundException")
    void getMovieById_ShouldThrowException_WhenIdDoesNotExist() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        }, "Should throw MovieNotFoundException for non-existent ID");

        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("GIVEN movie with ratings WHEN getAverageRating THEN return calculated average")
    void getAverageRating_ShouldReturnCorrectAverage_WhenRatingsExist() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(mockRating1, mockRating2));

        Double average = movieService.getAverageRating(1L);

        assertNotNull(average);
        assertEquals(4.5, average, 0.001);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("GIVEN movie with no ratings WHEN getAverageRating THEN return null")
    void getAverageRating_ShouldReturnNull_WhenNoRatingsExist() {
        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(2L)).thenReturn(Collections.emptyList());

        Double average = movieService.getAverageRating(2L);

        assertNull(average, "Average rating should be null for a movie with no ratings");
        verify(ratingRepository, times(1)).findByMovieId(2L);
    }

    @Test
    @DisplayName("GIVEN non-existent movie ID WHEN getAverageRating THEN throw MovieNotFoundException")
    void getAverageRating_ShouldThrowException_WhenMovieDoesNotExist() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getAverageRating(99L);
        }, "Should throw MovieNotFoundException when movie does not exist");

        verify(movieRepository, times(1)).existsById(99L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }
}