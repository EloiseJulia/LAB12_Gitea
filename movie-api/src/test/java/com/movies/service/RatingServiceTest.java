package com.movies.service;

import com.movies.exception.MovieNotFoundException;
import com.movies.exception.RatingNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RatingServiceTest {

    @Test
    void ratingNotFound() {
        RatingRepository r = Mockito.mock(RatingRepository.class);
        MovieRepository m = Mockito.mock(MovieRepository.class);
        Mockito.when(r.findById(1L)).thenReturn(Optional.empty());
        RatingService service = new RatingService(r, m);
        assertThrows(RatingNotFoundException.class,
                () -> service.getRatingById(1L));
    }
}