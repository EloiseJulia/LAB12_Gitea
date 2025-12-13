// 文件路径: movie-api/src/main/java/com/movies/model/Movie.java
package com.movies.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Entity // 标记为 JPA 实体
@Data // Lombok: 生成 Getter/Setter/toString/equals/hashCode
@NoArgsConstructor // JPA 需要无参构造函数
public class Movie {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;

    // 一对多关系：一部电影可以有多个评分
    // mappedBy 指向 Rating 实体中的 movie 字段
    // CascadeType.ALL 表示对 Movie 的操作会级联到 Rating
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();

    // 构造函数 (用于测试数据和创建新电影)
    public Movie(String title, String director, Integer releaseYear, String genre) {
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
    }
}