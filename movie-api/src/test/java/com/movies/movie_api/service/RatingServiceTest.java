package com.movies.movie_api.service;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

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
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void testAddRating_Success() {
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(5);
        request.setUserName("TestUser");
        request.setComment("Great movie!");

        Movie movie = new Movie();
        movie.setId(movieId);

        Rating savedRating = new Rating();
        savedRating.setStars(5);
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        RatingResponse result = ratingService.addRating(request); 

        assertNotNull(result);
        assertEquals(5, result.getStars()); 
        
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void testAddRating_InvalidScore() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setStars(-1);
        request.setUserName("TestUser");

        assertThrows(RuntimeException.class, () -> {
             ratingService.addRating(request);
        });
    }

    @Test
    void testAddRating_MovieNotFound() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setStars(5);
        request.setUserName("TestUser");

        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            ratingService.addRating(request);
        });
    }
}