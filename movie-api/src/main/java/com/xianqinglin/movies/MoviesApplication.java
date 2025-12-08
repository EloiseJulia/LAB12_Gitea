package com.xianqinglin.movies;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import com.xianqinglin.movies.model.Movie;
import com.xianqinglin.movies.repository.MovieRepository;

@SpringBootApplication
public class MoviesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoviesApplication.class, args);
	}

	@Profile("prod")
	@Bean
	CommandLineRunner initDatabase(MovieRepository movieRepo) {
		return args -> {
			// Create and save 3 movies using your Movie constructor
			// Example with constructor: new Movie(title, director, year, genre)
			// Or use setters if you prefer

			movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
			movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
			movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
		};
	}
}
