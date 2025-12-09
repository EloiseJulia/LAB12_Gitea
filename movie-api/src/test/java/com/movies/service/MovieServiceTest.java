package com.movies.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService(movieRepository, ratingRepository);
    }

    @Test
    @DisplayName("getAllMovies should map movies with average rating and count")
    void getAllMovies_returnsResponsesWithAverage() {
        Movie movie1 = buildMovie(1L, "Inception");
        Movie movie2 = buildMovie(2L, "Amelie");

        when(movieRepository.findAll()).thenReturn(List.of(movie1, movie2));
        when(ratingRepository.findByMovieId(1L)).thenReturn(
                List.of(new Rating(movie1, "alice", 4, "good", null),
                        new Rating(movie1, "bob", 5, "great", null))
        );
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of(new Rating(movie2, "tom", 3, "ok", null)));

        List<MovieResponse> responses = movieService.getAllMovies();

        assertEquals(2, responses.size());
        MovieResponse first = responses.get(0);
        assertEquals(4.5, first.getAverageRating());
        assertEquals(2, first.getTotalRatings());
    }

    @Test
    @DisplayName("getMovieById throws when movie is missing")
    void getMovieById_missing_throws() {
        when(movieRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(42L));
    }

    @Test
    @DisplayName("getAverageRating returns null when no ratings")
    void getAverageRating_noRatings_returnsNull() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        Double average = movieService.getAverageRating(1L);

        assertNull(average);
    }

    private Movie buildMovie(Long id, String title) {
        Movie movie = new Movie(title, "Someone", 2010, "Drama");
        movie.setId(id);
        return movie;
    }
}
