package com.movies;

import com.movies.model.Movie;
import com.movies.model.User;
import com.movies.repository.MovieRepository;
import com.movies.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class MovieApplication {

	public static void main(String[] args) {
		SpringApplication.run(MovieApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(MovieRepository movieRepo) {
		return args -> {
			// Only insert if database is empty to avoid duplicates
			if (movieRepo.count() == 0) {
				movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
				movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
				movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
				System.out.println("Initialized sample movie data.");
			}
		};
	}

	@Bean
	CommandLineRunner initData(UserRepository userRepo, PasswordEncoder encoder) {
		return args -> {
			// Only insert if no users exist to avoid duplicate key errors
			if (userRepo.count() == 0) {
				User user = new User("testuser", encoder.encode("password"), "user@test.com", "USER");
				userRepo.save(user);

				User admin = new User("admin", encoder.encode("admin123"), "admin@test.com", "ADMIN");
				userRepo.save(admin);
				System.out.println("Initialized sample user data.");
			}
		};
	}

}
