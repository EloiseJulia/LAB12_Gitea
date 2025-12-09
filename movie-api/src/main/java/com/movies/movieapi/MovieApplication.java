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

    // 合并所有初始化逻辑到一个 CommandLineRunner Bean 中
    @Bean
    CommandLineRunner initDatabase(MovieRepository movieRepo,
            UserRepository userRepo,
            PasswordEncoder encoder) {
        return args -> {
            // 1. 初始化电影数据
            movieRepo.save(new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"));
            movieRepo.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
            movieRepo.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));

            // 2. 创建普通用户
            User user = new User(
                    "testuser",
                    encoder.encode("password"), // 正确使用 BCrypt 加密密码
                    "user@test.com",
                    "USER");
            userRepo.save(user);

            // 3. 创建管理员用户
            User admin = new User(
                    "admin",
                    encoder.encode("admin123"), // 正确使用 BCrypt 加密密码
                    "admin@test.com",
                    "ADMIN");
            userRepo.save(admin);

            System.out.println("✅ 测试数据初始化完成：3部电影，2个用户（testuser, admin）");
        };
    }

}