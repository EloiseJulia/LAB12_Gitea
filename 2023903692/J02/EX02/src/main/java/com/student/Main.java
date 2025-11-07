package com.student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("How many subjects? ");
        int numSubjects = readPositiveInt(scanner);

        int[] grades = new int[numSubjects];
        for (int i = 0; i < numSubjects; i++) {
            grades[i] = readGrade(scanner, i + 1);
        }

        int highest = Integer.MIN_VALUE;
        int lowest = Integer.MAX_VALUE;
        int sum = 0;
        int passCount = 0;
        int failCount = 0;

        for (int grade : grades) {
            if (grade > highest) highest = grade;
            if (grade < lowest) lowest = grade;
            sum += grade;
            if (grade >= 60) passCount++; else failCount++;
        }

        double average = (double) sum / grades.length;
        String status = average >= 60.0 ? "PASS" : "FAIL";

        System.out.println("\n=== Grade Statistics ===");
        System.out.println("All grades: " + joinGrades(grades));
        System.out.println();
        System.out.println("Highest grade: " + highest);
        System.out.println("Lowest grade: " + lowest);
        System.out.println("Average grade: " + String.format("%.2f", average));
        System.out.println();
        System.out.println("Passing grades (>= 60): " + passCount);
        System.out.println("Failing grades (< 60): " + failCount);
        System.out.println();
        System.out.println("Overall Status: " + status);

        scanner.close();
    }

    private static int readPositiveInt(Scanner scanner) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) return value;
            } catch (NumberFormatException ignored) {
            }
            System.out.print("Invalid number! Please enter a positive integer: ");
        }
    }

    private static int readGrade(Scanner scanner, int subjectIndex) {
        while (true) {
            System.out.print("Enter grade for subject " + subjectIndex + ": ");
            String line = scanner.nextLine().trim();
            try {
                int grade = Integer.parseInt(line);
                if (grade >= 0 && grade <= 100) return grade;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid grade! Must be between 0 and 100.");
        }
    }

    private static String joinGrades(int[] grades) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < grades.length; i++) {
            builder.append(grades[i]);
            if (i < grades.length - 1) builder.append(", ");
        }
        return builder.toString();
    }
}

