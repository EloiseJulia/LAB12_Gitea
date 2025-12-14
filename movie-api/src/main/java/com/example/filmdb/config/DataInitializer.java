package com.example.filmdb.config;

import com.example.filmdb.entity.Film;
import com.example.filmdb.repository.FilmRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final FilmRepository filmRepository;

    public DataInitializer(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    @Override
    public void run(String... args) {
        if (filmRepository.count() == 0) {
            filmRepository.save(new Film("The Shawshank Redemption", "Frank Darabont", 1994, "Drama"));
            filmRepository.save(new Film("Pulp Fiction", "Quentin Tarantino", 1994, "Crime"));
            filmRepository.save(new Film("Forrest Gump", "Robert Zemeckis", 1994, "Drama"));
            filmRepository.save(new Film("The Matrix", "Wachowski Sisters", 1999, "Sci-Fi"));
            filmRepository.save(new Film("Parasite", "Bong Joon-ho", 2019, "Thriller"));
        }
    }
}
