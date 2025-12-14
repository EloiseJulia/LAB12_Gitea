// 文件路径: movie-api/src/main/java/com/movies/controller/MovieController.java
package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.MovieResponse;
import com.movies.dto.RatingResponse;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // 标记为 RESTful 控制器
@RequestMapping("/api/movies") // 定义基础路径
public class MovieController {

    private final MovieService movieService;
    private final RatingService ratingService;

    // 依赖注入 (使用构造函数注入)
    public MovieController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService;
        this.ratingService = ratingService;
    }

    // 1. 获取所有电影列表
    // GET /api/movies
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }
    
    // 2. 根据 ID 获取单个电影详情
    // GET /api/movies/{id}
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    // 3. 根据类型 (Genre) 过滤电影
    // GET /api/movies/search?genre=Sci-Fi
    @GetMapping("/search")
    public ResponseEntity<List<MovieResponse>> searchMovies(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year) {
        
        if (genre != null) {
            return ResponseEntity.ok(movieService.getMoviesByGenre(genre));
        }
        if (year != null) {
            return ResponseEntity.ok(movieService.getMoviesByReleaseYear(year));
        }
        
        // 如果没有查询参数，返回所有电影
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    // 4. 为电影添加评分
    // POST /api/movies/ratings
    @PostMapping("/ratings")
    public ResponseEntity<RatingResponse> addRating(
            @Valid @RequestBody AddRatingRequest request) { // @Valid 启用验证
        
        RatingResponse newRating = ratingService.addRating(request);
        // 返回 201 Created 状态码
        return new ResponseEntity<>(newRating, HttpStatus.CREATED);
    }

    // 5. 获取某部电影的所有评分
    // GET /api/movies/{id}/ratings
    @GetMapping("/{id}/ratings")
    public ResponseEntity<List<RatingResponse>> getRatingsForMovie(@PathVariable Long id) {
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(id);
        return ResponseEntity.ok(ratings);
    }
}