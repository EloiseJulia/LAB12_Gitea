package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() {
        // Arrange
        Movie m1 = new Movie();
        m1.setTitle("Movie A");
        // Mock 仓库返回实体
        when(movieRepository.findAll()).thenReturn(Arrays.asList(m1));

        // Act
        // Service 返回 DTO
        List<MovieResponse> responses = movieService.getAllMovies();

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(movieRepository, times(1)).findAll();
    }
}
