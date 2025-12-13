package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    // 使用构造函数注入依赖
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    /**
     * 获取所有电影列表
     */
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取单个电影详情
     */
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return mapToMovieResponse(movie);
    }

    /**
     * 保存电影（虽然题目没明说，但通常需要这个方法来初始化数据或扩展功能）
     */
    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    /**
     * 辅助方法：将 Movie 实体转换为 MovieResponse DTO
     * 并计算平均评分和总评分数
     */
    private MovieResponse mapToMovieResponse(Movie movie) {
        double averageRating = 0.0;
        int totalRatings = 0;

        // 防止空指针，确保 ratings 列表存在且不为空才进行计算
        if (movie.getRatings() != null && !movie.getRatings().isEmpty()) {
            totalRatings = movie.getRatings().size();
            // ⚠️ 假设 Rating 实体类有名为 getStars() 的方法返回评分数值
            // 如果你的方法名不一样，请修改这里
            double sum = movie.getRatings().stream()
                    .mapToDouble(rating -> rating.getStars())
                    .sum();
            // 保留一位小数
            averageRating = Math.round((sum / totalRatings) * 10.0) / 10.0;
        }

        // 使用 MovieResponse 的构造函数创建 DTO 对象
        // ⚠️ 请确保 Movie 实体类有对应的 getTitle, getDirector 等 getter 方法
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings
        );
    }
}