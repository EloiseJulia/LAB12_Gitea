package com.example.movie;

import com.example.movie.dto.AddRatingRequest;
import com.example.movie.dto.MovieResponse;
import com.example.movie.model.Movie;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import com.example.movie.service.MovieService;
import com.example.movie.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class IntegrationTest {

    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private MovieService movieService;
    
    @Autowired
    private RatingService ratingService;

    @Test
    public void testMovieService() {
        // Test getAllMovies
        List<MovieResponse> movies = movieService.getAllMovies();
        assertEquals(3, movies.size());
        
        // Test getMovieById 1
        MovieResponse movie = movieService.getMovieById(1L);
        assertNotNull(movie);
        assertEquals("Amelie", movie.getTitle());
        
        // Test average rating with no ratings
        Double average = movieService.getAverageRating(1L);
        assertNull(average);
    }
    
    @Test
    public void testRatingService() {
        // Test adding a rating
        AddRatingRequest request = new AddRatingRequest(1L, "Test User", 5, "Great movie!");
        var rating = ratingService.addRating(request);
        
        assertNotNull(rating.getId());
        assertEquals("Test User", rating.getUserName());
        assertEquals(5, rating.getStars());
        assertEquals("Great movie!", rating.getComment());
        
        // Test getting ratings for a movie
        var ratings = ratingService.getRatingsByMovieId(1L);
        assertEquals(1, ratings.size());
        
        // Test average rating calculation
        Double average = movieService.getAverageRating(1L);
        assertEquals(5.0, average);
    }
    
    @Test
    public void testDataInitialization() {
        long movieCount = movieRepository.count();
        assertEquals(3, movieCount);
        
        Movie amelie = movieRepository.findById(1L).orElse(null);
        assertNotNull(amelie);
        assertEquals("Amelie", amelie.getTitle());
        assertEquals("Jean-Pierre Jeunet", amelie.getDirector());
    }
}