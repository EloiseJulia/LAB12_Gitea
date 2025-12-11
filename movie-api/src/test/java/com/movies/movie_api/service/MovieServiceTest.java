// movie-api/src/test/java/com/movies/movie_api/service/MovieServiceTest.java
package com.movies.movie_api.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie;
    private Rating rating1;
    private Rating rating2;

    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);

        rating1 = new Rating();
        rating1.setStars(5);
        rating1.setMovie(movie);

        rating2 = new Rating();
        rating2.setStars(3);
        rating2.setMovie(movie);
    }

    @Test
    void getMovieById_shouldReturnMovieResponse_whenMovieExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        MovieResponse response = movieService.getMovieById(1L);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Inception");
        assertThat(response.getAverageRating()).isEqualTo(4.0);
        assertThat(response.getTotalRatings()).isEqualTo(2);
        verify(movieRepository).findById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void getMovieById_shouldThrowMovieNotFoundException_whenMovieDoesNotExist() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> movieService.getMovieById(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
        verify(movieRepository).findById(999L);
        verifyNoInteractions(ratingRepository);
    }

    @Test
    void getAverageRating_shouldReturnCorrectAverage_whenRatingsExist() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertThat(average).isEqualTo(4.0);
        verify(movieRepository).existsById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void getAverageRating_shouldReturnNull_whenNoRatingsExist() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertThat(average).isNull();
        verify(movieRepository).existsById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void getAverageRating_shouldThrowMovieNotFoundException_whenMovieDoesNotExist() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> movieService.getAverageRating(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
        verify(movieRepository).existsById(999L);
        verifyNoInteractions(ratingRepository);
    }
}