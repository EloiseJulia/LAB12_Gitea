package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    /**
     * *** 修正后的方法：现在接受 Movie 实体作为参数 ***
     * 这与 MovieControllerTest.java 中的 Mock 行为完美匹配。
     */
    public Movie createMovie(Movie movie) {
        // 直接保存控制器传递的 Movie 实体
        return movieRepository.save(movie);
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }
}
