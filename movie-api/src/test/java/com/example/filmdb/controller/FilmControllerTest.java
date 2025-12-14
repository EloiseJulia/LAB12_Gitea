package com.example.filmdb.controller;

import com.example.filmdb.dto.FilmDTO;
import com.example.filmdb.service.FilmService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FilmController.class)
class FilmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FilmService filmService;

    @Test
    void getAllFilms_ReturnsFilmList() throws Exception {
        FilmDTO film = new FilmDTO();
        film.setId(1L);
        film.setTitle("Test Film");
        film.setDirector("Test Director");
        film.setYear(2023);
        film.setGenre("Action");

        when(filmService.getAllFilms()).thenReturn(Arrays.asList(film));

        mockMvc.perform(get("/api/films"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].title").value("Test Film"))
                .andExpect(jsonPath("$[0].director").value("Test Director"));
    }

    @Test
    void getFilmById_ExistingId_ReturnsFilm() throws Exception {
        FilmDTO film = new FilmDTO();
        film.setId(1L);
        film.setTitle("Test Film");

        when(filmService.getFilmById(1L)).thenReturn(film);

        mockMvc.perform(get("/api/films/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Film"));
    }

    @Test
    void searchFilms_ReturnsMatchingFilms() throws Exception {
        FilmDTO film = new FilmDTO();
        film.setTitle("Matrix");

        when(filmService.searchByTitle("Matrix")).thenReturn(Arrays.asList(film));

        mockMvc.perform(get("/api/films/search").param("title", "Matrix"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Matrix"));
    }
}
