package com.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("=== Temperature Converter ===");
            System.out.println("1. Celsius to Fahrenheit");
            System.out.println("2. Fahrenheit to Celsius");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.\n");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("\nEnter temperature in Celsius: ");
                    double celsius = getValidTemperature(scanner);
                    double fahrenheit = celsius * 9 / 5 + 32;
                    System.out.printf("%.2f°C = %.2f°F\n\n", celsius, fahrenheit);
                    break;
                case 2:
                    System.out.print("\nEnter temperature in Fahrenheit: ");
                    double fahr = getValidTemperature(scanner);
                    double cel = (fahr - 32) * 5 / 9;
                    System.out.printf("%.2f°F = %.2f°C\n\n", fahr, cel);
                    break;
                case 3:
                    System.out.println("\nGoodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please enter 1, 2, or 3.\n");
            }
        }
        scanner.close();
    }

    private static double getValidTemperature(Scanner scanner) {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid temperature! Please enter a number: ");
            }
        }
    }
}