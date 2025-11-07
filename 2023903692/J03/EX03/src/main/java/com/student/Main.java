package com.student;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final int MIN_SCORE = 0;
    private static final int MAX_SCORE = 100;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Scanner scanner = new Scanner(System.in);
        List<String> playerNames = new ArrayList<>();
        List<Integer> playerScores = new ArrayList<>(); // Integer wrapper allows storing null (no score yet)

        while (true) {
            printMenu();
            Integer choice = readInteger(scanner.nextLine().trim());
            if (choice == null) {
                System.out.println("Invalid choice. Please enter a number between 1 and 6.\n");
                continue;
            }

            String message = switch (choice) {
                case 1 -> addPlayer(scanner, playerNames, playerScores);
                case 2 -> viewAllScores(playerNames, playerScores);
                case 3 -> findPlayersByRange(scanner, playerNames, playerScores);
                case 4 -> calculateStatistics(playerNames, playerScores);
                case 5 -> resetScores(scanner, playerScores);
                case 6 -> "Goodbye!";
                default -> "Invalid choice. Please enter a number between 1 and 6.";
            };

            System.out.println(message);
            if (choice == 6) {
                break;
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("=== Game Score Manager ===");
        System.out.println("1. Add player score");
        System.out.println("2. View all scores");
        System.out.println("3. Find player by score range");
        System.out.println("4. Calculate statistics");
        System.out.println("5. Reset scores");
        System.out.println("6. Exit");
        System.out.print("\nChoose option: ");
    }

    private static Integer readInteger(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String addPlayer(Scanner scanner, List<String> names, List<Integer> scores) {
        String name;
        do {
            System.out.print("Enter player name (cannot be empty): ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("❌ Name cannot be empty!");
            }
        } while (name.isEmpty());

        String scoredChoice;
        do {
            System.out.print("Has player scored yet? (y/n): ");
            scoredChoice = scanner.nextLine().trim();
            if (!scoredChoice.equalsIgnoreCase("y") && !scoredChoice.equalsIgnoreCase("n")) {
                System.out.println("Please enter 'y' or 'n'.");
            }
        } while (!scoredChoice.equalsIgnoreCase("y") && !scoredChoice.equalsIgnoreCase("n"));

        if (scoredChoice.equalsIgnoreCase("n")) {
            names.add(name);
            scores.add(null); // Wrapper supports null for players without scores
            return "✓ Player " + name + " added (no score yet).";
        }

        Integer score = null;
        boolean validScore;
        do {
            System.out.print("Enter score (" + MIN_SCORE + "-" + MAX_SCORE + "): ");
            String scoreInput = scanner.nextLine().trim();
            validScore = false;
            try {
                score = Integer.parseInt(scoreInput);
                if (score < MIN_SCORE || score > MAX_SCORE) {
                    System.out.println("❌ Score must be between " + MIN_SCORE + " and " + MAX_SCORE + "!");
                } else {
                    validScore = true;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        } while (!validScore);

        names.add(name);
        scores.add(score);
        return "✓ Player " + name + " added with score " + score + ".";
    }

    private static String viewAllScores(List<String> names, List<Integer> scores) {
        if (names.isEmpty()) {
            return "No players registered yet.";
        }

        System.out.println("\n--- All Scores ---");
        int index = 0;
        int notScored = 0;
        for (String name : names) { // for-each loop required
            Integer score = scores.get(index);
            if (score == null) {
                System.out.println("Player: " + name + " | Score: Not yet scored");
                notScored++;
                index++;
                continue; // skip numeric branch for null wrapper
            }
            System.out.println("Player: " + name + " | Score: " + score);
            index++;
        }
        System.out.println("---");
        System.out.println("Total players: " + names.size());
        System.out.println("Players without scores: " + notScored);
        return "Scores displayed.";
    }

    private static String findPlayersByRange(Scanner scanner, List<String> names, List<Integer> scores) {
        if (names.isEmpty()) {
            return "No players registered yet.";
        }

        int minScore;
        int maxScore;
        while (true) {
            minScore = readScore(scanner, "Enter minimum score: ");
            maxScore = readScore(scanner, "Enter maximum score: ");
            if (minScore > maxScore) {
                System.out.println("Minimum cannot be greater than maximum. Please try again.\n");
            } else {
                break;
            }
        }

        System.out.println("\n--- Players in range " + minScore + "-" + maxScore + " ---");
        int matches = 0;
        boolean limited = false;
        for (int i = 0; i < scores.size(); i++) {
            Integer score = scores.get(i);
            if (score == null) {
                continue; // skip players without scores
            }
            if (score < minScore || score > maxScore) {
                continue;
            }
            matches++;
            System.out.println(matches + ". " + names.get(i) + ": " + score);
            if (matches == 5) {
                limited = true;
                break; // show at most five matches as required
            }
        }

        if (matches == 0) {
            System.out.println("No players found in this range.");
        } else if (limited) {
            System.out.println("Showing first 5 matches only.");
        }

        return matches == 0 ? "No players found in range." : "Range search completed.";
    }

    private static String calculateStatistics(List<String> names, List<Integer> scores) {
        if (names.isEmpty()) {
            return "No players registered yet.";
        }

        int scoredPlayers = 0;
        int unscoredPlayers = 0;
        int sum = 0;
        int highest = Integer.MIN_VALUE;
        int lowest = Integer.MAX_VALUE;

        for (Integer score : scores) {
            if (score == null) {
                unscoredPlayers++;
                continue; // demonstrate continue with wrapper null check
            }
            scoredPlayers++;
            sum += score;
            if (score > highest) {
                highest = score;
            }
            if (score < lowest) {
                lowest = score;
            }
        }

        System.out.println("\n--- Statistics ---");
        System.out.println("Total players: " + names.size());
        System.out.println("Players scored: " + scoredPlayers);
        System.out.println("Players not scored: " + unscoredPlayers);

        if (scoredPlayers == 0) {
            System.out.println("\nNo score data available yet.");
            return "Statistics calculated (no scores yet).";
        }

        double average = scoredPlayers == 0 ? 0.0 : (double) sum / scoredPlayers;
        System.out.println("\nScores only (excluding nulls):");
        System.out.printf("  Average: %.2f%n", average);
        System.out.println("  Highest: " + highest);
        System.out.println("  Lowest: " + lowest);

        return "Statistics calculated.";
    }

    private static String resetScores(Scanner scanner, List<Integer> scores) {
        if (scores.isEmpty()) {
            return "No players to reset.";
        }

        String message;
        String choice;
        do {
            System.out.print("⚠️  This will reset all scores to 'not scored'. Continue? (y/n): ");
            choice = scanner.nextLine().trim();
            message = switch (choice) {
                case "y", "Y" -> {
                    for (int i = 0; i < scores.size(); i++) {
                        scores.set(i, null);
                    }
                    yield "✓ All scores reset!";
                }
                case "n", "N" -> "Reset cancelled.";
                default -> "Invalid choice. Please enter 'y' or 'n'.";
            };
            if (message.startsWith("Invalid")) {
                System.out.println(message);
            }
        } while (message.startsWith("Invalid"));

        return message;
    }

    private static int readScore(Scanner scanner, String prompt) {
        int score;
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                score = Integer.parseInt(input);
                if (score < MIN_SCORE || score > MAX_SCORE) {
                    System.out.println("Score must be between " + MIN_SCORE + " and " + MAX_SCORE + ".");
                } else {
                    return score;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }
}

