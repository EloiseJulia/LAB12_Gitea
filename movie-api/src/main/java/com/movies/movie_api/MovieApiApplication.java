package com.movies.movie_api;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Role;
import com.movies.movie_api.model.User;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@SpringBootApplication
public class MovieApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MovieApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(MovieRepository movieRepo, UserRepository userRepo, PasswordEncoder passwordEncoder) {
		return args -> {
			// Create movies
			if (movieRepo.count() == 0) {
				movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance", "https://m.media-amazon.com/images/M/MV5BNDg4NjkyNzYyNl5BMl5BanBnXkFtZTgwMDY3MzcwNjE@._V1_FMjpg_UX1000_.jpg"));
				movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", "https://m.media-amazon.com/images/M/MV5BMjAxMzY3NjcxNF5BMl5BanBnXkFtZTcwNTI5OTM0Mw@@._V1_FMjpg_UX1000_.jpg"));
				movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama", "https://m.media-amazon.com/images/M/MV5BM2MyNjYxNmUtYTAwNi00MTYxLWJmNWYtYzZlODY3ZTk3OTFlXkEyXkFqcGdeQXVyNzkwMjQ5NzM@._V1_FMjpg_UX1000_.jpg"));
			}

			// Create a test user only if it doesn't exist
			if (userRepo.findByUsername("user").isEmpty()) {
				User user = new User();
				user.setUsername("user");
				user.setPassword(passwordEncoder.encode("password"));
				user.setRoles(List.of(Role.USER));
				userRepo.save(user);
			}
		};
	}
}