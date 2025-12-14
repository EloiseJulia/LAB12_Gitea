package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    @DisplayName("Should return all movies with correctly calculated averages")
    void getAllMovies_ShouldReturnMoviesWithAverages() {
        // Arrange
        Movie movie1 = createMovie(1L, "Movie 1");
        movie1.setRatings(Arrays.asList(createRating(5), createRating(4))); // Avg = 4.5

        Movie movie2 = createMovie(2L, "Movie 2");
        movie2.setRatings(Arrays.asList(createRating(3))); // Avg = 3.0

        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));

        // Act
        List<MovieResponse> responses = movieService.getAllMovies();

        // Assert
        assertEquals(2, responses.size());
        assertEquals(4.5, responses.get(0).getAverageRating());
        assertEquals(2, responses.get(0).getTotalRatings());
        assertEquals(3.0, responses.get(1).getAverageRating());
    }

    @Test
    @DisplayName("Should handle movies with no ratings correctly (avoid divide by zero)")
    void getAllMovies_ShouldHandleNoRatings() {
        // Arrange
        Movie movie = createMovie(1L, "No Rating Movie");
        movie.setRatings(new ArrayList<>()); 

        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie));

        // Act
        List<MovieResponse> responses = movieService.getAllMovies();

        // Assert
        assertEquals(1, responses.size());
        assertEquals(0.0, responses.get(0).getAverageRating(), 0.001);
        assertEquals(0, responses.get(0).getTotalRatings());
    }

    @Test
    @DisplayName("Should return movie response when movie exists")
    void getMovieById_ShouldReturnMovie_WhenFound() {
        Long movieId = 1L;
        Movie movie = createMovie(movieId, "Inception");
        movie.setRatings(new ArrayList<>());
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        MovieResponse response = movieService.getMovieById(movieId);

        assertNotNull(response);
        assertEquals(movieId, response.getId());
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when movie does not exist")
    void getMovieById_ShouldThrowException_WhenNotFound() {
        Long movieId = 99L;
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(movieId));
    }

    private Movie createMovie(Long id, String title) {
        Movie m = new Movie();
        m.setId(id);
        m.setTitle(title);
        m.setDirector("Dir");
        m.setGenre("Action");
        m.setReleaseYear(2020);
        return m;
    }

    private Rating createRating(int stars) {
        Rating r = new Rating();
        r.setStars(stars);
        return r;
    }
}