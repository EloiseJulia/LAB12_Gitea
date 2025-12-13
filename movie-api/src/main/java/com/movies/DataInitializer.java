// 文件路径: movie-api/src/main/java/com/movies/DataInitializer.java
package com.movies;

import com.movies.service.MovieService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component // 标记为 Spring 组件
public class DataInitializer implements CommandLineRunner {

    private final MovieService movieService;

    public DataInitializer(MovieService movieService) {
        this.movieService = movieService;
    }

    // 应用程序启动后自动运行
    @Override
    public void run(String... args) throws Exception {
        System.out.println("Initializing sample data...");
        movieService.initializeData();
        System.out.println("Sample data initialized successfully.");
    }
}