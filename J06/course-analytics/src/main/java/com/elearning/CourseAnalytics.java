package com.elearning;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.IntSummaryStatistics;
import java.util.Comparator;

public class CourseAnalytics {
    public static void main(String[] args) {
        List<Course> courses = Arrays.asList(
                new Course("CS101", "Introduction to Java", "Programming", 40, "Beginner"),
                new Course("CS201", "Advanced Java Streams", "Programming", 30, "Advanced"),
                new Course("DS101", "Data Science Fundamentals", "Data Science", 50, "Beginner"),
                new Course("DS201", "Machine Learning", "Data Science", 60, "Advanced"),
                new Course("DES101", "UI/UX Design Basics", "Design", 25, "Beginner"),
                new Course("DES201", "Advanced Figma", "Design", 35, "Intermediate"));

        List<Student> students = Arrays.asList(
                new Student("S001", "Sophie Martin", 22, "Paris"),
                new Student("S002", "Lucas Dubois", 25, "Lyon"),
                new Student("S003", "Emma Bernard", 21, "Marseille"),
                new Student("S004", "Louis Petit", 28, "Paris"),
                new Student("S005", "Chloé Laurent", 23, "Toulouse"),
                new Student("S006", "Hugo Moreau", 26, "Paris"),
                new Student("S007", "Léa Simon", 24, "Nice"),
                new Student("S008", "Nathan Leroy", 22, "Lyon"));

        List<Enrollment> enrollments = Arrays.asList(
                new Enrollment(students.get(0), courses.get(0), 100, 85.5),
                new Enrollment(students.get(0), courses.get(4), 100, 92.0),
                new Enrollment(students.get(1), courses.get(0), 75, 65.0),
                new Enrollment(students.get(1), courses.get(1), 100, 78.5),
                new Enrollment(students.get(2), courses.get(2), 100, 88.0),
                new Enrollment(students.get(2), courses.get(3), 60, 55.0),
                new Enrollment(students.get(3), courses.get(0), 100, 90.0),
                new Enrollment(students.get(3), courses.get(2), 100, 82.5),
                new Enrollment(students.get(4), courses.get(4), 100, 95.0),
                new Enrollment(students.get(4), courses.get(5), 80, 70.0),
                new Enrollment(students.get(5), courses.get(1), 100, 88.5),
                new Enrollment(students.get(5), courses.get(3), 45, 40.0),
                new Enrollment(students.get(6), courses.get(0), 100, 75.5),
                new Enrollment(students.get(6), courses.get(4), 90, 80.0),
                new Enrollment(students.get(7), courses.get(2), 100, 91.0));

        System.out.println("=== TOP 5 STUDENTS BY AVERAGE SCORE ===");
        Map<String, Double> studentAverages = enrollments.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getStudent().getName(),
                        Collectors.averagingDouble(Enrollment::getScore)));

        studentAverages.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> System.out.printf("%s: %.2f%n", entry.getKey(), entry.getValue()));
        System.out.println();

        System.out.println("=== MOST POPULAR COURSES (By Enrollment Count) ===");
        Map<String, Long> coursePopularity = enrollments.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCourse().getTitle(),
                        Collectors.counting()));

        coursePopularity.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> System.out.printf("%s: %d enrollments%n", entry.getKey(), entry.getValue()));
        System.out.println();

        System.out.println("=== COMPLETION RATE BY CATEGORY ===");
        Map<String, List<Enrollment>> enrollmentsByCategory = enrollments.stream()
                .collect(Collectors.groupingBy(e -> e.getCourse().getCategory()));

        enrollmentsByCategory.forEach((category, categoryEnrollments) -> {
            long total = categoryEnrollments.size();
            long completed = categoryEnrollments.stream()
                    .filter(Enrollment::isCompleted)
                    .count();
            double completionRate = (double) completed / total * 100;
            System.out.printf("%s: %.1f%%%n", category, completionRate);
        });
        System.out.println();

        System.out.println("=== PARIS STUDENTS IN PROGRAMMING COURSES ===");
        enrollments.stream()
                .filter(e -> e.getStudent().getCity().equals("Paris"))
                .filter(e -> e.getCourse().getCategory().equals("Programming"))
                .filter(Enrollment::isCompleted)
                .map(e -> e.getStudent().getName())
                .distinct()
                .sorted()
                .forEach(System.out::println);
        System.out.println();

        System.out.println("=== FAILED ADVANCED COURSES ===");
        enrollments.stream()
                .filter(e -> e.getCourse().getDifficulty().equals("Advanced"))
                .filter(e -> !e.isPassed())
                .sorted(Comparator.comparingDouble(Enrollment::getScore))
                .forEach(e -> System.out.printf("%s failed %s with %.1f%n",
                        e.getStudent().getName(), e.getCourse().getTitle(), e.getScore()));
        System.out.println();

        System.out.println("=== AVERAGE COURSE DURATION BY DIFFICULTY ===");
        Map<String, Double> avgDurationByDifficulty = courses.stream()
                .collect(Collectors.groupingBy(
                        Course::getDifficulty,
                        Collectors.averagingInt(Course::getDuration)));

        avgDurationByDifficulty
                .forEach((difficulty, avgDuration) -> System.out.printf("%s: %.1f hours%n", difficulty, avgDuration));
        System.out.println();

        System.out.println("=== STUDENTS WITH 2+ COMPLETED COURSES ===");
        Map<String, Long> completedCoursesByStudent = enrollments.stream()
                .filter(Enrollment::isCompleted)
                .collect(Collectors.groupingBy(
                        e -> e.getStudent().getName(),
                        Collectors.counting()));

        completedCoursesByStudent.entrySet().stream()
                .filter(entry -> entry.getValue() >= 2)
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> System.out.printf("%s: %d completed courses%n", entry.getKey(), entry.getValue()));
        System.out.println();

        System.out.println("=== BEGINNER COURSE RECOMMENDATIONS (< 35 hours) ===");
        courses.stream()
                .filter(c -> c.getDifficulty().equals("Beginner"))
                .filter(c -> c.getDuration() < 35)
                .filter(c -> enrollments.stream()
                        .anyMatch(e -> e.getCourse().equals(c) && e.isCompleted() && e.getScore() >= 80))
                .sorted(Comparator.comparingInt(Course::getDuration))
                .forEach(c -> System.out.printf("%s (%s) - %d hours%n",
                        c.getTitle(), c.getCategory(), c.getDuration()));
        System.out.println();

        System.out.println("=== STUDENT AGE STATISTICS ===");
        IntSummaryStatistics ageStats = students.stream()
                .mapToInt(Student::getAge)
                .summaryStatistics();

        System.out.printf("Youngest student: %d years old%n", ageStats.getMin());
        System.out.printf("Oldest student: %d years old%n", ageStats.getMax());
        System.out.printf("Average age: %.1f years old%n", ageStats.getAverage());
        System.out.println();

        System.out.println("=== SCORE DISTRIBUTION ===");
        long range0_59 = enrollments.stream().filter(e -> e.getScore() < 60).count();
        long range60_74 = enrollments.stream().filter(e -> e.getScore() >= 60 && e.getScore() < 75).count();
        long range75_89 = enrollments.stream().filter(e -> e.getScore() >= 75 && e.getScore() < 90).count();
        long range90_100 = enrollments.stream().filter(e -> e.getScore() >= 90).count();

        System.out.printf("0-59: %d enrollments%n", range0_59);
        System.out.printf("60-74: %d enrollments%n", range60_74);
        System.out.printf("75-89: %d enrollments%n", range75_89);
        System.out.printf("90-100: %d enrollments%n", range90_100);
    }
}