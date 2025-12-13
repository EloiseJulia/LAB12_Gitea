package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieServiceImpl(MovieRepository movieRepository,
                            RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    @Override
    public Movie addMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    @Override
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    @Transactional
    public Rating addRating(Long movieId, Rating rating) {

        // ✅ 1. 评分合法性校验（解决 CI 失败的关键）
        if (rating.getScore() < 0) {
            throw new RuntimeException("Rating score cannot be negative");
        }

        // ✅ 2. 校验电影是否存在
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found with id: " + movieId)
                );

        // ✅ 3. 关联电影并保存评分
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }
}
