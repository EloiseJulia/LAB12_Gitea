package com.movies.config;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class DataInitializer {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Bean
    @Profile("dev")
    public CommandLineRunner initDatabase(MovieRepository movieRepository) {
        return args -> {
            logger.info("Initializing database with sample movies...");
            
            if (movieRepository.count() == 0) {
                // Create and save sample movies
                Movie movie1 = new Movie();
                movie1.setTitle("The Shawshank Redemption");
                movie1.setDirector("Frank Darabont");
                movie1.setReleaseYear(1994);
                movie1.setGenre("Drama");
                movieRepository.save(movie1);
                
                Movie movie2 = new Movie();
                movie2.setTitle("The Godfather");
                movie2.setDirector("Francis Ford Coppola");
                movie2.setReleaseYear(1972);
                movie2.setGenre("Crime");
                movieRepository.save(movie2);
                
                Movie movie3 = new Movie();
                movie3.setTitle("The Dark Knight");
                movie3.setDirector("Christopher Nolan");
                movie3.setReleaseYear(2008);
                movie3.setGenre("Action");
                movieRepository.save(movie3);
                
                Movie movie4 = new Movie();
                movie4.setTitle("Pulp Fiction");
                movie4.setDirector("Quentin Tarantino");
                movie4.setReleaseYear(1994);
                movie4.setGenre("Crime");
                movieRepository.save(movie4);
                
                Movie movie5 = new Movie();
                movie5.setTitle("Forrest Gump");
                movie5.setDirector("Robert Zemeckis");
                movie5.setReleaseYear(1994);
                movie5.setGenre("Drama");
                movieRepository.save(movie5);
                
                logger.info("Database initialized with {} movies", movieRepository.count());
            }
        };
    }
}