package com.movies.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ratings")
@Getter @Setter
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Integer score;
    
    private String comment;
    
    private String username;
    
    @JsonIgnore 
    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movie movie;

    public Rating() {}
}