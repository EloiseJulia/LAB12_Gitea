package com.movies.movie_api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;

@SpringBootApplication
public class MovieApiApplication {

    private static final Logger logger = LoggerFactory.getLogger(MovieApiApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(MovieApiApplication.class, args);
        logger.info("Movie Rating API started successfully!");
    }

    @Profile("prod")
    @Bean
    public CommandLineRunner initDatabase(MovieRepository movieRepository) {
        return args -> {
            logger.info("Initializing test data...");

            Movie movie1 = new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama");
            Movie movie2 = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Crime");
            Movie movie3 = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
            Movie movie4 = new Movie("Pulp Fiction", "Quentin Tarantino", 1994, "Crime");
            Movie movie5 = new Movie("Forrest Gump", "Robert Zemeckis", 1994, "Drama");

            movieRepository.save(movie1);
            movieRepository.save(movie2);
            movieRepository.save(movie3);
            movieRepository.save(movie4);
            movieRepository.save(movie5);

            logger.info("Test data initialized with {} movies", movieRepository.count());
        };
    }
}