package com.student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMenu();
            String choiceLine = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceLine);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter 1, 2, or 3.\n");
                continue;
            }

            if (choice == 3) {
                System.out.println("\nGoodbye!");
                break;
            }

            switch (choice) {
                case 1 -> convertCelsiusToFahrenheit(scanner);
                case 2 -> convertFahrenheitToCelsius(scanner);
                default -> System.out.println("Invalid choice. Please enter 1, 2, or 3.\n");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("=== Temperature Converter ===");
        System.out.println("1. Celsius to Fahrenheit");
        System.out.println("2. Fahrenheit to Celsius");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void convertCelsiusToFahrenheit(Scanner scanner) {
        System.out.print("\nEnter temperature in Celsius: ");
        Double celsius = readDouble(scanner);
        if (celsius == null) {
            System.out.println("Invalid number.\n");
            return;
        }
        double fahrenheit = (celsius * 9.0 / 5.0) + 32.0;
        System.out.printf("%s°C = %s°F%n%n",
                String.format("%.2f", celsius),
                String.format("%.2f", fahrenheit));
    }

    private static void convertFahrenheitToCelsius(Scanner scanner) {
        System.out.print("\nEnter temperature in Fahrenheit: ");
        Double fahrenheit = readDouble(scanner);
        if (fahrenheit == null) {
            System.out.println("Invalid number.\n");
            return;
        }
        double celsius = (fahrenheit - 32.0) * 5.0 / 9.0;
        System.out.printf("%s°F = %s°C%n%n",
                String.format("%.2f", fahrenheit),
                String.format("%.2f", celsius));
    }

    private static Double readDouble(Scanner scanner) {
        String line = scanner.nextLine().trim();
        try {
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

