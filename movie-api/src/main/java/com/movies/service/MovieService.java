package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import lombok.RequiredArgsConstructor; // Lombok: 自动生成包含 final 字段的构造函数
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // 推荐: 构造函数注入 (替代 @Autowired)
public class MovieService {

    private final MovieRepository movieRepository;

    // 1. 获取所有电影
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToResponse) // 把每个 Entity 转成 DTO
                .collect(Collectors.toList());
    }

    // 2. 根据 ID 获取电影
    public MovieResponse getMovieById(@NonNull Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    // 3. 获取平均分 (单独的接口逻辑)
    public Double getAverageRating(@NonNull Long movieId) {
        // 先检查电影是否存在
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        return calculateAverage(movie.getRatings());
    }

    // --- 辅助方法 (Private Methods) ---

    // 实体 -> DTO 转换器
    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());

        // 计算衍生字段
        List<Rating> ratings = movie.getRatings();
        response.setTotalRatings(ratings.size());
        response.setAverageRating(calculateAverage(ratings));

        return response;
    }

    // 计算平均分逻辑
    private Double calculateAverage(List<Rating> ratings) {
        if (ratings == null || ratings.isEmpty()) {
            return null; // 没有评分时返回 null
        }
        // 使用 Stream API 计算平均值
        return ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);
    }
}