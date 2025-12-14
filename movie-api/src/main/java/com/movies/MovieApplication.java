package com.movies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;

@SpringBootApplication
public class MovieApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> {
            if (movieRepo.count() == 0) {
                movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
                movieRepo.save(new Movie("The Matrix", "Wachowski Sisters", 1999, "Sci-Fi"));
                movieRepo.save(new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi"));
            }
        };
    }
}
