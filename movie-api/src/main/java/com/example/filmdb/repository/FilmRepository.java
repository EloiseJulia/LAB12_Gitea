package com.example.filmdb.repository;

import com.example.filmdb.entity.Film;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FilmRepository extends JpaRepository<Film, Long> {

    List<Film> findByGenreIgnoreCase(String genre);

    List<Film> findByYear(Integer year);

    @Query("SELECT f FROM Film f WHERE LOWER(f.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Film> searchByTitle(String keyword);

    List<Film> findByDirectorContainingIgnoreCase(String director);
}
