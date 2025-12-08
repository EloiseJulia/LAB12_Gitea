package com.movies.service;

import com.movies.dto.MovieDTO;
import com.movies.exception.DuplicateResourceException;
import com.movies.exception.ResourceNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
    private MovieDTO testMovieDTO;

    @BeforeEach
    void setUp() {
        testMovie = Movie.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("A mind-bending thriller")
                .build();

        testMovieDTO = MovieDTO.builder()
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("A mind-bending thriller")
                .build();
    }

    @Test
    @DisplayName("Should return all movies")
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        Movie movie2 = Movie.builder()
                .id(2L)
                .title("The Dark Knight")
                .director("Christopher Nolan")
                .genre("Action")
                .releaseDate(LocalDate.of(2008, 7, 18))
                .build();
        
        when(movieRepository.findAll()).thenReturn(Arrays.asList(testMovie, movie2));
        when(ratingRepository.getAverageRatingByMovieId(anyLong())).thenReturn(8.5);
        when(ratingRepository.countByMovieId(anyLong())).thenReturn(10L);

        // Act
        List<MovieDTO> result = movieService.getAllMovies();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Inception");
        assertThat(result.get(1).getTitle()).isEqualTo("The Dark Knight");
        verify(movieRepository).findAll();
    }

    @Test
    @DisplayName("Should return movie when found by ID")
    void getMovieById_WhenMovieExists_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.getAverageRatingByMovieId(1L)).thenReturn(9.0);
        when(ratingRepository.countByMovieId(1L)).thenReturn(100L);

        // Act
        MovieDTO result = movieService.getMovieById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Inception");
        assertThat(result.getDirector()).isEqualTo("Christopher Nolan");
        assertThat(result.getAverageRating()).isEqualTo(9.0);
        verify(movieRepository).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when movie not found by ID")
    void getMovieById_WhenMovieNotFound_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> movieService.getMovieById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Movie not found");
    }

    @Test
    @DisplayName("Should create movie successfully")
    void createMovie_WithValidData_ShouldCreateMovie() {
        // Arrange
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(false);
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);
        when(ratingRepository.getAverageRatingByMovieId(anyLong())).thenReturn(null);
        when(ratingRepository.countByMovieId(anyLong())).thenReturn(0L);

        // Act
        MovieDTO result = movieService.createMovie(testMovieDTO);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Inception");
        verify(movieRepository).save(any(Movie.class));
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate movie")
    void createMovie_WithDuplicateTitle_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> movieService.createMovie(testMovieDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    @DisplayName("Should update movie successfully")
    void updateMovie_WithValidData_ShouldUpdateMovie() {
        // Arrange
        MovieDTO updateDTO = MovieDTO.builder()
                .title("Inception Updated")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("Updated description")
                .build();

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.findByTitleIgnoreCase("Inception Updated")).thenReturn(Optional.empty());
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);
        when(ratingRepository.getAverageRatingByMovieId(anyLong())).thenReturn(null);
        when(ratingRepository.countByMovieId(anyLong())).thenReturn(0L);

        // Act
        MovieDTO result = movieService.updateMovie(1L, updateDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(movieRepository).save(any(Movie.class));
    }

    @Test
    @DisplayName("Should delete movie successfully")
    void deleteMovie_WhenMovieExists_ShouldDeleteMovie() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        doNothing().when(movieRepository).deleteById(1L);

        // Act
        movieService.deleteMovie(1L);

        // Assert
        verify(movieRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent movie")
    void deleteMovie_WhenMovieNotFound_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> movieService.deleteMovie(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should search movies by title")
    void searchMoviesByTitle_ShouldReturnMatchingMovies() {
        // Arrange
        when(movieRepository.searchByTitle("Inception")).thenReturn(Arrays.asList(testMovie));
        when(ratingRepository.getAverageRatingByMovieId(anyLong())).thenReturn(8.0);
        when(ratingRepository.countByMovieId(anyLong())).thenReturn(50L);

        // Act
        List<MovieDTO> result = movieService.searchMoviesByTitle("Inception");

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Inception");
    }
}

