package com.student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("=== Pattern Generator ===");
            System.out.println("1. Right-aligned triangle");
            System.out.println("2. Left-aligned triangle");
            System.out.println("3. Pyramid");
            System.out.println("4. Diamond");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            int choice = readInt(scanner);
            if (choice == 5) {
                System.out.println("\nGoodbye!");
                break;
            }

            if (choice < 1 || choice > 5) {
                System.out.println("Invalid choice.\n");
                continue;
            }

            int rows = readRows(scanner);
            System.out.println();
            switch (choice) {
                case 1 -> printRightAlignedTriangle(rows);
                case 2 -> printLeftAlignedTriangle(rows);
                case 3 -> printPyramid(rows);
                case 4 -> printDiamond(rows);
            }
            System.out.println();
        }
        scanner.close();
    }

    private static int readInt(Scanner scanner) {
        String line = scanner.nextLine().trim();
        try { return Integer.parseInt(line); } catch (NumberFormatException e) { return -1; }
    }

    private static int readRows(Scanner scanner) {
        while (true) {
            System.out.print("\nEnter number of rows (1-10): ");
            int rows = readInt(scanner);
            if (rows >= 1 && rows <= 10) return rows;
            System.out.println("Invalid rows. Please enter 1-10.");
        }
    }

    private static void printRightAlignedTriangle(int rows) {
        for (int r = 1; r <= rows; r++) {
            printSpaces(rows - r);
            printAscendingNumbers(r);
            System.out.println();
        }
    }

    private static void printLeftAlignedTriangle(int rows) {
        for (int r = 1; r <= rows; r++) {
            printAscendingNumbers(r);
            System.out.println();
        }
    }

    private static void printPyramid(int rows) {
        for (int r = 1; r <= rows; r++) {
            printSpaces(rows - r);
            printAscendingNumbers(r);
            printDescendingNumbers(r - 1);
            System.out.println();
        }
    }

    private static void printDiamond(int rows) {
        // top including middle
        for (int r = 1; r <= rows; r++) {
            printSpaces(rows - r);
            printAscendingNumbers(r);
            printDescendingNumbers(r - 1);
            System.out.println();
        }
        // bottom
        for (int r = rows - 1; r >= 1; r--) {
            printSpaces(rows - r);
            printAscendingNumbers(r);
            printDescendingNumbers(r - 1);
            System.out.println();
        }
    }

    private static void printSpaces(int count) {
        for (int i = 0; i < count; i++) System.out.print(" ");
    }

    private static void printAscendingNumbers(int upTo) {
        for (int i = 1; i <= upTo; i++) System.out.print(i);
    }

    private static void printDescendingNumbers(int from) {
        for (int i = from; i >= 1; i--) System.out.print(i);
    }
}


