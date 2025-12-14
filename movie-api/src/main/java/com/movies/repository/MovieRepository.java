// 文件路径: movie-api/src/main/java/com/movies/repository/MovieRepository.java
package com.movies.repository;

import com.movies.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository // 可选，但明确标记为 Spring Bean
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    // Lab 9 要求：自定义查询方法
    // Spring Data JPA 会自动根据方法名生成 SQL 查询
    List<Movie> findByGenre(String genre);
    List<Movie> findByReleaseYear(Integer releaseYear);
}