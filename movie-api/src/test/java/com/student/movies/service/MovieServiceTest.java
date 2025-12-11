package com.student.movies.service;

import com.student.movies.model.Movie;
import com.student.movies.repository.MovieRepository;
import com.student.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovieServiceTest {

    @Test
    void getMovieById_whenNotFound_throw() {
        MovieRepository movieRepo = mock(MovieRepository.class);
        RatingRepository ratingRepo = mock(RatingRepository.class);
        when(movieRepo.findById(1L)).thenReturn(Optional.empty());

        MovieService svc = new MovieService(movieRepo, ratingRepo);
        assertThrows(RuntimeException.class, () -> svc.getMovieById(1L));
    }

    @Test
    void getAverageRating_noRatings_returnsNull() {
        MovieRepository movieRepo = mock(MovieRepository.class);
        RatingRepository ratingRepo = mock(RatingRepository.class);
        Movie m = new Movie("T", "D", 2000, "G");
        m.setId(1L);
        when(movieRepo.existsById(1L)).thenReturn(true);
        when(movieRepo.findById(1L)).thenReturn(Optional.of(m));
        when(ratingRepo.findByMovieId(1L)).thenReturn(List.of());

        MovieService svc = new MovieService(movieRepo, ratingRepo);
        assertNull(svc.getAverageRating(1L));
    }

    @Test
    void getAllMovies_returnsList() {
        MovieRepository movieRepo = mock(MovieRepository.class);
        RatingRepository ratingRepo = mock(RatingRepository.class);
        Movie m = new Movie("T", "D", 2000, "G");
        m.setId(1L);
        when(movieRepo.findAll()).thenReturn(List.of(m));
        when(ratingRepo.findByMovieId(1L)).thenReturn(List.of());

        MovieService svc = new MovieService(movieRepo, ratingRepo);
        var list = svc.getAllMovies();
        assertEquals(1, list.size());
        assertEquals("T", list.get(0).getTitle());
    }
}
