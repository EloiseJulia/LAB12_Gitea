package com.movie;

import com.movie.model.Movie;
import com.movie.repository.MovieRepository;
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
    CommandLineRunner initDatabase(MovieRepository movieRepository) {
        return args -> {
            movieRepository.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepository.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
            movieRepository.save(new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama"));
            movieRepository.save(new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi"));
            
            System.out.println("Test data initialized!");
        };
    }
}