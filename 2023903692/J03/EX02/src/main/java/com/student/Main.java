package com.student;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final double EPSILON = 1e-9;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Scanner scanner = new Scanner(System.in);
        List<Double> numbers = new ArrayList<>();

        System.out.println("=== Data Type Analyzer ===");
        System.out.println("Enter numbers (one per line, 'done' to finish):");

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("done")) {
                break;
            }
            if (line.isEmpty()) {
                System.out.println("Input cannot be empty. Please enter a number or 'done'.");
                continue;
            }
            try {
                double value = Double.parseDouble(line);
                numbers.add(value);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number: '" + line + "'. Please try again.");
            }
        }

        if (numbers.isEmpty()) {
            System.out.println("\n⚠️  No numbers entered. Nothing to analyze.");
            scanner.close();
            return;
        }

        AnalysisResult result = analyze(numbers);
        printReport(result);
        scanner.close();
    }

    private static AnalysisResult analyze(List<Double> numbers) {
        AnalysisResult result = new AnalysisResult();
        result.count = numbers.size();

        for (double value : numbers) {
            result.sum += value;
            if (value < result.min) {
                result.min = value;
            }
            if (value > result.max) {
                result.max = value;
            }

            boolean isWhole = isWholeNumber(value);
            boolean withinLongRange = isWithinLongRange(value);

            if (!isWhole) {
                result.doubleCount++;
                if (Double.isNaN(result.decimalExample)) {
                    result.decimalExample = value;
                }
                result.hasDecimals = true;
                if (value < 0) result.negativeCount++;
                continue;
            }

            if (!withinLongRange) {
                result.doubleCount++;
                result.beyondLongRange = true;
                if (Double.isNaN(result.beyondLongExample)) {
                    result.beyondLongExample = value;
                }
                if (value < 0) result.negativeCount++;
                continue;
            }

            long longValue = Math.round(value);
            classifyIntegralValue(result, longValue);
            updateSpecialCounts(result, longValue);
            if (value < 0) result.negativeCount++;
        }

        result.average = result.count == 0 ? 0.0 : result.sum / result.count;
        result.updateRecommendation();
        return result;
    }

    private static void classifyIntegralValue(AnalysisResult result, long longValue) {
        if (longValue < result.minIntegral) {
            result.minIntegral = longValue;
        }
        if (longValue > result.maxIntegral) {
            result.maxIntegral = longValue;
        }

        if (longValue >= Byte.MIN_VALUE && longValue <= Byte.MAX_VALUE) {
            result.byteCount++;
        } else if (longValue >= Short.MIN_VALUE && longValue <= Short.MAX_VALUE) {
            result.shortCount++;
        } else if (longValue >= Integer.MIN_VALUE && longValue <= Integer.MAX_VALUE) {
            result.intCount++;
        } else {
            result.longCount++;
        }
    }

    private static void updateSpecialCounts(AnalysisResult result, long longValue) {
        if (isPerfectSquare(longValue)) {
            result.perfectSquareCount++;
        }
        if (longValue % 2 == 0) {
            result.evenCount++;
        } else {
            result.oddCount++;
        }
    }

    private static boolean isWithinLongRange(double value) {
        return value >= Long.MIN_VALUE && value <= Long.MAX_VALUE;
    }

    private static boolean isWholeNumber(double value) {
        return Math.abs(value - Math.rint(value)) < EPSILON;
    }

    private static boolean isPerfectSquare(long value) {
        if (value < 0) {
            return false;
        }
        long sqrt = Math.round(Math.sqrt(value));
        return sqrt * sqrt == value;
    }

    private static void printReport(AnalysisResult result) {
        System.out.println("\n--- Analysis Results ---\n");

        System.out.println(" Type Classification:");
        System.out.println("  Byte range (-128 to 127): " + result.byteCount);
        System.out.println("  Short range (-32,768 to 32,767): " + result.shortCount);
        System.out.println("  Int range: " + result.intCount);
        System.out.println("  Long range: " + result.longCount);
        System.out.println("  Requires Double: " + result.doubleCount + "\n");

        System.out.println(" Statistics:");
        System.out.println("  Total numbers: " + result.count);
        System.out.printf("  Sum: %.2f%n", result.sum);
        System.out.printf("  Average: %.2f%n", result.average);
        System.out.println("  Minimum: " + result.min);
        System.out.println("  Maximum: " + result.max + "\n");

        System.out.println(" Special Values:");
        System.out.println("  Perfect squares: " + result.perfectSquareCount);
        System.out.println("  Even numbers: " + result.evenCount);
        System.out.println("  Odd numbers: " + result.oddCount);
        System.out.println("  Negative numbers: " + result.negativeCount + "\n");

        System.out.println(" Type Recommendation:");
        System.out.println("  Recommended: " + result.recommendedType);
        System.out.println("  Reason: " + result.recommendationReason + "\n");
    }

    private static class AnalysisResult {
        int count;
        int byteCount;
        int shortCount;
        int intCount;
        int longCount;
        int doubleCount;
        int perfectSquareCount;
        int evenCount;
        int oddCount;
        int negativeCount;
        boolean hasDecimals;
        boolean beyondLongRange;
        double sum;
        double average;
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        String recommendedType;
        String recommendationReason;
        double decimalExample = Double.NaN;
        double beyondLongExample = Double.NaN;
        long minIntegral = Long.MAX_VALUE;
        long maxIntegral = Long.MIN_VALUE;

        void updateRecommendation() {
            if (doubleCount > 0) {
                recommendedType = "ArrayList<Double>";
                if (hasDecimals) {
                    String example = Double.isNaN(decimalExample) ? "decimal values" : String.format(Locale.US, "decimal value %.2f", decimalExample);
                    recommendationReason = "Contains " + example + ", so integer types are insufficient.";
                } else if (beyondLongRange) {
                    String example = Double.isNaN(beyondLongExample) ? "values beyond long range" : String.format(Locale.US, "value %.2e beyond long range", beyondLongExample);
                    recommendationReason = "Includes " + example + "; requires double precision.";
                } else {
                    recommendationReason = "Requires double precision values.";
                }
                return;
            }

            if (longCount > 0) {
                recommendedType = "ArrayList<Long>";
                recommendationReason = String.format(Locale.US,
                        "Largest magnitude value %d requires long range.",
                        Math.max(Math.abs(minIntegral), Math.abs(maxIntegral)));
                return;
            }

            if (intCount > 0) {
                recommendedType = "ArrayList<Integer>";
                recommendationReason = String.format(Locale.US,
                        "Values exceed short range but fit within int bounds (min=%d, max=%d).",
                        minIntegral, maxIntegral);
                return;
            }

            if (shortCount > 0) {
                recommendedType = "ArrayList<Short>";
                recommendationReason = "Values exceed byte range but fit within short bounds.";
                return;
            }

            if (byteCount > 0) {
                recommendedType = "ArrayList<Byte>";
                recommendationReason = "All values fit within byte range.";
                return;
            }

            recommendedType = "N/A";
            recommendationReason = "No numbers analyzed.";
        }
    }
}

