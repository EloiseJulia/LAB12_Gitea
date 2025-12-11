package com.movies.model;

import javax.persistence.*;
import javax.validation.constraints.*;

@Entity
@Table(name = "movies")
public class Movie {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    @Column(nullable = false)
    private String title;
    
    @NotBlank(message = "Director is required")
    @Size(min = 1, max = 100, message = "Director name must be between 1 and 100 characters")
    @Column(nullable = false)
    private String director;
    
    @Min(value = 1888, message = "Year must be 1888 or later")
    @Max(value = 2100, message = "Year must be 2100 or earlier")
    @Column(nullable = false)
    private Integer releaseYear;
    
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<Rating> ratings = new java.util.ArrayList<>();
    
    public Movie() {}
    
    public Movie(String title, String director, Integer releaseYear) {
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
    }
    
    // Getters and Setters
    public Long getId() { 
        return id; 
        }
    public void setId(Long id) { 
        this.id = id; 
        }
    
    public String getTitle() { 
        return title; 
        }
    public void setTitle(String title) { 
        this.title = title; 
        }
    
    public String getDirector() { 
        return director; 
        }
    public void setDirector(String director) { 
        this.director = director; 
        }
    
    public Integer getReleaseYear() { 
        return releaseYear; 
        }
    public void setReleaseYear(Integer releaseYear) { 
        this.releaseYear = releaseYear; 
        }
    
    public java.util.List<Rating> getRatings() { 
        return ratings; 
        }
    public void setRatings(java.util.List<Rating> ratings) { 
        this.ratings = ratings; 
        }
}