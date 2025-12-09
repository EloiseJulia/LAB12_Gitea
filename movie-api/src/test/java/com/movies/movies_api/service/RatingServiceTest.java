package com.movies.movies_api.service;

import com.movies.movies_api.dto.AddRatingRequest;
import com.movies.movies_api.dto.RatingResponse;
import com.movies.movies_api.exception.InvalidRatingException;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.model.Rating;
import com.movies.movies_api.repository.MovieRepository;
import com.movies.movies_api.repository.RatingRepository;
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
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;
    private AddRatingRequest createRequest(Long movieId, Integer stars) {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(stars);
        request.setUserName("TestUser");
        request.setComment("Great movie!");
        return request;
    }

    @Test
    void testAddRating_Success() {
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        
        AddRatingRequest request = createRequest(movieId, 5);

        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setMovie(movie);
        savedRating.setUserName("TestUser");
        savedRating.setStars(5);
        savedRating.setCreatedAt(LocalDateTime.now());

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        RatingResponse response = ratingService.addRating(request);

        assertNotNull(response);
        assertEquals(5, response.getStars());
        assertEquals("TestUser", response.getUserName());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void testAddRating_MovieNotFound() {
        Long movieId = 999L;
        AddRatingRequest request = createRequest(movieId, 5);
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        });
        
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testAddRating_InvalidStars() {
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        
        AddRatingRequest request = createRequest(movieId, 6);
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(request);
        });
        
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testGetRatingsByMovieId_Success() {
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);

        Rating r1 = new Rating(); r1.setStars(5); r1.setUserName("User1");
        Rating r2 = new Rating(); r2.setStars(4); r2.setUserName("User2");
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(r1, r2));

        List<RatingResponse> responses = ratingService.getRatingsByMovieId(movieId);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("User1", responses.get(0).getUserName());
    }
}
