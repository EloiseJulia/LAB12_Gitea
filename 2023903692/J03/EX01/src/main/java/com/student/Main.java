package com.student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMenu();
            int choice = readMenuChoice(scanner);
            if (choice == -1) {
                continue;
            }
            if (choice == 7) {
                System.out.println("Goodbye!");
                break;
            }

            switch (choice) {
                case 1 -> handleStringToInteger(scanner);
                case 2 -> handleStringToDouble(scanner);
                case 3 -> handleIntegerToBinary(scanner);
                case 4 -> handleDoubleToInteger(scanner);
                case 5 -> handleByteToHex(scanner);
                case 6 -> handleValidateNumber(scanner);
                default -> System.out.println("Invalid choice. Please enter a number between 1 and 7.\n");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("=== Type Converter ===");
        System.out.println("1. String to Integer");
        System.out.println("2. String to Double");
        System.out.println("3. Integer to Binary String");
        System.out.println("4. Double to Integer (with precision loss warning)");
        System.out.println("5. Byte to Hexadecimal String");
        System.out.println("6. Check if String is valid number");
        System.out.println("7. Exit");
        System.out.print("\nEnter your choice: ");
    }

    private static int readMenuChoice(Scanner scanner) {
        String line = scanner.nextLine().trim();
        try {
            int choice = Integer.parseInt(line);
            if (choice >= 1 && choice <= 7) {
                return choice;
            }
        } catch (NumberFormatException ignored) {
        }
        System.out.println("Invalid choice. Please enter a number between 1 and 7.\n");
        return -1;
    }

    private static void handleStringToInteger(Scanner scanner) {
        System.out.print("Enter a string to convert to integer: ");
        String input = scanner.nextLine();
        try {
            int primitiveValue = Integer.parseInt(input.trim());
            Integer wrapperValue = Integer.valueOf(primitiveValue);
            System.out.println("Success!");
            System.out.println("  Primitive int: " + primitiveValue);
            System.out.println("  Wrapper Integer: " + wrapperValue);
            System.out.println("  Can be null: No (primitive) / Yes (wrapper)\n");
        } catch (NumberFormatException e) {
            System.out.println("Error: '" + input + "' is not a valid integer.\n");
        }
    }

    private static void handleStringToDouble(Scanner scanner) {
        System.out.print("Enter a string to convert to double: ");
        String input = scanner.nextLine();
        try {
            double value = Double.parseDouble(input.trim());
            System.out.printf("Success! %n  Value as double: %.2f%n%n", value);
        } catch (NumberFormatException e) {
            System.out.println("Error: '" + input + "' is not a valid double.\n");
        }
    }

    private static void handleIntegerToBinary(Scanner scanner) {
        System.out.print("Enter an integer to convert to binary: ");
        String input = scanner.nextLine();
        try {
            int value = Integer.parseInt(input.trim());
            String binary = Integer.toBinaryString(value);
            System.out.println("Success!");
            System.out.println("  Decimal value: " + value);
            System.out.println("  Binary representation: " + binary + "\n");
        } catch (NumberFormatException e) {
            System.out.println("Error: '" + input + "' is not a valid integer.\n");
        }
    }

    private static void handleDoubleToInteger(Scanner scanner) {
        System.out.print("Enter a double value: ");
        String input = scanner.nextLine();
        try {
            double doubleValue = Double.parseDouble(input.trim());
            int intValue = (int) doubleValue;
            double lostPrecision = doubleValue - intValue;
            System.out.println("⚠️  Warning: Converting to int will lose decimal precision!");
            System.out.printf("  Original double: %.2f%n", doubleValue);
            System.out.println("  Converted int: " + intValue);
            System.out.printf("  Lost precision: %.2f%n%n", lostPrecision);
        } catch (NumberFormatException e) {
            System.out.println("Error: '" + input + "' is not a valid double.\n");
        }
    }

    private static void handleByteToHex(Scanner scanner) {
        System.out.print("Enter a byte value (-128 to 127): ");
        String input = scanner.nextLine();
        try {
            int value = Integer.parseInt(input.trim());
            if (value < Byte.MIN_VALUE || value > Byte.MAX_VALUE) {
                System.out.println("Error: Value must be within -128 to 127.\n");
                return;
            }
            int unsigned = value & 0xFF;
            String hex = Integer.toHexString(unsigned).toUpperCase();
            System.out.println("Success!");
            System.out.println("  Byte value: " + value);
            System.out.println("  Hex representation: 0x" + hex + "\n");
        } catch (NumberFormatException e) {
            System.out.println("Error: '" + input + "' is not a valid byte value.\n");
        }
    }

    private static void handleValidateNumber(Scanner scanner) {
        System.out.print("Enter a string to check: ");
        String input = scanner.nextLine().trim();
        boolean isInteger = false;
        boolean isDouble = false;

        try {
            Integer.parseInt(input);
            isInteger = true;
        } catch (NumberFormatException ignored) {
        }

        if (!isInteger) {
            try {
                Double.parseDouble(input);
                isDouble = true;
            } catch (NumberFormatException ignored) {
            }
        } else {
            isDouble = true; // Every valid integer is also a valid double
        }

        if (isInteger) {
            System.out.println("✓ Valid integer number: " + input);
        } else {
            System.out.println("✗ Not a valid integer");
        }

        if (isDouble) {
            System.out.println("✓ Valid double number: " + input + "\n");
        } else {
            System.out.println("✗ Not a valid double\n");
        }
    }
}

