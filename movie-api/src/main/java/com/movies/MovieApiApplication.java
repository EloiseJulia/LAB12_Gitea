package com.movies;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class MovieApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApiApplication.class, args);
    }

    @Bean
    @Profile("!test") // 关键：测试环境不执行初始化数据
    public CommandLineRunner initData(MovieRepository movieRepository, RatingRepository ratingRepository) {
        return args -> {
            // 添加示例电影
            Movie movie1 = new Movie();
            movie1.setTitle("Inception");
            movie1.setYear(2010);
            movie1.setDirector("Christopher Nolan");
            movieRepository.save(movie1);

            Movie movie2 = new Movie();
            movie2.setTitle("The Dark Knight");
            movie2.setYear(2008);
            movie2.setDirector("Christopher Nolan");
            movieRepository.save(movie2);

            // 添加评分
            Rating rating1 = new Rating();
            rating1.setScore(9);
            rating1.setComment("Mind-blowing!");
            rating1.setMovie(movie1);
            ratingRepository.save(rating1);

            Rating rating2 = new Rating();
            rating2.setScore(10);
            rating2.setComment("Best superhero movie ever!");
            rating2.setMovie(movie2);
            ratingRepository.save(rating2);

            System.out.println("Sample data added!");
        };
    }
}
