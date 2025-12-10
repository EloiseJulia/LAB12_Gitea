package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Ratings", description = "电影评分管理")
@SecurityRequirement(name = "bearerAuth")
public class RatingController {
    
    private final RatingService ratingService;
    
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }
    
    @Operation(summary = "添加评分", description = "为指定电影添加评分")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "评分创建成功"),
        @ApiResponse(responseCode = "400", description = "请求参数无效"),
        @ApiResponse(responseCode = "404", description = "电影不存在"),
        @ApiResponse(responseCode = "401", description = "未认证或Token无效"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PostMapping
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody AddRatingRequest request) {
        RatingResponse rating = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }
    
    @Operation(summary = "获取电影评分", description = "获取指定电影的所有评分")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取评分列表"),
        @ApiResponse(responseCode = "404", description = "电影不存在"),
        @ApiResponse(responseCode = "401", description = "未认证或Token无效"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(
            @Parameter(description = "电影ID", required = true, example = "1")
            @PathVariable Long movieId) {
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
}