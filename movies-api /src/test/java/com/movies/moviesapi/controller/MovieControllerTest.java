package com.movies.moviesapi.controller;

import com.movies.moviesapi.service.MovieService;
import com.movies.moviesapi.service.RatingService;
import com.movies.moviesapi.repository.MovieRepository; // ✅ 新增导入
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;
    
    @MockBean
    private RatingService ratingService;

    // ✅ 修复关键点：虽然 Controller 不用它，但主程序的 CommandLineRunner 需要它
    // 加了这个 MockBean，Spring 上下文就能成功启动了
    @MockBean
    private MovieRepository movieRepository;

    @Test
    void getAllMovies_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk());
    }
}