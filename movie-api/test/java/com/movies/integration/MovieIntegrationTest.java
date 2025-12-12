package com.movies.integration;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class MovieIntegrationTest {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Test
    void saveAndRetrieveMovie() {
        Movie movie = Movie.builder()
                .title("Integration Test Movie")
                .director("Test Director")
                .releaseYear(2023)
                .build();
        
        Movie saved = movieRepository.save(movie);
        
        assertNotNull(saved.getId());
        assertEquals("Integration Test Movie", saved.getTitle());
        
        Movie found = movieRepository.findById(saved.getId()).orElse(null);
        assertNotNull(found);
        assertEquals(saved.getId(), found.getId());
    }
    
    @Test
    void saveMovieWithRatings() {
        Movie movie = Movie.builder()
                .title("Movie with Ratings")
                .director("Director")
                .releaseYear(2023)
                .build();
        
        Movie savedMovie = movieRepository.save(movie);
        
        Rating rating1 = Rating.builder()
                .score(9)
                .comment("Great")
                .reviewerName("John")
                .movie(savedMovie)
                .build();
        
        Rating rating2 = Rating.builder()
                .score(8)
                .comment("Good")
                .reviewerName("Jane")
                .movie(savedMovie)
                .build();
        
        ratingRepository.save(rating1);
        ratingRepository.save(rating2);
        
        List<Rating> ratings = ratingRepository.findByMovieId(savedMovie.getId());
        assertEquals(2, ratings.size());
        assertEquals(8.5, savedMovie.getAverageRating(), 0.1);
    }
}