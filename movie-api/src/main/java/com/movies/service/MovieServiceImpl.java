// 文件路径: movie-api/src/main/java/com/movies/service/MovieServiceImpl.java
package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    public MovieServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional(readOnly = true) // 标记为只读事务，优化查询性能
    public List<MovieResponse> getAllMovies() {
        // 查找所有电影并转换为响应 DTO
        return movieRepository.findAll().stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id)); // 抛出自定义异常
        return convertToResponseDto(movie);
    }
    
    // 省略 findByGenre 和 findByReleaseYear 的实现 (与 getAllMovies 类似，但调用不同的 Repository 方法)
    @Override
    @Transactional(readOnly = true)
    public List<MovieResponse> getMoviesByGenre(String genre) {
        return movieRepository.findByGenre(genre).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponse> getMoviesByReleaseYear(Integer releaseYear) {
        return movieRepository.findByReleaseYear(releaseYear).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * 核心逻辑：将 Movie 实体转换为 MovieResponse DTO，并计算平均分。
     */
    private MovieResponse convertToResponseDto(Movie movie) {
        // 遍历所有评分，计算平均分。如果没有评分，则平均分为 0.0
        double avgRating = movie.getRatings().stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);

        MovieResponse dto = new MovieResponse();
        dto.setId(movie.getId());
        dto.setTitle(movie.getTitle());
        dto.setDirector(movie.getDirector());
        dto.setReleaseYear(movie.getReleaseYear());
        dto.setGenre(movie.getGenre());
        // 保留两位小数
        dto.setAverageRating(Math.round(avgRating * 100.0) / 100.0);
        dto.setTotalRatings(movie.getRatings().size());
        return dto;
    }

    // 初始化数据方法 (用于测试)
    @Override
    @Transactional
    public void initializeData() {
        Movie m1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        Movie m2 = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Crime");
        Movie m3 = new Movie("Pulp Fiction", "Quentin Tarantino", 1994, "Crime");
        
        movieRepository.saveAll(List.of(m1, m2, m3));
    }
}