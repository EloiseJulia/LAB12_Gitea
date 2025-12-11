package com.student.movies.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long movieId;
    private String userName;
    private int stars;
    private String comment;

    private LocalDateTime createdAt = LocalDateTime.now();
}
