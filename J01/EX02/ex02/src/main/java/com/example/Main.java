package com.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int numSubjects;
        while (true) {
            System.out.print("How many subjects? ");
            try {
                numSubjects = Integer.parseInt(scanner.nextLine());
                if (numSubjects > 0) {
                    break;
                } else {
                    System.out.println("Please enter a positive number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
        System.out.println();
        int[] grades = new int[numSubjects];
        for (int i = 0; i < numSubjects; i++) {
            while (true) {
                System.out.printf("Enter grade for subject %d: ", i + 1);
                try {
                    int grade = Integer.parseInt(scanner.nextLine());
                    if (grade >= 0 && grade <= 100) {
                        grades[i] = grade;
                        break;
                    } else {
                        System.out.println("Invalid grade! Must be between 0 and 100.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number.");
                }
            }
        }

        int highest = grades[0];
        int lowest = grades[0];
        int sum = 0;
        int passing = 0;
        int failing = 0;

        for (int grade : grades) {
            sum += grade;
            if (grade > highest)
                highest = grade;
            if (grade < lowest)
                lowest = grade;
            if (grade >= 60)
                passing++;
            else
                failing++;
        }

        double average = (double) sum / numSubjects;
        String status = average >= 60 ? "PASS" : "FAIL";

        System.out.println("\n=== Grade Statistics ===");
        System.out.print("All grades: ");
        for (int i = 0; i < grades.length; i++) {
            System.out.print(grades[i]);
            if (i < grades.length - 1)
                System.out.print(", ");
        }
        System.out.println("\n");

        System.out.println("Highest grade: " + highest);
        System.out.println("Lowest grade: " + lowest);
        System.out.printf("Average grade: %.2f\n\n", average);

        System.out.println("Passing grades (>= 60): " + passing);
        System.out.println("Failing grades (< 60): " + failing + "\n");

        System.out.println("Overall Status: " + status);

        scanner.close();
    }
}