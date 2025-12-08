package com.movies.service;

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

    @InjectMocks
    private RatingService service;

    // Test 1: 正常添加评分
    @Test
    void shouldAddValidRating() {
        Rating rating = new Rating(1L, 5);
        when(repository.save(any(Rating.class))).thenReturn(rating);
        Rating saved = service.addRating(rating);
        assertEquals(5, saved.getStars());
    }

    // Test 2: 获取某电影的评分
    @Test
    void shouldGetRatingsForMovie() {
        when(repository.findByMovieId(1L)).thenReturn(List.of(new Rating(1L, 4), new Rating(1L, 5)));
        List<Rating> ratings = service.getRatingsForMovie(1L);
        assertEquals(2, ratings.size());
    }

    // Test 3 (异常测试): 评分不能超过 5
    @Test
    void shouldThrowExceptionForHighRating() {
        Rating badRating = new Rating(1L, 6); // 6星是非法的
        assertThrows(IllegalArgumentException.class, () -> service.addRating(badRating));
    }

    // Test 4 (异常测试): 评分不能小于 1
    @Test
    void shouldThrowExceptionForLowRating() {
        Rating badRating = new Rating(1L, 0); // 0星是非法的
        assertThrows(IllegalArgumentException.class, () -> service.addRating(badRating));
    }
}