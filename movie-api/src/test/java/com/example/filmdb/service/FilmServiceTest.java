package com.example.filmdb.service;

import com.example.filmdb.dto.FilmDTO;
import com.example.filmdb.entity.Film;
import com.example.filmdb.exception.ResourceNotFoundException;
import com.example.filmdb.repository.FilmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmServiceTest {

    @Mock
    private FilmRepository filmRepository;

    @InjectMocks
    private FilmService filmService;

    private Film testFilm;

    @BeforeEach
    void setUp() {
        testFilm = new Film("Test Movie", "Test Director", 2023, "Action");
        testFilm.setId(1L);
    }

    @Test
    void getAllFilms_ReturnsListOfFilms() {
        when(filmRepository.findAll()).thenReturn(Arrays.asList(testFilm));

        List<FilmDTO> result = filmService.getAllFilms();

        assertEquals(1, result.size());
        assertEquals("Test Movie", result.get(0).getTitle());
        verify(filmRepository, times(1)).findAll();
    }

    @Test
    void getFilmById_ExistingId_ReturnsFilm() {
        when(filmRepository.findById(1L)).thenReturn(Optional.of(testFilm));

        FilmDTO result = filmService.getFilmById(1L);

        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
    }

    @Test
    void getFilmById_NonExistingId_ThrowsException() {
        when(filmRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> filmService.getFilmById(99L));
    }

    @Test
    void createFilm_ValidFilm_ReturnsCreatedFilm() {
        when(filmRepository.save(any(Film.class))).thenReturn(testFilm);

        Film newFilm = new Film("New Film", "Director", 2024, "Comedy");
        FilmDTO result = filmService.createFilm(newFilm);

        assertNotNull(result);
        verify(filmRepository, times(1)).save(any(Film.class));
    }

    @Test
    void deleteFilm_ExistingId_DeletesFilm() {
        when(filmRepository.findById(1L)).thenReturn(Optional.of(testFilm));
        doNothing().when(filmRepository).delete(testFilm);

        filmService.deleteFilm(1L);

        verify(filmRepository, times(1)).delete(testFilm);
    }

    @Test
    void searchByTitle_ReturnsMatchingFilms() {
        when(filmRepository.searchByTitle("Test")).thenReturn(Arrays.asList(testFilm));

        List<FilmDTO> result = filmService.searchByTitle("Test");

        assertEquals(1, result.size());
        assertEquals("Test Movie", result.get(0).getTitle());
    }
}
