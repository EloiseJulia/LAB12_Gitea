package com.student.movies;

import com.student.movies.model.Movie;
import com.student.movies.repository.MovieRepository;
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
	CommandLineRunner init(MovieRepository movieRepo) {
		return args -> {
			if (movieRepo.count() == 0) {
				movieRepo.save(new Movie(
						"Amelie",
						"A lovely romantic comedy",
						2001,
						"Jean-Pierre Jeunet",
						"Romance"));
				movieRepo.save(new Movie(
						"Inception",
						"A mind-bending sci-fi thriller",
						2010,
						"Christopher Nolan",
						"Sci-Fi"));
				movieRepo.save(new Movie(
						"The Godfather",
						"A mafia family crime classic",
						1972,
						"Francis Ford Coppola",
						"Drama"));
			}
		};
	}
}
