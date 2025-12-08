package com.xianqinglin.movies.service;

import com.xianqinglin.movies.dto.AddRatingRequest;
import com.xianqinglin.movies.dto.RatingResponse;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;
    @Mock
    private RatingRepository ratingRepository;

    private RatingService service;

    @BeforeEach
    void setUp() {
        service = new RatingService(movieRepository, ratingRepository);
    }

    private Movie movie(Long id) {
        return new Movie("title", "dir", 2020, "genre") {
            {
                setId(id);
            }
        };
    }

    @Test
    void addRating_movieNotFound_throws() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addRating(new AddRatingRequest(99L, "u", 5, "c")))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 99 not found");
    }

    @Test
    void addRating_success_returnsResponse() {
        Movie m = movie(1L);
        AddRatingRequest req = new AddRatingRequest(1L, "  Alice  ", 4, "good");
        Rating saved = new Rating(m, "Alice", 4, "good");
        saved.setId(10L);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(m));
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        RatingResponse resp = service.addRating(req);

        assertThat(resp.getUserName()).isEqualTo("Alice"); // trimmed
        assertThat(resp.getStars()).isEqualTo(4);
        assertThat(resp.getId()).isEqualTo(10L);
    }

    @Test
    void getRatingsByMovieId_movieNotFound_throws() {
        when(movieRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getRatingsByMovieId(1L))
                .isInstanceOf(MovieNotFoundException.class);
    }

    @Test
    void getRatingsByMovieId_existingMovie_returnsList() {
        Movie m = movie(2L);
        Rating r1 = new Rating(m, "u1", 5, "great");
        Rating r2 = new Rating(m, "u2", 3, "ok");
        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of(r1, r2));

        List<RatingResponse> list = service.getRatingsByMovieId(2L);

        assertThat(list).hasSize(2);
        assertThat(list.get(0).getStars()).isEqualTo(5);
        assertThat(list.get(1).getStars()).isEqualTo(3);
    }

    @Test
    void buildRating_trimsUsername() {
        Movie m = movie(1L);
        AddRatingRequest req = new AddRatingRequest(1L, "  Bob  ", 5, null);

        Rating r = service.buildRating(m, req);

        assertThat(r.getUserName()).isEqualTo("Bob");
    }
}