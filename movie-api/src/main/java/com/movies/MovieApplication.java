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

    @Bean
    CommandLineRunner initDatabase(MovieRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Movie("Inception", "Nolan", 2010, "Sci-Fi"));
                repository.save(new Movie("The Godfather", "Coppola", 1972, "Crime"));
                repository.save(new Movie("Spirited Away", "Miyazaki", 2001, "Animation"));
            }
        };
    }
}
