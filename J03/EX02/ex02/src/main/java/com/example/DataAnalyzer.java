package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DataAnalyzer {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Double> numbers = new ArrayList<>();

        System.out.println("=== Data Type Analyzer ===");
        System.out.println("Enter numbers (one per line, 'done' to finish):");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine();

            if (input.equals("done")) {
                break;
            }

            try {
                double num = Double.parseDouble(input);
                numbers.add(num);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please try again.");
            }
        }

        if (numbers.isEmpty()) {
            System.out.println("⚠️  No numbers entered. Nothing to analyze.");
            scanner.close();
            return;
        }

        List<Double> byteNums = new ArrayList<>();
        List<Double> shortNums = new ArrayList<>();
        List<Double> intNums = new ArrayList<>();
        List<Double> longNums = new ArrayList<>();
        List<Double> doubleNums = new ArrayList<>();
        List<Long> integerValues = new ArrayList<>();

        for (double num : numbers) {
            if (num == Math.floor(num)) {
                if (num < Long.MIN_VALUE || num > Long.MAX_VALUE) {
                    doubleNums.add(num);
                } else {
                    long longVal = (long) num;
                    integerValues.add(longVal);

                    if (longVal >= Byte.MIN_VALUE && longVal <= Byte.MAX_VALUE) {
                        byteNums.add(num);
                    } else if (longVal >= Short.MIN_VALUE && longVal <= Short.MAX_VALUE) {
                        shortNums.add(num);
                    } else if (longVal >= Integer.MIN_VALUE && longVal <= Integer.MAX_VALUE) {
                        intNums.add(num);
                    } else {
                        longNums.add(num);
                    }
                }
            } else {
                doubleNums.add(num);
            }
        }

        int total = numbers.size();
        double sum = 0.0;
        double min = numbers.get(0);
        double max = numbers.get(0);

        for (double num : numbers) {
            sum += num;
            if (num < min)
                min = num;
            if (num > max)
                max = num;
        }
        double average = sum / total;

        List<Double> perfectSquares = new ArrayList<>();
        int evenCount = 0;
        int oddCount = 0;
        int negativeCount = 0;

        for (double num : numbers) {
            if (num < 0) {
                negativeCount++;
            }

            if (num == Math.floor(num) && num >= Long.MIN_VALUE && num <= Long.MAX_VALUE) {
                long longVal = (long) num;

                if (longVal % 2 == 0) {
                    evenCount++;
                } else {
                    oddCount++;
                }

                if (longVal >= 0) {
                    double sqrt = Math.sqrt(longVal);
                    if (sqrt == Math.floor(sqrt)) {
                        long sqrtLong = (long) sqrt;
                        if (sqrtLong * sqrtLong == longVal) {
                            perfectSquares.add(num);
                        }
                    }
                }
            }
        }

        String recommendedType;
        String reason;

        if (!doubleNums.isEmpty()) {
            recommendedType = "ArrayList<Double>";
            reason = "Contains decimal values or integers beyond long range, cannot use integer types";
        } else {
            long minInt = integerValues.get(0);
            long maxInt = integerValues.get(0);
            for (long val : integerValues) {
                if (val < minInt)
                    minInt = val;
                if (val > maxInt)
                    maxInt = val;
            }

            if (minInt >= Byte.MIN_VALUE && maxInt <= Byte.MAX_VALUE) {
                recommendedType = "ArrayList<Byte>";
                reason = "All values fit within byte range (-128 to 127)";
            } else if (minInt >= Short.MIN_VALUE && maxInt <= Short.MAX_VALUE) {
                recommendedType = "ArrayList<Short>";
                reason = "All values fit within short range (-32,768 to 32,767)";
            } else if (minInt >= Integer.MIN_VALUE && maxInt <= Integer.MAX_VALUE) {
                recommendedType = "ArrayList<Integer>";
                reason = "All values fit within int range (-2,147,483,648 to 2,147,483,647)";
            } else {
                recommendedType = "ArrayList<Long>";
                reason = "All values fit within long range (-9,223,372,036,854,775,808 to 9,223,372,036,854,775,807)";
            }
        }

        String byteStr = formatNumberList(byteNums);
        String shortStr = formatNumberList(shortNums);
        String intStr = formatNumberList(intNums);
        String longStr = formatNumberList(longNums);
        String doubleStr = formatNumberList(doubleNums);
        String squareStr = formatNumberList(perfectSquares);

        System.out.println("\n--- Analysis Results ---");

        System.out.println("\n📊 Type Classification:");
        System.out.printf("  Byte range (-128 to 127): %d numbers%s%n",
                byteNums.size(), byteStr);
        System.out.printf("  Short range (-32,768 to 32,767): %d numbers%s%n",
                shortNums.size(), shortStr);
        System.out.printf("  Int range: %d numbers%s%n",
                intNums.size(), intStr);
        System.out.printf("  Long range: %d numbers%s%n",
                longNums.size(), longStr);
        System.out.printf("  Requires Double: %d numbers%s%n",
                doubleNums.size(), doubleStr);

        System.out.println("\n📈 Statistics:");
        System.out.printf("  Total numbers: %d%n", total);
        System.out.printf("  Sum: %.2f%n", sum);
        System.out.printf("  Average: %.2f%n", average);
        System.out.printf("  Minimum: %.1f%n", min);
        System.out.printf("  Maximum: %.1f%n", max);

        System.out.println("\n🔍 Special Values:");
        System.out.printf("  Perfect squares: %d%s%n",
                perfectSquares.size(), squareStr);
        System.out.printf("  Even numbers: %d%n", evenCount);
        System.out.printf("  Odd numbers: %d%n", oddCount);
        System.out.printf("  Negative numbers: %d%n", negativeCount);

        System.out.println("\n💡 Type Recommendation:");
        System.out.printf("  Recommended: %s%n", recommendedType);
        System.out.printf("  Reason: %s%n", reason);

        scanner.close();
    }

    private static String formatNumberList(List<Double> nums) {
        if (nums.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(" (");
        for (int i = 0; i < nums.size(); i++) {
            double num = nums.get(i);
            if (num == Math.floor(num)) {
                sb.append((long) num);
            } else {
                sb.append(num);
            }
            if (i < nums.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append(")");
        return sb.toString();
    }
}