package com.movies.movies_api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.movies.movies_api.model.Movie;
import com.movies.movies_api.repository.MovieRepository;
import com.movies.movies_api.repository.UserRepository;
import com.movies.movies_api.model.User;

@SpringBootApplication
public class MoviesApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoviesApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(MovieRepository movieRepo,
			UserRepository userRepo,
			PasswordEncoder encoder) {
		return args -> {
			movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
			movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
			movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));

			// Create regular user
			User user = new User(
					"testuser",
					encoder.encode("password"), // ⚠️ Encode first!
					"user@test.com",
					"USER");
			userRepo.save(user);

			// Create admin user
			User admin = new User(
					"admin",
					encoder.encode("admin123"), // ⚠️ Encode first!
					"admin@test.com",
					"ADMIN");
			userRepo.save(admin);

			System.out.println("✅ Test users created: testuser, admin");
		};
	}

}
