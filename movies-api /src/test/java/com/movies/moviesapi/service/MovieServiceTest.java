package com.movies.moviesapi.service;

import com.movies.moviesapi.dto.MovieResponse;
import com.movies.moviesapi.model.Movie;
import com.movies.moviesapi.repository.MovieRepository;
import com.movies.moviesapi.repository.RatingRepository;


import org.junit.jupiter.api.Test; 
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMovies_ShouldReturnMovieList() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        List<MovieResponse> result = movieService.getAllMovies();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
    }
}