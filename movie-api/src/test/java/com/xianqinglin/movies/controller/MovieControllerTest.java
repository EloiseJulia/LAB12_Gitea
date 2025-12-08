package com.xianqinglin.movies.controller;

import com.xianqinglin.movies.dto.MovieResponse;
import com.xianqinglin.movies.exception.MovieNotFoundException;
import com.xianqinglin.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

        @Autowired
        private MockMvc mvc;

        @MockitoBean
        private MovieService movieService;

        private MovieResponse dummyResponse(Long id, String title) {
                return new MovieResponse(id, title, "dir", 2020, "genre", 4.5, 9);
        }

        @Test
        void getAllMovies_ok() throws Exception {
                when(movieService.getAllMovies())
                                .thenReturn(List.of(dummyResponse(1L, "A"), dummyResponse(2L, "B")));

                mvc.perform(get("/api/movies"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].title").value("A"))
                                .andExpect(jsonPath("$[1].title").value("B"));
        }

        @Test
        void getMovieById_found() throws Exception {
                when(movieService.getMovieById(1L))
                                .thenReturn(dummyResponse(1L, "Interstellar"));

                mvc.perform(get("/api/movies/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.title").value("Interstellar"));
        }

        @Test
        void getMovieById_notFound_returns404() throws Exception {
                when(movieService.getMovieById(99L))
                                .thenThrow(new MovieNotFoundException(99L));

                mvc.perform(get("/api/movies/99"))
                                .andExpect(status().isNotFound());
        }

        @Test
        void getAverageRating_exists() throws Exception {
                when(movieService.getAverageRating(1L)).thenReturn(3.5);

                mvc.perform(get("/api/movies/1/average"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("3.5"));
        }

        @Test
        void getAverageRating_noRatings_nullBody() throws Exception {
                when(movieService.getAverageRating(1L)).thenReturn(null);

                mvc.perform(get("/api/movies/1/average"))
                                .andExpect(status().isOk())
                                .andExpect(content().string(""));
        }
}