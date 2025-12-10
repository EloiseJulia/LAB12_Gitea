package com.movies.controller;

import com.movies.entity.Movie;
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test") // 禁用 initData Bean
@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    void testGetMovies() throws Exception {
        // 模拟 Service 返回值
        when(movieService.getAllMovies()).thenReturn(
                List.of(new Movie(1L, "Test Movie", 2025, "Director"))
        );

        mockMvc.perform(get("/api/movies")) // 注意路径必须和 Controller 一致
               .andExpect(status().isOk());
    }
}
