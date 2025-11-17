package com.finance.analytics;

import com.finance.models.Transaction;
import com.finance.models.TransactionType;
import java.util.*;
import java.util.stream.Collectors;
import java.util.DoubleSummaryStatistics;

public class TransactionAnalyzer {

        public static Map<TransactionType, Double> getTotalVolumeByType(List<Transaction> transactions) {
                return transactions.stream()
                                .collect(Collectors.groupingBy(
                                                Transaction::getType,
                                                Collectors.summingDouble(Transaction::getAmount)));
        }

        public static List<Map.Entry<String, Double>> getTopSpendingCustomers(List<Transaction> transactions,
                        int limit) {
                Map<String, Double> spendingByCustomer = transactions.stream()
                                .filter(t -> t.getType() == TransactionType.PAYMENT
                                                || t.getType() == TransactionType.WITHDRAWAL)
                                .collect(Collectors.groupingBy(
                                                t -> t.getAccount().getCustomer().getName(),
                                                Collectors.summingDouble(Transaction::getAmount)));

                return spendingByCustomer.entrySet().stream()
                                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                                .limit(limit)
                                .collect(Collectors.toList());
        }

        public static Map<String, Long> getMonthlyTransactionCount(List<Transaction> transactions) {
                return transactions.stream()
                                .collect(Collectors.groupingBy(
                                                Transaction::getMonth,
                                                TreeMap::new,
                                                Collectors.counting()));
        }

        public static Map<String, DoubleSummaryStatistics> getCategoryStatistics(List<Transaction> transactions) {
                return transactions.stream()
                                .collect(Collectors.groupingBy(
                                                Transaction::getCategory,
                                                Collectors.summarizingDouble(Transaction::getAmount)));
        }

        public static Map<String, Double> getTotalByCurrency(List<Transaction> transactions) {
                return transactions.stream()
                                .collect(Collectors.groupingBy(
                                                t -> t.getAccount().getCurrency(),
                                                Collectors.summingDouble(Transaction::getAmount)));
        }

        public static List<Transaction> getHighValueTransactions(List<Transaction> transactions, double threshold) {
                return transactions.stream()
                                .filter(t -> t.getAmount() > threshold)
                                .sorted((t1, t2) -> Double.compare(t2.getAmount(), t1.getAmount()))
                                .collect(Collectors.toList());
        }

        public static Map<String, Long> getCustomerActivityCount(List<Transaction> transactions) {
                return transactions.stream()
                                .collect(Collectors.groupingBy(
                                                t -> t.getAccount().getCustomer().getName(),
                                                Collectors.counting()))
                                .entrySet().stream()
                                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                                .collect(Collectors.toMap(
                                                Map.Entry::getKey,
                                                Map.Entry::getValue,
                                                (e1, e2) -> e1,
                                                LinkedHashMap::new));
        }

        public static Map<Integer, List<Transaction>> getTransactionsByHour(List<Transaction> transactions) {
                return transactions.stream()
                                .collect(Collectors.groupingBy(t -> t.getTimestamp().getHour()));
        }
}