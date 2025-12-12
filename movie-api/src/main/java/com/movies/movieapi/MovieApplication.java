package com.movies.movieapi;

import com.movies.movieapi.model.Movie;
import com.movies.movieapi.model.User;
import com.movies.movieapi.repository.MovieRepository;
import com.movies.movieapi.repository.UserRepository;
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

    // Seed sample data via CommandLineRunner
    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepo,
            UserRepository userRepo,
            PasswordEncoder encoder) {
        return args -> {
            // Seed movies
            movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));

            // Seed regular user
            User user = new User(
                    "testuser",
                    encoder.encode("password"), // store password with BCrypt
                    "user@test.com",
                    "USER");
            userRepo.save(user);

            // Seed admin user
            User admin = new User(
                    "admin",
                    encoder.encode("admin123"), // store password with BCrypt
                    "admin@test.com",
                    "ADMIN");
            userRepo.save(admin);

            System.out.println("Seeded sample data: 3 movies, users testuser/admin");
        };
    }

}
