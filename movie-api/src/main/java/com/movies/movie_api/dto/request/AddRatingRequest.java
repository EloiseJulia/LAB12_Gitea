package com.movies.movie_api.dto.request;

import jakarta.validation.constraints.*;

public class AddRatingRequest {

    @NotNull
    private Long movieId;

    @NotBlank
    private String userName;

    @Min(1)
    @Max(5)
    private Integer stars;

    private String comment;

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public Integer getStars() { return stars; }
    public void setStars(Integer stars) { this.stars = stars; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
