package com.example.filmdb.service;

import com.example.filmdb.dto.FilmDTO;
import com.example.filmdb.entity.Film;
import com.example.filmdb.exception.ResourceNotFoundException;
import com.example.filmdb.repository.FilmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FilmService {

    private final FilmRepository filmRepository;

    public FilmService(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    public List<FilmDTO> getAllFilms() {
        return filmRepository.findAll()
                .stream()
                .map(FilmDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public FilmDTO getFilmById(Long id) {
        Film film = filmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film not found with id: " + id));
        return FilmDTO.fromEntity(film);
    }

    public Film getFilmEntityById(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film not found with id: " + id));
    }

    public FilmDTO createFilm(Film film) {
        Film saved = filmRepository.save(film);
        return FilmDTO.fromEntity(saved);
    }

    public FilmDTO updateFilm(Long id, Film filmDetails) {
        Film film = getFilmEntityById(id);
        film.setTitle(filmDetails.getTitle());
        film.setDirector(filmDetails.getDirector());
        film.setYear(filmDetails.getYear());
        film.setGenre(filmDetails.getGenre());
        film.setDescription(filmDetails.getDescription());
        Film updated = filmRepository.save(film);
        return FilmDTO.fromEntity(updated);
    }

    public void deleteFilm(Long id) {
        Film film = getFilmEntityById(id);
        filmRepository.delete(film);
    }

    public List<FilmDTO> searchByTitle(String keyword) {
        return filmRepository.searchByTitle(keyword)
                .stream()
                .map(FilmDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<FilmDTO> getByGenre(String genre) {
        return filmRepository.findByGenreIgnoreCase(genre)
                .stream()
                .map(FilmDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public void updateFilmScore(Long filmId, Double avgScore, Integer voteCount) {
        Film film = getFilmEntityById(filmId);
        film.setAvgScore(avgScore);
        film.setVoteCount(voteCount);
        filmRepository.save(film);
    }
}
