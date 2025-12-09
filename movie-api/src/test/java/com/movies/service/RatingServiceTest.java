package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void addRating_ValidScore_ShouldSaveRating() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setStars(5);
        request.setComment("Great movie!");
        request.setUserName("User1");

        Rating rating = new Rating(5, "Great movie!", "User1");
        rating.setId(1L);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        RatingResponse savedRating = ratingService.addRating(request);

        assertNotNull(savedRating);
        assertEquals(5, savedRating.getStars());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void addRating_MovieNotFound_ShouldThrowException() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setStars(5);

        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
    }
}
