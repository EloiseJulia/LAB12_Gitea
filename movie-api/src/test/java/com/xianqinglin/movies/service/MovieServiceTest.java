package com.xianqinglin.movies.service;

import com.xianqinglin.movies.dto.MovieResponse;
import com.xianqinglin.movies.exception.MovieNotFoundException;
import com.xianqinglin.movies.model.Movie;
import com.xianqinglin.movies.model.Rating;
import com.xianqinglin.movies.repository.MovieRepository;
import com.xianqinglin.movies.repository.RatingRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;
    @Mock
    private RatingRepository ratingRepository;

    private MovieService service;

    private Movie movie(Long id, String title) {
        Movie m = new Movie(title, "dir", 2020, "genre");
        m.setId(id);
        return m;
    }

    private Rating rating(Movie movie, int stars) {
        return new Rating(movie, "user", stars, null);
    }

    @BeforeEach
    void setUp() {
        service = new MovieService(movieRepository, ratingRepository);
    }

    @Test
    void getAllMovies_emptyRepo_returnsEmpty() {
        when(movieRepository.findAll()).thenReturn(List.of());

        assertThat(service.getAllMovies()).isEmpty();
    }

    @Test
    void getAllMovies_twoMovies_convertsCorrectly() {
        Movie m1 = movie(1L, "A");
        Movie m2 = movie(2L, "B");
        when(movieRepository.findAll()).thenReturn(List.of(m1, m2));

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(rating(m1, 5)));
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of());

        List<MovieResponse> resp = service.getAllMovies();

        assertThat(resp).hasSize(2);
        assertThat(resp.get(0).getTitle()).isEqualTo("A");
        assertThat(resp.get(0).getAverageRating()).isEqualTo(5.0);
        assertThat(resp.get(1).getAverageRating()).isNull();
    }

    @Test
    void getMovieById_missingId_throws() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMovieById(99L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with ID 99 not found");
    }

    @Test
    void getAverageRating_noRatings_returnsNull() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        assertThat(service.getAverageRating(1L)).isNull();
    }

    @Test
    void getAverageRating_movieNotExist_throws() {
        when(movieRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getAverageRating(1L))
                .isInstanceOf(MovieNotFoundException.class);
    }

    @Test
    void convertToResponse_privateMethod_integrationSmoke() {
        Movie m = movie(10L, "Interstellar");
        when(movieRepository.existsById(10L)).thenReturn(true);
        when(ratingRepository.findByMovieId(10L))
                .thenReturn(List.of(rating(m, 5), rating(m, 3)));

        MovieResponse r = service.convertToResponse(m);

        assertThat(r.getTitle()).isEqualTo("Interstellar");
        assertThat(r.getAverageRating()).isEqualTo(4.0);
        assertThat(r.getTotalRatings()).isEqualTo(8);
    }
}