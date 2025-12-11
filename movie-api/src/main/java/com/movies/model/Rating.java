package com.movies.model;

import javax.persistence.*;
import javax.validation.constraints.*;

@Entity
@Table(name = "ratings")
public class Rating {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;
    
    @NotBlank(message = "Reviewer name is required")
    @Size(min = 1, max = 100, message = "Reviewer name must be between 1 and 100 characters")
    @Column(name = "reviewer_name", nullable = false)
    private String reviewerName;
    
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 10, message = "Rating must be at most 10")
    @Column(nullable = false)
    private Integer score;
    
    @Size(max = 500, message = "Comment cannot exceed 500 characters")
    private String comment;

    public Rating() {}
    
    public Rating(Movie movie, String reviewerName, Integer score, String comment) {
        this.movie = movie;
        this.reviewerName = reviewerName;
        this.score = score;
        this.comment = comment;
    }
    
    // Getters and Setters
    public Long getId() { 
        return id; 
        }
    public void setId(Long id) { 
        this.id = id; 
        }
    
    public Movie getMovie() { 
        return movie; 
        }
    public void setMovie(Movie movie) { 
        this.movie = movie; 
        }
    
    public String getReviewerName() { 
        return reviewerName; 
        }
    public void setReviewerName(String reviewerName) { 
        this.reviewerName = reviewerName; 
        }
    
    public Integer getScore() { 
        return score; 
    }
    public void setScore(Integer score) { 
        this.score = score; 
        }
    
    public String getComment() { 
        return comment; 
        }
    public void setComment(String comment) { 
        this.comment = comment; 
        }
}