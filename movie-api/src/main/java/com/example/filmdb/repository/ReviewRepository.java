package com.example.filmdb.repository;

import com.example.filmdb.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByFilmId(Long filmId);

    @Query("SELECT AVG(r.score) FROM Review r WHERE r.film.id = :filmId")
    Double calculateAverageScore(Long filmId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.film.id = :filmId")
    Integer countByFilmId(Long filmId);
}
