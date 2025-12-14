// 文件路径: movie-api/src/main/java/com/movies/service/MovieService.java
package com.movies.service;

import com.movies.dto.MovieResponse;
import java.util.List;

public interface MovieService {
    List<MovieResponse> getAllMovies();
    MovieResponse getMovieById(Long id);
    List<MovieResponse> getMoviesByGenre(String genre);
    List<MovieResponse> getMoviesByReleaseYear(Integer releaseYear);
    // 用于在应用启动时初始化数据的方法
    void initializeData(); 
}