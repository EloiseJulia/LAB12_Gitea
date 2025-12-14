package com.movies;

import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.time.LocalDateTime;

@SpringBootApplication
public class MovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepository, RatingRepository ratingRepository) {
        return args -> {
            Movie amelie = movieRepository.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            Movie inception = movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            Movie godfather = movieRepository.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
            Movie pulpFiction = movieRepository.save(new Movie("Pulp Fiction", "Quentin Tarantino", 1994, "Crime"));
            Movie matrix = movieRepository.save(new Movie("The Matrix", "The Wachowskis", 1999, "Sci-Fi"));
            Movie forrestGump = movieRepository.save(new Movie("Forrest Gump", "Robert Zemeckis", 1994, "Drama"));
            Movie titanic = movieRepository.save(new Movie("Titanic", "James Cameron", 1997, "Romance"));

            // 添加预置评分
            ratingRepository.save(new Rating(amelie, "Alice", 5, "Beautiful romantic film!", LocalDateTime.now()));
            ratingRepository.save(new Rating(amelie, "Bob", 4, "Great cinematography", LocalDateTime.now()));
            
            ratingRepository.save(new Rating(inception, "Charlie", 5, "Mind-bending masterpiece", LocalDateTime.now()));
            ratingRepository.save(new Rating(inception, "David", 4, "Complex but amazing", LocalDateTime.now()));
            
            ratingRepository.save(new Rating(godfather, "Eve", 5, "Classic crime drama", LocalDateTime.now()));
            
            ratingRepository.save(new Rating(pulpFiction, "Frank", 5, "Tarantino's best work", LocalDateTime.now()));
            ratingRepository.save(new Rating(pulpFiction, "Grace", 4, "Unique storytelling", LocalDateTime.now()));
            
            ratingRepository.save(new Rating(matrix, "Henry", 5, "Revolutionary sci-fi", LocalDateTime.now()));
        };
    }
}
