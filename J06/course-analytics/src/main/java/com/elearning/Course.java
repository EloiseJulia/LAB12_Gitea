package com.elearning;

public class Course {
    private String courseId;
    private String title;
    private String category;
    private int duration;
    private String difficulty;

    public Course(String courseId, String title, String category, int duration, String difficulty) {
        this.courseId = courseId;
        this.title = title;
        this.category = category;
        this.duration = duration;
        this.difficulty = difficulty;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getDuration() {
        return duration;
    }

    public String getDifficulty() {
        return difficulty;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %d hours - %s",
                courseId, title, category, duration, difficulty);
    }
}
