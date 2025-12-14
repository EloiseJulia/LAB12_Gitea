// 文件路径: movie-api/src/main/java/com/movies/model/Rating.java
package com.movies.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Rating {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String userName;
    private Integer stars; // 1-5 星
    private String comment;
    private LocalDateTime createdAt = LocalDateTime.now(); // 默认值设置为当前时间
    
    // 多对一关系：多个评分对应一部电影
    @ManyToOne(fetch = FetchType.LAZY) // 懒加载，只有访问时才加载 Movie
    @JoinColumn(name = "movie_id", nullable = false) // 外键列名
    private Movie movie;

    // 添加一个用于服务的简单构造函数
    public Rating(String userName, Integer stars, String comment, Movie movie) {
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.movie = movie;
    }
}