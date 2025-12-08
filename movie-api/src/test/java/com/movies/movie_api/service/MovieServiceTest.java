package com.movies.movie_api.service;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService Unit Tests")
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private Rating testRating1;
    private Rating testRating2;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama");
        testMovie.setId(1L);

        testRating1 = new Rating(testMovie, "Alice", 5, "Excellent movie!");
        testRating1.setId(1L);
        testRating1.setCreatedAt(LocalDateTime.now());

        testRating2 = new Rating(testMovie, "Bob", 4, "Great film");
        testRating2.setId(2L);
        testRating2.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should return all movies with their average ratings")
    void getAllMovies_ShouldReturnAllMoviesWithAverageRatings() {
        // Arrange
        Movie movie2 = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Crime");
        movie2.setId(2L);

        List<Movie> movies = Arrays.asList(testMovie, movie2);
        when(movieRepository.findAll()).thenReturn(movies);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating1, testRating2));
        when(ratingRepository.findByMovieId(2L)).thenReturn(Collections.emptyList());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("The Shawshank Redemption");
        assertThat(result.get(0).getAverageRating()).isEqualTo(4.5); // (5 + 4) / 2
        assertThat(result.get(0).getTotalRatings()).isEqualTo(2);
        assertThat(result.get(1).getTitle()).isEqualTo("The Godfather");
        assertThat(result.get(1).getAverageRating()).isNull();
        assertThat(result.get(1).getTotalRatings()).isEqualTo(0);

        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return movie by ID when movie exists")
    void getMovieById_WhenMovieExists_ShouldReturnMovieWithRatings() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating1, testRating2));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("The Shawshank Redemption");
        assertThat(result.getDirector()).isEqualTo("Frank Darabont");
        assertThat(result.getReleaseYear()).isEqualTo(1994);
        assertThat(result.getGenre()).isEqualTo("Drama");
        assertThat(result.getAverageRating()).isEqualTo(4.5);
        assertThat(result.getTotalRatings()).isEqualTo(2);

        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when movie does not exist")
    void getMovieById_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> movieService.getMovieById(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");

        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should calculate average rating correctly")
    void getAverageRating_WithMultipleRatings_ShouldCalculateCorrectAverage() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating1, testRating2));

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertThat(result).isEqualTo(4.5);
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should return null when movie has no ratings")
    void getAverageRating_WithNoRatings_ShouldReturnNull() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertThat(result).isNull();
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when calculating average for non-existent movie")
    void getAverageRating_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> movieService.getAverageRating(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");

        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }
}
