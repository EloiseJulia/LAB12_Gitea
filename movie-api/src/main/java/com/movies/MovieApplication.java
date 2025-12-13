package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class MovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    // 只在非测试环境下初始化数据库
    @Bean
    @Profile("!test")  // 关键：不在test环境下执行
    CommandLineRunner initDatabase(MovieRepository movieRepository) {
        return args -> {
            // 添加测试电影
            movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepository.save(new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama"));
            movieRepository.save(new Movie("Pulp Fiction", "Quentin Tarantino", 1994, "Crime"));
        };
    }
}