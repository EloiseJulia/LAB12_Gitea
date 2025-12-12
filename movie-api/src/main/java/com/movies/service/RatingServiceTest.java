package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieService movieService; // Mock dependency

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldAddRating() {
        Long movieId = 1L;
        Rating rating = new Rating(movieId, 5, "Great!");
        
        // Mock movie check
        when(movieService.getMovieById(movieId)).thenReturn(new Movie());
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        Rating saved = ratingService.addRating(movieId, rating);
        assertEquals(5, saved.getStars());
    }

    @Test
    void shouldGetRatingsForMovie() {
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(
            new Rating(1L, 4, "Good")
        ));
        
        List<Rating> ratings = ratingService.getRatingsForMovie(1L);
        assertEquals(1, ratings.size());
    }
    
    @Test
    void shouldSetMovieIdCorrectly() {
        Long movieId = 2L;
        Rating rating = new Rating(null, 5, "Wow");
        
        when(movieService.getMovieById(movieId)).thenReturn(new Movie());
        when(ratingRepository.save(any(Rating.class))).thenAnswer(i -> i.getArguments()[0]);
        
        Rating saved = ratingService.addRating(movieId, rating);
        assertEquals(movieId, saved.getMovieId());
    }
}