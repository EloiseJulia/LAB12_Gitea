package com.movies.demo.controller;

import com.movies.demo.dto.MovieResponse;
import com.movies.demo.exception.MovieNotFoundException;
import com.movies.demo.service.MovieService;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureMockMvc
@Transactional
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private MovieService movieService;

    @Test
    void getAllMovies_shouldReturnOkAndMovieList() throws Exception {
        // Given
        MovieResponse movie1 = new MovieResponse();
        movie1.setId(1L);
        movie1.setTitle("Inception");
        movie1.setAverageRating(4.5);
        movie1.setTotalRatings(2);

        MovieResponse movie2 = new MovieResponse();
        movie2.setId(2L);
        movie2.setTitle("Amelie");
        movie2.setAverageRating(null);
        movie2.setTotalRatings(0);

        when(movieService.getAllMovies()).thenReturn(Arrays.asList(movie1, movie2));

        // When & Then
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[0].averageRating").value(4.5))
                .andExpect(jsonPath("$[1].averageRating").doesNotExist()); // null 不会序列化为字段

        verify(movieService).getAllMovies();
    }

    @Test
    void getMovieById_shouldReturnOkAndMovie_whenExists() throws Exception {
        // Given
        MovieResponse movie = new MovieResponse();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setDirector("Christopher Nolan");
        movie.setAverageRating(4.5);

        when(movieService.getMovieById(1L)).thenReturn(movie);

        // When & Then
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.averageRating").value(4.5));

        verify(movieService).getMovieById(1L);
    }

    @Test
    void getMovieById_shouldReturnNotFound_whenMovieDoesNotExist() throws Exception {
        // Given
        when(movieService.getMovieById(999L)).thenThrow(new MovieNotFoundException(999L));

        // When & Then
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Movie with id 999 not found"))
                .andExpect(jsonPath("$.path").value("/api/movies/999"));

        verify(movieService).getMovieById(999L);
    }

    @Test
    void getAverageRating_shouldReturnOkAndNumber_whenExists() throws Exception {
        // Given
        when(movieService.getAverageRating(1L)).thenReturn(4.2);

        // When & Then
        mockMvc.perform(get("/api/movies/1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("4.2")); // 注意：返回的是纯数字，不是 JSON 对象

        verify(movieService).getAverageRating(1L);
    }

    @Test
    void getAverageRating_shouldReturnOkAndNull_whenNoRatings() throws Exception {
        // Given
        when(movieService.getAverageRating(2L)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/movies/2/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("")); // null 返回空 body（或 "null"，取决于配置）

        // 如果希望返回 JSON null，建议返回 ResponseEntity<Double> 并用 @JsonInclude(NON_NULL)
        // 但当前实现返回纯 Double，Spring 会序列化为 JSON null → body: "null"
        // 可选：修改控制器为 ResponseEntity<?> 并显式处理
    }

    @Test
    void getAverageRating_shouldReturnNotFound_whenMovieDoesNotExist() throws Exception {
        // Given
        when(movieService.getAverageRating(999L)).thenThrow(new MovieNotFoundException(999L));

        // When & Then
        mockMvc.perform(get("/api/movies/999/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie with id 999 not found"));

        verify(movieService).getAverageRating(999L);
    }
}
