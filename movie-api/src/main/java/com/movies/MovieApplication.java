package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class MovieApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    @Bean
    @Profile("!test")  // 只在非测试环境下启用
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> {
            // Create and save 3 movies for testing
            movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
        };
    }
}