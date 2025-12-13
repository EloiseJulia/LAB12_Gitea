package com.movies.service;

import com.movies.entity.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingServiceImpl ratingService;

    private Rating rating;

    @BeforeEach
    void setUp() {
        rating = new Rating();
    }

    @Test
    void shouldRejectNegativeRating() {
        // given
        rating.setScore(-1);

        // when + then
        assertThrows(RuntimeException.class, () ->
                ratingService.addRating(rating)
        );

        // ✅ 验证：非法数据不会被保存
        verify(ratingRepository, never()).save(rating);
    }
}
