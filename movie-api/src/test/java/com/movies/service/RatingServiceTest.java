package com.movies.service;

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
        RatingRepository ratingRepo = Mockito.mock(RatingRepository.class);
        MovieRepository movieRepo = Mockito.mock(MovieRepository.class);

        Mockito.when(ratingRepo.findById(1L)).thenReturn(Optional.empty());

        RatingService service = new RatingService(ratingRepo, movieRepo);

        assertThrows(RatingNotFoundException.class,
                () -> service.getRatingDTOById(1L));
    }
}