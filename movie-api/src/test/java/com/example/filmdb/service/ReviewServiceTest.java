package com.example.filmdb.service;

import com.example.filmdb.dto.CreateReviewRequest;
import com.example.filmdb.dto.ReviewDTO;
import com.example.filmdb.entity.Film;
import com.example.filmdb.entity.Review;
import com.example.filmdb.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private FilmService filmService;

    private ReviewService reviewService;
    private Film testFilm;
    private Review testReview;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepository, filmService);
        
        testFilm = new Film("Test Movie", "Test Director", 2023, "Action");
        testFilm.setId(1L);
        
        testReview = new Review(testFilm, "Reviewer1", 4, "Good movie");
        testReview.setId(1L);
    }

    @Test
    void addReview_ValidRequest_ReturnsCreatedReview() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setFilmId(1L);
        request.setReviewerName("Reviewer1");
        request.setScore(4);
        request.setComment("Good movie");

        when(filmService.getFilmEntityById(1L)).thenReturn(testFilm);
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);
        when(reviewRepository.calculateAverageScore(1L)).thenReturn(4.0);
        when(reviewRepository.countByFilmId(1L)).thenReturn(1);

        ReviewDTO result = reviewService.addReview(request);

        assertNotNull(result);
        assertEquals("Reviewer1", result.getReviewerName());
        assertEquals(4, result.getScore());
    }

    @Test
    void getReviewsByFilm_ReturnsReviews() {
        when(filmService.getFilmById(1L)).thenReturn(null);
        when(reviewRepository.findByFilmId(1L)).thenReturn(Arrays.asList(testReview));

        List<ReviewDTO> result = reviewService.getReviewsByFilm(1L);

        assertEquals(1, result.size());
        assertEquals("Reviewer1", result.get(0).getReviewerName());
    }

    @Test
    void getAverageScore_ReturnsAverage() {
        when(filmService.getFilmById(1L)).thenReturn(null);
        when(reviewRepository.calculateAverageScore(1L)).thenReturn(4.5);

        Double result = reviewService.getAverageScore(1L);

        assertEquals(4.5, result);
    }

    @Test
    void getAverageScore_NoReviews_ReturnsZero() {
        when(filmService.getFilmById(1L)).thenReturn(null);
        when(reviewRepository.calculateAverageScore(1L)).thenReturn(null);

        Double result = reviewService.getAverageScore(1L);

        assertEquals(0.0, result);
    }
}
