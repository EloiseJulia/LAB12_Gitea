package com.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("=== Pattern Generator ===");
            System.out.println("1. Right-aligned triangle");
            System.out.println("2. Left-aligned triangle");
            System.out.println("3. Pyramid");
            System.out.println("4. Diamond");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            int choice, numRows;
            choice = scanner.nextInt();

            if (1 <= choice && choice <= 4) {
                numRows = getValidRows(scanner);
            } else {
                numRows = 0;
            }

            System.out.println();
            switch (choice) {
                case 1:
                    printRightAlignedTriangle(numRows);
                    break;
                case 2:
                    printLeftAlignedTriangle(numRows);
                    break;
                case 3:
                    printPyramid(numRows);
                    break;
                case 4:
                    printDiamond(numRows);
                    break;
                case 5:
                    System.out.println("\nGoodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please enter 1-5.\n");
                    break;
            }
            System.out.println();
        }
        scanner.close();
    }

    private static int getValidRows(Scanner scanner) {
        while (true) {
            System.out.print("\nEnter number of rows (1-10): ");
            int rows = scanner.nextInt();
            if (rows >= 1 && rows <= 10) {
                return rows;
            } else {
                System.out.println("Please enter a number between 1 and 10.");
            }
        }
    }

    private static void printRightAlignedTriangle(int rows) {
        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= rows - i; j++) {
                System.out.print(" ");
            }
            for (int k = 1; k <= i; k++) {
                System.out.print(k);
            }
            System.out.println();
        }
    }

    private static void printLeftAlignedTriangle(int rows) {
        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= i; j++) {
                System.out.print(j);
            }
            System.out.println();
        }
    }

    private static void printPyramid(int rows) {
        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= rows - i; j++) {
                System.out.print(" ");
            }
            for (int k = 1; k <= i; k++) {
                System.out.print(k);
            }
            for (int l = i - 1; l >= 1; l--) {
                System.out.print(l);
            }
            System.out.println();
        }
    }

    private static void printDiamond(int rows) {
        printPyramid(rows);
        for (int i = rows - 1; i >= 1; i--) {
            for (int j = 1; j <= rows - i; j++) {
                System.out.print(" ");
            }
            for (int k = 1; k <= i; k++) {
                System.out.print(k);
            }
            for (int l = i - 1; l >= 1; l--) {
                System.out.print(l);
            }
            System.out.println();
        }
    }
}