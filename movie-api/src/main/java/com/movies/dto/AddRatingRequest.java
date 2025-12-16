package com.movies.dto;

import javax.validation.constraints.*;

public class AddRatingRequest {

    @NotNull(message = "电影ID不能为空")
    private Long movieId;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 50, message = "用户名长度必须在2-50个字符之间")
    private String userName;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分必须至少为1星")
    @Max(value = 5, message = "评分最多为5星")
    private Integer stars;

    @Size(max = 500, message = "评论不能超过500个字符")
    private String comment;

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getStars() {
        return stars;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}