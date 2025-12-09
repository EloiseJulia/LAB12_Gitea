package com.movies.movies;

import com.movies.movies.model.Movie;
import com.movies.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class MoviesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoviesApplication.class, args);
	}

	/**
	 * Initialize sample data for development environment only.
	 * In production, Flyway migration handles data initialization.
	 */
	@Bean
	@Profile("!prod & !test")
	CommandLineRunner initDatabase(MovieRepository movieRepository) {
		return args -> {
			if (movieRepository.count() == 0) {
				movieRepository.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
				movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
				movieRepository.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
				System.out.println("Sample movies initialized.");
			}
		};
	}
}
