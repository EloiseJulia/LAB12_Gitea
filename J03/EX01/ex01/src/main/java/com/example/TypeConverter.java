package com.example;

import java.util.Scanner;

public class TypeConverter {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("=== Type Converter ===");
            System.out.println("1. String to Integer");
            System.out.println("2. String to Double");
            System.out.println("3. Integer to Binary String");
            System.out.println("4. Double to Integer (with precision loss warning)");
            System.out.println("5. Byte to Hexadecimal String");
            System.out.println("6. Check if String is valid number");
            System.out.println("7. Exit");

            System.out.print("\nEnter your choice: ");
            int choice;

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    strToInt(scanner);
                    break;
                case 2:
                    strToDouble(scanner);
                    break;
                case 3:
                    intToBstr(scanner);
                    break;
                case 4:
                    doubleToStr(scanner);
                    break;
                case 5:
                    byteToHstr(scanner);
                    break;
                case 6:
                    checkStr(scanner);
                    break;
                case 7:
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please enter a number from 1 to 7.\n");
            }
        }
        scanner.close();
    }

    private static void strToInt(Scanner scanner) {
        System.out.print("Enter a string to convert to integer: ");
        String str = scanner.nextLine();
        int primitive_int = Integer.parseInt(str);
        int wrapper_int = Integer.valueOf(str);
        System.out.println("Success!");
        System.out.print("  Primitive int: ");
        System.out.print(primitive_int);
        System.out.print("\n  Wrapper Integer: ");
        System.out.print(wrapper_int);
        System.out.print("\n  Can be null: No (primitive) / Yes (wrapper)\n\n");
    }

    private static void strToDouble(Scanner scanner) {
        System.out.print("Enter a string to convert to double: ");
        String str = scanner.nextLine();
        double primitive_double = Double.parseDouble(str);
        double wrapper_double = Double.valueOf(str);
        System.out.println("Success!");
        System.out.print("  Primitive double: ");
        System.out.print(primitive_double);
        System.out.print("\n  Wrapper Double: ");
        System.out.print(wrapper_double);
        System.out.print("\n  Can be null: No (primitive) / Yes (wrapper)\n\n");
    }

    private static void intToBstr(Scanner scanner) {
        System.out.print("Enter a integer to convert to binary string: ");
        int integer = Integer.parseInt(scanner.nextLine());
        String Bstr = Integer.toBinaryString(integer);
        System.out.println("Success!");
        System.out.print("  Binary String: ");
        System.out.print(Bstr);
        System.out.print("\n\n");
    }

    private static void doubleToStr(Scanner scanner) {
        System.out.print("Enter a double value: ");
        double dou = Double.parseDouble(scanner.nextLine());
        System.out.println("Warning: Converting to int will lose decimal precision!");
        double original_double = dou;
        int converted_int = (int) original_double;
        double lost_precision = original_double - converted_int;
        System.out.print("  Original double: ");
        System.out.printf("%.2f%n", original_double);
        System.out.print("  Converted int: ");
        System.out.print(converted_int);
        System.out.print("\n  Lost precision: ");
        System.out.printf("%.2f%n", lost_precision);
        System.out.print("\n");
    }

    private static void byteToHstr(Scanner scanner) {
        System.out.print("Enter a byte value: ");
        byte b = (byte) Integer.parseInt(scanner.nextLine());
        String hex = Integer.toHexString(b);
        System.out.println("  Byte value: " + b);
        System.out.println("  Hexadecimal string: " + hex + "\n");
    }

    private static void checkStr(Scanner scanner) {
        System.out.print("Enter a string to check: ");
        String str = scanner.nextLine();
        boolean isDouble = false;
        boolean isInt = false;
        int intNum = 0;
        double doubleNum = 0;
        try {
            intNum = Integer.parseInt(str);
            doubleNum = Double.parseDouble(str);
            isInt = true;
            isDouble = true;
        } catch (NumberFormatException e1) {
            try {
                doubleNum = Double.parseDouble(str);
                isDouble = true;
            } catch (NumberFormatException e2) {

            }
        }
        if (isDouble) {
            System.out.println("✓ Valid double number: " + doubleNum);
        } else {
            System.out.println("✗ Not a valid double");
        }
        if (isInt) {
            System.out.println("✓ Valid integer number: " + intNum);
        } else {
            System.out.println("✗ Not a valid integer");
        }
        System.out.println("");
    }
}
