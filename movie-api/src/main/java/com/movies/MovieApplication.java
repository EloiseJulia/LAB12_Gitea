package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootApplication
public class MovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    @Bean
    @Transactional   // 保证在事务内执行
    CommandLineRunner initDatabase(MovieRepository repo) {
        return args -> {
            if (repo.count() == 0) {          // 避免重复插入
                repo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
                repo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
                repo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
                repo.save(new Movie("Parasite", "Bong Joon-ho", 2019, "Thriller"));
                repo.save(new Movie("Spirited Away", "Hayao Miyazaki", 2001, "Animation"));
            }
        };
    }
}