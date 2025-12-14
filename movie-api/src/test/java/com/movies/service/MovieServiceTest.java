package com.movies.service;

import com.movies.dto.MovieDTO;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
// 核心修复：类名改为 MovieServiceTest（匹配文件名）
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMovieDTOs_ShouldReturnDTOList() {
        Movie movie = new Movie(1L, "Test Movie", 2023);
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        List<MovieDTO> dtos = movieService.getAllMovieDTOs();
        assertEquals(1, dtos.size());
        assertEquals(1L, dtos.get(0).getId());
        assertEquals("Test Movie", dtos.get(0).getTitle());
    }

    @Test
    void createMovie_ShouldReturnSavedDTO() {
        MovieDTO dto = new MovieDTO(null, "New Movie", 2023);
        
        Movie savedMovie = new Movie(1L, "New Movie", 2023);
        when(movieRepository.save(any(Movie.class))).thenReturn(savedMovie);

        MovieDTO result = movieService.createMovie(dto);
        assertEquals(1L, result.getId());
        assertEquals("New Movie", result.getTitle());
    }
}