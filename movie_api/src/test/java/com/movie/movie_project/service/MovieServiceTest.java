package com.movie.movie_project.service;

import com.movie.movie_project.dto.MovieResponse;
import com.movie.movie_project.model.Movie;
import com.movie.movie_project.repository.MovieRepository;
import com.movie.movie_project.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie1;

    @BeforeEach
    void setup() {
        movie1 = new Movie("Test Movie", "Some Director", 2020, "Drama");
        movie1.setId(1L);
    }

    @Test
    void getAllMovies_returnsMappedResponses() {
        when(movieRepository.findAll()).thenReturn(List.of(movie1));

        List<MovieResponse> result = movieService.getAllMovies();

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        MovieResponse r = result.get(0);
        assertThat(r.getTitle()).isEqualTo("Test Movie");
        assertThat(r.getTotalRatings()).isEqualTo(0);
    }

    @Test
    void getMovieById_found_returnsResponse() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));

        MovieResponse resp = movieService.getMovieById(1L);

        assertThat(resp).isNotNull();
        assertThat(resp.getId()).isEqualTo(1L);
        assertThat(resp.getTitle()).isEqualTo("Test Movie");
    }

    @Test
    void getAverageRating_emptyRatings_returnsNull() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        Double avg = movieService.getAverageRating(1L);

        assertThat(avg).isNull();
    }
}
