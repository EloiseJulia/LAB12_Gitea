package com.movies.movie_api;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MovieApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MovieApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(MovieRepository movieRepo) {
		return args -> {
			// Create and save 3 movies for testing
			movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
			movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
			movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));

			System.out.println("Test data initialized successfully!");
		};
	}

}
