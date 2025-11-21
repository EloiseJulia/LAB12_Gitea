package com.finance.analytics;

import com.finance.models.Transaction;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FraudDetector {

        public static final Predicate<Transaction> UNUSUAL_AMOUNT = t -> t.getAmount() > 5000;

        public static final Predicate<Transaction> LATE_NIGHT_TRANSACTION = t -> {
                int hour = t.getTimestamp().getHour();
                return hour >= 22 || hour < 6;
        };

        public static final Predicate<Transaction> FOREIGN_CURRENCY_LARGE = t -> !t.getAccount().getCurrency()
                        .equals("EUR") && t.getAmount() > 3000;

        public static List<Transaction> detectSuspiciousTransactions(List<Transaction> transactions) {
                Predicate<Transaction> combinedPredicate = UNUSUAL_AMOUNT
                                .or(LATE_NIGHT_TRANSACTION)
                                .or(FOREIGN_CURRENCY_LARGE);

                return transactions.stream()
                                .filter(combinedPredicate)
                                .sorted((t1, t2) -> Double.compare(t2.getAmount(), t1.getAmount()))
                                .collect(Collectors.toList());
        }

        public static Map<String, List<Transaction>> generateFraudReport(List<Transaction> transactions) {
                List<Transaction> suspicious = detectSuspiciousTransactions(transactions);

                return suspicious.stream()
                                .collect(Collectors.groupingBy(
                                                t -> t.getAccount().getCustomer().getName()));
        }

        public static Map<String, Double> calculateCustomerRiskScores(List<Transaction> transactions) {
                Map<String, Double> riskScores = new HashMap<>();

                Map<String, List<Transaction>> transactionsByCustomer = transactions.stream()
                                .collect(Collectors.groupingBy(t -> t.getAccount().getCustomer().getName()));

                for (Map.Entry<String, List<Transaction>> entry : transactionsByCustomer.entrySet()) {
                        String customer = entry.getKey();
                        List<Transaction> customerTransactions = entry.getValue();

                        double score = 0.0;

                        long largeTransactions = customerTransactions.stream()
                                        .filter(t -> t.getAmount() > 1000)
                                        .count();
                        score += largeTransactions * 10;

                        long lateNightTransactions = customerTransactions.stream()
                                        .filter(LATE_NIGHT_TRANSACTION)
                                        .count();
                        score += lateNightTransactions * 5;

                        double totalVolume = customerTransactions.stream()
                                        .mapToDouble(Transaction::getAmount)
                                        .sum();
                        if (totalVolume > 10000) {
                                score += 20;
                        }

                        riskScores.put(customer, score);
                }

                return riskScores.entrySet().stream()
                                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                                .collect(Collectors.toMap(
                                                Map.Entry::getKey,
                                                Map.Entry::getValue,
                                                (e1, e2) -> e1,
                                                LinkedHashMap::new));
        }
}