package com.movies.service;

import com.movies.exception.ResourceNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieService movieService;

    @InjectMocks
    private RatingService ratingService;

    private Movie movie;
    private Rating rating1;
    private Rating rating2;

    @BeforeEach
    void setUp() {
        movie = Movie.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        rating1 = Rating.builder()
                .id(1L)
                .score(9)
                .comment("Mind-blowing!")
                .createdAt(LocalDateTime.now())
                .movie(movie)
                .build();

        rating2 = Rating.builder()
                .id(2L)
                .score(8)
                .comment("Great visuals")
                .createdAt(LocalDateTime.now())
                .movie(movie)
                .build();
    }

    @Test
    void getRatingsByMovieId_ShouldReturnAllRatingsForMovie() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1, rating2);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertEquals(2, result.size());
        assertEquals(9, result.get(0).getScore());
        assertEquals("Mind-blowing!", result.get(0).getComment());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void addRatingToMovie_WithValidMovieId_ShouldSaveAndReturnRating() {
        // Arrange
        Rating newRating = Rating.builder()
                .score(10)
                .comment("Masterpiece!")
                .build();

        Rating savedRating = Rating.builder()
                .id(3L)
                .score(10)
                .comment("Masterpiece!")
                .movie(movie)
                .build();

        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        Rating result = ratingService.addRatingToMovie(1L, newRating);

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals(10, result.getScore());
        assertEquals("Masterpiece!", result.getComment());
        assertEquals(movie, result.getMovie());
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).save(newRating);
    }

    @Test
    void getRatingById_WithValidId_ShouldReturnRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));

        // Act
        Rating result = ratingService.getRatingById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(9, result.getScore());
        assertEquals("Mind-blowing!", result.getComment());
        verify(ratingRepository, times(1)).findById(1L);
    }

    @Test
    void getRatingById_WithInvalidId_ShouldThrowResourceNotFoundException() {
        // Arrange
        when(ratingRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> ratingService.getRatingById(99L)
        );
        assertEquals("Rating not found with id: 99", exception.getMessage());
        verify(ratingRepository, times(1)).findById(99L);
    }

    @Test
    void updateRating_WithValidId_ShouldUpdateAndReturnRating() {
        // Arrange
        Rating updatedDetails = Rating.builder()
                .score(10)
                .comment("Updated comment")
                .build();

        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating1);

        // Act
        Rating result = ratingService.updateRating(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.getScore());
        assertEquals("Updated comment", result.getComment());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(rating1);
    }

    @Test
    void deleteRating_WithValidId_ShouldDeleteRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        doNothing().when(ratingRepository).delete(rating1);

        // Act
        ratingService.deleteRating(1L);

        // Assert
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).delete(rating1);
    }

    @Test
    void addRatingToMovie_WithInvalidMovieId_ShouldThrowException() {
        // Arrange
        Rating newRating = Rating.builder()
                .score(10)
                .comment("Masterpiece!")
                .build();

        when(movieService.getMovieById(99L))
                .thenThrow(new ResourceNotFoundException("Movie not found with id: 99"));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> ratingService.addRatingToMovie(99L, newRating)
        );
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieService, times(1)).getMovieById(99L);
        verify(ratingRepository, never()).save(any());
    }
}
