package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository repository;

    @Mock
    private MovieService movieService;

    @InjectMocks
    private RatingService service;

    // Test 1: 正常添加评分
    @Test
    void shouldAddValidRating() {
        // 准备请求 DTO
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("John");
        request.setStars(5);
        request.setComment("Great!");

        // 模拟依赖行为
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        when(movieService.getMovieEntityById(1L)).thenReturn(movie);
        
        Rating savedRating = new Rating(movie, "John", 5, "Great!");
        savedRating.setId(1L);
        when(repository.save(any(Rating.class))).thenReturn(savedRating);

        // 执行测试
        RatingResponse response = service.addRating(request);
        
        // 验证结果
        assertEquals(5, response.getStars());
        assertEquals("John", response.getUserName());
    }

    // Test 2: 获取某电影的评分
    @Test
    void shouldGetRatingsForMovie() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        when(movieService.getMovieEntityById(1L)).thenReturn(movie);

        List<Rating> ratings = List.of(
            new Rating(movie, "User1", 4, "Good"),
            new Rating(movie, "User2", 5, "Best")
        );
        when(repository.findByMovieId(1L)).thenReturn(ratings);

        List<RatingResponse> responses = service.getRatingsForMovie(1L);
        assertEquals(2, responses.size());
    }

    // Test 3 (异常测试): 评分不能超过 5
    @Test
    void shouldThrowExceptionForHighRating() {
        AddRatingRequest badRequest = new AddRatingRequest();
        badRequest.setStars(6); // 6星是非法的
        assertThrows(IllegalArgumentException.class, () -> service.addRating(badRequest));
    }

    // Test 4 (异常测试): 评分不能小于 1
    @Test
    void shouldThrowExceptionForLowRating() {
        AddRatingRequest badRequest = new AddRatingRequest();
        badRequest.setStars(0); // 0星是非法的
        assertThrows(IllegalArgumentException.class, () -> service.addRating(badRequest));
    }
}