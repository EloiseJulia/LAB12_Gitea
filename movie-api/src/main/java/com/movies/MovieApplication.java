package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    // This bean runs automatically on startup to load initial data into the in-memory database
    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> {
            movieRepo.save(new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama"));
            movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Crime"));
            movieRepo.save(new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action"));
            movieRepo.save(new Movie("Pulp Fiction", "Quentin Tarantino", 1994, "Crime"));
        };
    }
}