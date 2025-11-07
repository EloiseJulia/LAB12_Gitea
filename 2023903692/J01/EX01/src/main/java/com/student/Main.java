package com.student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("=== Temperature Converter ===");
            System.out.println("1. Celsius to Fahrenheit");
            System.out.println("2. Fahrenheit to Celsius");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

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
                case 1: {
                    System.out.print("\nEnter temperature in Celsius: ");
                    Double celsius = readDouble(scanner);
                    if (celsius == null) {
                        System.out.println("Invalid number.\n");
                        break;
                    }
                    double fahrenheit = (celsius * 9.0 / 5.0) + 32.0;
                    System.out.printf("%s°C = %s°F\n\n",
                            String.format("%.2f", celsius),
                            String.format("%.2f", fahrenheit));
                    break;
                }
                case 2: {
                    System.out.print("\nEnter temperature in Fahrenheit: ");
                    Double fahrenheitIn = readDouble(scanner);
                    if (fahrenheitIn == null) {
                        System.out.println("Invalid number.\n");
                        break;
                    }
                    double celsius = (fahrenheitIn - 32.0) * 5.0 / 9.0;
                    System.out.printf("%s°F = %s°C\n\n",
                            String.format("%.2f", fahrenheitIn),
                            String.format("%.2f", celsius));
                    break;
                }
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.\n");
            }
        }
        scanner.close();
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


