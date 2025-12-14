#!/bin/bash

# 获取学号参数
STUDENT_ID=$1

if [ -z "$STUDENT_ID" ]; then
  echo "❌ 错误: 请在运行脚本时加上你的学号！"
  echo "用法: bash install.sh 2023xxxxxx"
  exit 1
fi

echo "🚀 开始为学号 $STUDENT_ID 构建项目..."

# 创建目录结构
mkdir -p movie-api/src/main/java/com/movies/controller
mkdir -p movie-api/src/main/java/com/movies/service
mkdir -p movie-api/src/main/java/com/movies/repository
mkdir -p movie-api/src/main/java/com/movies/model
mkdir -p movie-api/src/main/java/com/movies/dto
mkdir -p movie-api/src/main/java/com/movies/exception
mkdir -p movie-api/src/test/java/com/movies/service
mkdir -p movie-api/src/test/java/com/movies/controller
mkdir -p movie-api/src/main/resources
mkdir -p .gitea/workflows

cd movie-api

# 1. 创建 pom.xml
cat << 'EOF' > pom.xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.1.5</version>
        <relativePath/>
    </parent>
    <groupId>com.movies</groupId>
    <artifactId>movie-api</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>movie-api</name>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
EOF

# 2. 创建 Java 代码
# Main
cat << 'EOF' > src/main/java/com/movies/MovieApplication.java
package com.movies;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class MovieApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }
}
EOF

# Model
cat << 'EOF' > src/main/java/com/movies/model/Movie.java
package com.movies.model;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    private List<Rating> ratings = new ArrayList<>();
    public Movie(String title, String director, Integer releaseYear, String genre) {
        this.title = title; this.director = director; this.releaseYear = releaseYear; this.genre = genre;
    }
}
EOF

cat << 'EOF' > src/main/java/com/movies/model/Rating.java
package com.movies.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Rating {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "movie_id")
    private Movie movie;
    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;
}
EOF

# Repository
cat << 'EOF' > src/main/java/com/movies/repository/MovieRepository.java
package com.movies.repository;
import com.movies.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MovieRepository extends JpaRepository<Movie, Long> {}
EOF

cat << 'EOF' > src/main/java/com/movies/repository/RatingRepository.java
package com.movies.repository;
import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByMovieId(Long movieId);
}
EOF

# DTO
cat << 'EOF' > src/main/java/com/movies/dto/MovieResponse.java
package com.movies.dto;
import lombok.Data;
@Data
public class MovieResponse {
    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    private Double averageRating;
}
EOF

cat << 'EOF' > src/main/java/com/movies/dto/AddRatingRequest.java
package com.movies.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class AddRatingRequest {
    @NotNull private Long movieId;
    @NotBlank private String userName;
    @Min(1) @Max(5) private Integer stars;
    private String comment;
}
EOF

# Service
cat << 'EOF' > src/main/java/com/movies/service/MovieService.java
package com.movies.service;
import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class MovieService {
    private final MovieRepository movieRepository;
    public MovieService(MovieRepository movieRepository) { this.movieRepository = movieRepository; }
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie not found"));
        return mapToResponse(movie);
    }
    private MovieResponse mapToResponse(Movie movie) {
        MovieResponse res = new MovieResponse();
        res.setId(movie.getId()); res.setTitle(movie.getTitle());
        res.setDirector(movie.getDirector()); res.setReleaseYear(movie.getReleaseYear()); res.setGenre(movie.getGenre());
        if (movie.getRatings().isEmpty()) { res.setAverageRating(0.0); }
        else { res.setAverageRating(movie.getRatings().stream().mapToInt(Rating::getStars).average().orElse(0.0)); }
        return res;
    }
}
EOF

cat << 'EOF' > src/main/java/com/movies/service/RatingService.java
package com.movies.service;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository; this.movieRepository = movieRepository;
    }
    public void addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        Rating rating = new Rating();
        rating.setMovie(movie); rating.setUserName(request.getUserName());
        rating.setStars(request.getStars()); rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating);
    }
}
EOF

# Controller
cat << 'EOF' > src/main/java/com/movies/controller/MovieController.java
package com.movies.controller;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api")
public class MovieController {
    private final MovieService movieService;
    private final RatingService ratingService;
    public MovieController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService; this.ratingService = ratingService;
    }
    @GetMapping("/movies")
    public List<MovieResponse> getAllMovies() { return movieService.getAllMovies(); }
    @GetMapping("/movies/{id}")
    public ResponseEntity<MovieResponse> getMovie(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
    @PostMapping("/ratings")
    public ResponseEntity<Void> addRating(@Valid @RequestBody AddRatingRequest request) {
        ratingService.addRating(request);
        return ResponseEntity.ok().build();
    }
}
EOF

# Exception
cat << 'EOF' > src/main/java/com/movies/exception/GlobalExceptionHandler.java
package com.movies.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntime(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
EOF

# Properties
cat << 'EOF' > src/main/resources/application.properties
spring.datasource.url=jdbc:h2:mem:moviedb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
EOF

cat << 'EOF' > src/main/resources/application-prod.properties
spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
EOF

# Tests
cat << 'EOF' > src/test/java/com/movies/service/MovieServiceTest.java
package com.movies.service;
import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {
    @Mock MovieRepository movieRepository;
    @InjectMocks MovieService movieService;
    @Test
    void getAllMovies_ShouldReturnList() {
        when(movieRepository.findAll()).thenReturn(List.of(new Movie("Inception", "Nolan", 2010, "Sci-Fi")));
        List<MovieResponse> result = movieService.getAllMovies();
        assertEquals(1, result.size());
    }
    @Test
    void getMovieById_ShouldReturnMovie() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi"); movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        MovieResponse result = movieService.getMovieById(1L);
        assertEquals("Inception", result.getTitle());
    }
}
EOF

cat << 'EOF' > src/test/java/com/movies/controller/MovieControllerTest.java
package com.movies.controller;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(MovieController.class)
class MovieControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean MovieService movieService;
    @MockBean RatingService ratingService;
    @Test
    void getAllMovies_ShouldReturnJson() throws Exception {
        MovieResponse m = new MovieResponse(); m.setTitle("Test Movie");
        given(movieService.getAllMovies()).willReturn(List.of(m));
        mockMvc.perform(get("/api/movies")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }
}
EOF

# Docker
cat << 'EOF' > Dockerfile
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
EOF

cat << 'EOF' > docker-compose.yml
version: '3.8'
services:
  app:
    build: .
    ports: ["8080:8080"]
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=moviedb
      - DB_USER=${DB_USER}
      - DB_PASSWORD=${DB_PASSWORD}
    depends_on: [db]
  db:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=moviedb
      - POSTGRES_USER=${DB_USER}
      - POSTGRES_PASSWORD=${DB_PASSWORD}
    volumes: [postgres_data:/var/lib/postgresql/data]
volumes: { postgres_data: }
EOF

cat << 'EOF' > .env.example
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=postgres
DB_PASSWORD=secret
EOF

cat << 'EOF' > .env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=postgres
DB_PASSWORD=mysecretpassword
EOF

cat << 'EOF' > .gitignore
target/
.mvn/
mvnw
mvnw.cmd
.idea
*.iml
.env
EOF

# Workflow - 使用变量自动命名
cat << EOF > ../.gitea/workflows/${STUDENT_ID}.yaml
name: Movie API Pipeline
on: [push]
jobs:
  build:
    runs-on: self-hosted
    steps:
      - name: Checkout
        run: |
          git clone --depth 1 --branch \${{ gitea.ref_name }} \${{ gitea.server_url }}/\${{ gitea.repository }}.git .
      - name: Compile
        run: cd movie-api && mvn compile
  test:
    runs-on: self-hosted
    needs: build
    steps:
      - name: Checkout
        run: |
          git clone --depth 1 --branch \${{ gitea.ref_name }} \${{ gitea.server_url }}/\${{ gitea.repository }}.git .
      - name: Test
        run: cd movie-api && mvn test
  package:
    runs-on: self-hosted
    needs: test
    steps:
      - name: Checkout
        run: |
          git clone --depth 1 --branch \${{ gitea.ref_name }} \${{ gitea.server_url }}/\${{ gitea.repository }}.git .
      - name: Build Docker
        run: cd movie-api && docker build -t movie-api:\${{ gitea.sha }} .
EOF

# 创建 README
cat << 'EOF' > README.md
# Movie API Final Exam
Student ID: See branch name
## Commands
- Test: mvn test
- Run: docker compose up --build
EOF


echo "✅ 所有文件创建完毕！Workflow 文件名为: .gitea/workflows/${STUDENT_ID}.yaml"
