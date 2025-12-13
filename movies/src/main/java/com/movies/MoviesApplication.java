package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MoviesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoviesApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(MovieRepository movieRepo) {
		return args -> {
			seedOnce(movieRepo, new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
			seedOnce(movieRepo, new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
			seedOnce(movieRepo, new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
		};
	}

	private void seedOnce(MovieRepository movieRepo, Movie movie) {
		boolean exists = movieRepo.existsByTitleAndDirectorAndReleaseYear(
				movie.getTitle(), movie.getDirector(), movie.getReleaseYear());
		if (!exists) {
			movieRepo.save(movie);
		}
	}

}
