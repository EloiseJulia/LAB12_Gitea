package com.movies.movies_api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.movies.movies_api.model.Movie;
import com.movies.movies_api.repository.MovieRepository;

@SpringBootApplication
public class MoviesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MoviesApiApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> {
            movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
        };
    }
}
