// 文件路径: movie-api/src/main/java/com/movies/service/RatingService.java
package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import java.util.List;

public interface RatingService {
    RatingResponse addRating(AddRatingRequest request);
    List<RatingResponse> getRatingsByMovieId(Long movieId);
}