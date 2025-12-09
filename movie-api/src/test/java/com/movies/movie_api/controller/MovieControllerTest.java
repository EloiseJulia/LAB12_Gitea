package com.movies.movie_api.controller;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.service.MovieService;
import org.junit.jupiter.api.Test; // ✅ JUnit 5
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean; // 注意：Spring Boot 3.4+ 推荐用 @MockitoBean，但 @MockBean 在 3.x 早期仍然可用
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    void getAll_ShouldReturnList() throws Exception {
        when(movieService.findAll()).thenReturn(List.of(
                new Movie("Test Movie", "Director", 2024, "Action")
        ));

        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }

    @Test
    void create_ShouldReturnMovie() throws Exception {
        Movie movie = new Movie("New Movie", "Me", 2025, "Drama");
        when(movieService.create(any(Movie.class))).thenReturn(movie);

        // 注意：这里手动构建 JSON 字符串，实际项目中建议用 ObjectMapper
        String movieJson = "{\"title\":\"New Movie\", \"director\":\"Me\", \"releaseYear\":2025, \"genre\":\"Drama\"}";

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movieJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Movie"));
    }
}
