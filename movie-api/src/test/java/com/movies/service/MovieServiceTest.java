package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldReturnMovieResponseWhenExists() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        given(movieRepository.findById(1L)).willReturn(Optional.of(movie));

        MovieResponse response = movieService.getMovieById(1L);

        assertThat(response.getTitle()).isEqualTo("Inception");
        assertThat(response.getDirector()).isEqualTo("Christopher Nolan");
    }

    @Test
    void shouldThrowMovieNotFoundWhenIdNotExists() {
        given(movieRepository.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.getMovieById(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
    }

    @Test
    void shouldReturnAllMovies() {
        Movie m1 = new Movie("A", "Director A", 2001, "Drama");
        Movie m2 = new Movie("B", "Director B", 2002, "Comedy");
        given(movieRepository.findAll()).willReturn(List.of(m1, m2));

        List<MovieResponse> movies = movieService.getAllMovies();

        assertThat(movies).hasSize(2);
        assertThat(movies).extracting("title").containsExactly("A", "B");
    }
    
    @Test
    void shouldReturnNullWhenNoRatingsForAverage() {
        Movie movie = new Movie("Test Movie", "Test Director", 2020, "Test");
        movie.setId(1L);
        given(movieRepository.findById(1L)).willReturn(Optional.of(movie));
        given(ratingRepository.findByMovieId(1L)).willReturn(List.of());

        Double averageRating = movieService.getAverageRating(1L);

        assertThat(averageRating).isNull();
    }
}