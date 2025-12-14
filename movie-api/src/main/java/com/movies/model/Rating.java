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
