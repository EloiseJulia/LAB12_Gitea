package com.movies.movie_api.service;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    @DisplayName("Should add rating successfully when movie exists")
    void shouldAddRatingSuccessfully() {
        Long movieId = 1L;
        

        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Great!");


        Movie movie = new Movie();
        movie.setId(movieId);
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));


        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating savedRating = invocation.getArgument(0);
            savedRating.setId(100L); 
            savedRating.setCreatedAt(LocalDateTime.now());
            return savedRating;
        });


        RatingResponse response = ratingService.addRating(request);


        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("TestUser", response.getUserName());
        assertEquals(5, response.getStars());


        verify(ratingRepository, times(1)).save(any(Rating.class));
    }


    @Test
    @DisplayName("Should throw exception when adding rating to non-existent movie")
    void shouldThrowExceptionWhenAddingRatingToUnknownMovie() {

        Long nonExistentId = 999L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(nonExistentId);
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        }, "Should throw MovieNotFoundException");

        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should return list of ratings for a movie")
    void shouldGetRatingsByMovieId() {

        Long movieId = 1L;

        when(movieRepository.existsById(movieId)).thenReturn(true);


        Movie movie = new Movie();
        movie.setId(movieId);
        Rating r1 = new Rating(movie, "User1", 4, "Good");
        Rating r2 = new Rating(movie, "User2", 2, "Bad");
        
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(r1, r2));


        List<RatingResponse> responses = ratingService.getRatingsByMovieId(movieId);

        assertEquals(2, responses.size());
        assertEquals(4, responses.get(0).getStars());
        assertEquals(2, responses.get(1).getStars());
    }
}