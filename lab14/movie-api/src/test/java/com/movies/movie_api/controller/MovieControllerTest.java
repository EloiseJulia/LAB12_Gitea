package com.movies.movie_api.controller;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() throws Exception {
        Movie movie = new Movie("Inception", "Sci-Fi", 2010);
        List<Movie> movies = Arrays.asList(movie);
        given(movieService.getAllMovies()).willReturn(movies);

        mockMvc.perform(get("/api/movies"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Inception")));
    }

    @Test
    void shouldAddMovie() throws Exception {
        Movie movie = new Movie("Inception", "Sci-Fi", 2010);
        given(movieService.addMovie(any(Movie.class))).willReturn(movie);

        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Inception\", \"genre\":\"Sci-Fi\", \"releaseYear\":2010}"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(content().string(containsString("Inception")));
    }

    @Test
    void shouldReturn404WhenMovieNotFound() throws Exception {
        given(movieService.getMovieById(999L)).willReturn(null);

        mockMvc.perform(get("/api/movies/999"))
                .andDo(print())
                .andExpect(status().isNotFound()); 
    }
}
