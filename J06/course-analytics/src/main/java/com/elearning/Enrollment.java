package com.elearning;

public class Enrollment {
    private Student student;
    private Course course;
    private int completionPercentage;
    private double score;

    public Enrollment(Student student, Course course, int completionPercentage, double score) {
        this.student = student;
        this.course = course;
        this.completionPercentage = completionPercentage;
        this.score = score;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public double getScore() {
        return score;
    }

    public boolean isCompleted() {
        return completionPercentage == 100;
    }

    public boolean isPassed() {
        return score >= 60.0;
    }

    @Override
    public String toString() {
        return String.format("%s enrolled in %s - %.1f%% (%d%% complete)",
                student.getName(), course.getTitle(), score, completionPercentage);
    }
}
