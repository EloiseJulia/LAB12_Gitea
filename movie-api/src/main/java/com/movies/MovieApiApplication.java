package com.movies;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MovieApiApplication { // 类名可能跟我不一样，保持你的原样即可

	public static void main(String[] args) {
		SpringApplication.run(MovieApiApplication.class, args);
	}

	// --- 新增的代码 ---
	// 这个 Bean 会在 Spring Boot 启动完成后自动执行
	@Bean
	public CommandLineRunner initData(MovieRepository movieRepository) {
		return args -> {
			// 只有当数据库为空时才添加，防止重启重复添加 (虽然 create-drop 模式每次都会清空)
			if (movieRepository.count() == 0) {
				movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
				movieRepository.save(new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama"));
				movieRepository.save(new Movie("Toy Story", "John Lasseter", 1995, "Animation"));
				System.out.println("✅ Test data initialized!");
			}
		};
	}
}