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
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> {
            // Create and save 3 movies using Movie constructor
            movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
            
            System.out.println("Database initialized with sample movies!");
        };
    }
}

