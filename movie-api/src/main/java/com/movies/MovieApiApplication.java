package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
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
			if (movieRepo.count() == 0) {
				movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
				movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
				movieRepo.save(new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama"));
			}
		};
	}
}
