package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        // Service 已经返回了包含平均分的 DTO 列表
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        // Service 已经返回了包含平均分的 DTO
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    // ⚠️ 注意：如果你之前有单独获取平均分的接口（比如 getAverageRating），
    // 请删除它，因为现在获取电影详情时已经包含了平均分。
}