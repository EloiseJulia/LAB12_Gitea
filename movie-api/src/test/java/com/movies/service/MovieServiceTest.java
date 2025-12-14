package com.movies.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie inception;
    private Rating ratingFive;
    private Rating ratingThree;

    @BeforeEach
    void setUp() {
        inception = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        ReflectionTestUtils.setField(inception, "id", 1L);

        ratingFive = new Rating();
        ReflectionTestUtils.setField(ratingFive, "id", 10L);
        ratingFive.setStars(5);

        ratingThree = new Rating();
        ReflectionTestUtils.setField(ratingThree, "id", 11L);
        ratingThree.setStars(3);
    }

    @Test
    void getAllMoviesReturnsResponsesWithAverage() {
        Movie godfather = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama");
        ReflectionTestUtils.setField(godfather, "id", 2L);

        when(movieRepository.findAll()).thenReturn(List.of(inception, godfather));
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(ratingFive, ratingThree));
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of());

        List<MovieResponse> responses = movieService.getAllMovies();

        assertEquals(2, responses.size());
        MovieResponse first = responses.stream()
                .filter(r -> r.getId().equals(1L))
                .findFirst()
                .orElseThrow();
        assertEquals(4.0, first.getAverageRating());
        assertEquals(2, first.getTotalRatings());
        MovieResponse second = responses.stream()
                .filter(r -> r.getId().equals(2L))
                .findFirst()
                .orElseThrow();
        assertNull(second.getAverageRating());
        assertEquals(0, second.getTotalRatings());
    }

    @Test
    void getMovieByIdThrowsWhenNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }

    @Test
    void getAverageRatingReturnsNullWhenNoRatings() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(inception));
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        Double average = movieService.getAverageRating(1L);
        assertNull(average);
    }
}
