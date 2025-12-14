package com.movies.controller;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(MovieController.class)
class MovieControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean MovieService movieService;
    @MockBean RatingService ratingService;
    @Test
    void getAllMovies_ShouldReturnJson() throws Exception {
        MovieResponse m = new MovieResponse(); m.setTitle("Test Movie");
        given(movieService.getAllMovies()).willReturn(List.of(m));
        mockMvc.perform(get("/api/movies")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }
}
