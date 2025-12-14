package com.example.filmdb.service;

import com.example.filmdb.dto.CreateReviewRequest;
import com.example.filmdb.dto.ReviewDTO;
import com.example.filmdb.entity.Film;
import com.example.filmdb.entity.Review;
import com.example.filmdb.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final FilmService filmService;

    public ReviewService(ReviewRepository reviewRepository, FilmService filmService) {
        this.reviewRepository = reviewRepository;
        this.filmService = filmService;
    }

    public ReviewDTO addReview(CreateReviewRequest request) {
        Film film = filmService.getFilmEntityById(request.getFilmId());
        
        Review review = new Review();
        review.setFilm(film);
        review.setReviewerName(request.getReviewerName());
        review.setScore(request.getScore());
        review.setComment(request.getComment());
        
        Review saved = reviewRepository.save(review);
        
        // Update film's average score
        recalculateFilmScore(film.getId());
        
        return ReviewDTO.fromEntity(saved);
    }

    public List<ReviewDTO> getReviewsByFilm(Long filmId) {
        // Verify film exists
        filmService.getFilmById(filmId);
        
        return reviewRepository.findByFilmId(filmId)
                .stream()
                .map(ReviewDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Double getAverageScore(Long filmId) {
        // Verify film exists
        filmService.getFilmById(filmId);
        
        Double avg = reviewRepository.calculateAverageScore(filmId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    private void recalculateFilmScore(Long filmId) {
        Double avgScore = reviewRepository.calculateAverageScore(filmId);
        Integer voteCount = reviewRepository.countByFilmId(filmId);
        
        if (avgScore != null) {
            avgScore = Math.round(avgScore * 10.0) / 10.0;
        } else {
            avgScore = 0.0;
        }
        
        filmService.updateFilmScore(filmId, avgScore, voteCount);
    }
}
