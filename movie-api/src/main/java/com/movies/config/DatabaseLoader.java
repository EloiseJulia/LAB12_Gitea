package com.movies.config;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseLoader {

    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> {
            if (movieRepo.count() == 0) {
                movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
                movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
                movieRepo.save(new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama"));
            }
        };
    }
}
