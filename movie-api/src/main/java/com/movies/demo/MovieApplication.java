package com.movies.demo;

import com.movies.demo.model.Movie;
import com.movies.demo.repository.MovieRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.stream.Stream;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class MovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    @Bean
    @Profile("dev")
    CommandLineRunner initDatabase(MovieRepository movieRepo) {
        return args -> Stream.of(
                new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"),
                new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"),
                new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"))
                .forEach(movieRepo::save);
    }
}