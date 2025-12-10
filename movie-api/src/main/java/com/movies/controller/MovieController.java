package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "电影管理相关操作")
@SecurityRequirement(name = "bearerAuth")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @Operation(summary = "获取所有电影", description = "返回系统中的所有电影列表")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取电影列表"),
        @ApiResponse(responseCode = "401", description = "未认证或Token无效"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    @Operation(summary = "通过ID获取电影", description = "根据电影ID获取电影详情")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取电影详情"),
        @ApiResponse(responseCode = "404", description = "电影不存在"),
        @ApiResponse(responseCode = "401", description = "未认证或Token无效"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(
            @Parameter(description = "电影ID", required = true, example = "1")
            @PathVariable Long id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @Operation(summary = "获取电影平均评分", description = "获取指定电影的平均评分")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取平均评分"),
        @ApiResponse(responseCode = "404", description = "电影不存在"),
        @ApiResponse(responseCode = "401", description = "未认证或Token无效"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(
            @Parameter(description = "电影ID", required = true, example = "1")
            @PathVariable Long id) {
        Double averageRating = movieService.getAverageRating(id);
        return ResponseEntity.ok(averageRating);
    }
}