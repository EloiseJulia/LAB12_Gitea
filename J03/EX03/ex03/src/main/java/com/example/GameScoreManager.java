package com.example;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class GameScoreManager {
    public static void main(String[] args) {
        ArrayList<String> playerNames = new ArrayList<>();
        ArrayList<Integer> scores = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== Game Score Manager ===");
            System.out.println("1. Add player score");
            System.out.println("2. View all scores");
            System.out.println("3. Find player by score range");
            System.out.println("4. Calculate statistics");
            System.out.println("5. Reset scores");
            System.out.println("6. Exit");
            System.out.print("\nChoose option: ");

            int choice;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input. Please enter a number between 1 and 6.");
                scanner.nextLine();
                continue;
            }

            String message;
            switch (choice) {
                case 1:
                    message = addPlayer(scanner, playerNames, scores);
                    break;
                case 2:
                    message = viewAllScores(playerNames, scores);
                    break;
                case 3:
                    message = findByScoreRange(scanner, playerNames, scores);
                    break;
                case 4:
                    message = calculateStatistics(playerNames, scores);
                    break;
                case 5:
                    message = resetScores(scanner, scores);
                    break;
                case 6:
                    running = false;
                    message = "Goodbye!";
                    break;
                default:
                    message = "❌ Invalid option. Please choose a number between 1 and 6.";
                    break;
            }
            System.out.println(message);
        }

        scanner.close();
    }

    private static String addPlayer(Scanner scanner, ArrayList<String> names, ArrayList<Integer> scores) {
        String name;
        do {
            System.out.print("Enter player name (cannot be empty): ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("❌ Name cannot be empty!");
            }
        } while (name.isEmpty());

        String hasScored;
        do {
            System.out.print("Has player scored yet? (y/n): ");
            hasScored = scanner.nextLine().trim().toLowerCase();
            if (!hasScored.equals("y") && !hasScored.equals("n")) {
                System.out.println("❌ Please enter 'y' or 'n'.");
            }
        } while (!hasScored.equals("y") && !hasScored.equals("n"));

        if (hasScored.equals("n")) {
            names.add(name);
            scores.add(null);
            return "✓ Player " + name + " added (no score yet)";
        } else {
            int score;
            do {
                System.out.print("Enter score (0-100): ");
                try {
                    score = Integer.parseInt(scanner.nextLine().trim());
                    if (score < 0 || score > 100) {
                        System.out.println("❌ Score must be between 0 and 100!");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid score. Please enter an integer.");
                    score = -1;
                }
            } while (score < 0 || score > 100);

            names.add(name);
            scores.add(score);
            return "✓ Player " + name + " added with score " + score;
        }
    }

    private static String viewAllScores(ArrayList<String> names, ArrayList<Integer> scores) {
        System.out.println("\n--- All Scores ---");
        int totalPlayers = names.size();
        int noScoreCount = 0;

        for (int i = 0; i < totalPlayers; i++) {
            String name = names.get(i);
            Integer score = scores.get(i);

            if (score == null) {
                noScoreCount++;
                System.out.println("Player: " + name + " | Score: Not yet scored");
                continue;
            }

            System.out.println("Player: " + name + " | Score: " + score);
        }

        System.out.println("---");
        System.out.println("Total players: " + totalPlayers);
        System.out.println("Players without scores: " + noScoreCount);
        return "Scores displayed.";
    }

    private static String findByScoreRange(Scanner scanner, ArrayList<String> names, ArrayList<Integer> scores) {
        int minScore;
        while (true) {
            System.out.print("Enter minimum score: ");
            try {
                minScore = Integer.parseInt(scanner.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter an integer.");
            }
        }

        int maxScore;
        while (true) {
            System.out.print("Enter maximum score: ");
            try {
                maxScore = Integer.parseInt(scanner.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter an integer.");
            }
        }

        System.out.println("\n--- Players in range " + minScore + "-" + maxScore + " ---");
        int matchCount = 0;
        boolean stoppedEarly = false;

        for (int i = 0; i < names.size(); i++) {
            Integer score = scores.get(i);

            if (score == null) {
                continue;
            }

            if (score >= minScore && score <= maxScore) {
                matchCount++;
                System.out.println(matchCount + ". " + names.get(i) + ": " + score);

                if (matchCount >= 5) {
                    stoppedEarly = true;
                    break;
                }
            }
        }

        if (stoppedEarly) {
            System.out.println("Showing first 5 matches only");
        } else if (matchCount == 0) {
            System.out.println("No players found in this range.");
        }

        return "Search completed.";
    }

    private static String calculateStatistics(ArrayList<String> names, ArrayList<Integer> scores) {
        int totalPlayers = names.size();
        int scoredCount = 0;
        int notScoredCount = 0;
        int sum = 0;
        Integer highest = null;
        Integer lowest = null;

        for (Integer score : scores) {
            if (score == null) {
                notScoredCount++;
                continue;
            }

            scoredCount++;
            sum += score;

            if (highest == null || score > highest) {
                highest = score;
            }

            if (lowest == null || score < lowest) {
                lowest = score;
            }
        }

        System.out.println("\n--- Statistics ---");
        System.out.println("Total players: " + totalPlayers);
        System.out.println("Players scored: " + scoredCount);
        System.out.println("Players not scored: " + notScoredCount);

        if (scoredCount == 0) {
            System.out.println("\nNo scores available to calculate statistics.");
        } else {
            double average = (double) sum / scoredCount;
            System.out.println("\nScores only (excluding nulls):");
            System.out.println("  Average: " + average);
            System.out.println("  Highest: " + highest);
            System.out.println("  Lowest: " + lowest);
        }

        return "Statistics calculated.";
    }

    private static String resetScores(Scanner scanner, ArrayList<Integer> scores) {
        do {
            System.out.print("⚠️  This will reset all scores to 'not scored'. Continue? (y/n): ");
            String choice = scanner.nextLine().trim();
            String result;

            switch (choice) {
                case "y":
                case "Y":
                    for (int i = 0; i < scores.size(); i++) {
                        scores.set(i, null);
                    }
                    result = "✓ All scores reset!";
                    break;
                case "n":
                case "N":
                    result = "Reset cancelled.";
                    break;
                default:
                    result = "❌ Invalid choice. Please enter 'y' or 'n'.";
                    break;
            }

            if (!result.startsWith("❌")) {
                return result;
            } else {
                System.out.println(result);
            }
        } while (true);
    }
}