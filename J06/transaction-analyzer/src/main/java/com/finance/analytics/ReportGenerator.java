package com.finance.analytics;

import com.finance.models.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.DoubleSummaryStatistics;

public class ReportGenerator {

    public static String generateCustomerStatement(Customer customer, List<Transaction> transactions) {
        List<Transaction> customerTransactions = transactions.stream()
                .filter(t -> t.getAccount().getCustomer().equals(customer))
                .collect(Collectors.toList());

        if (customerTransactions.isEmpty()) {
            return String.format("No transactions found for customer: %s", customer.getName());
        }

        double totalDeposits = customerTransactions.stream()
                .filter(t -> t.getType() == TransactionType.DEPOSIT || t.getType() == TransactionType.REFUND)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalWithdrawals = customerTransactions.stream()
                .filter(t -> t.getType() == TransactionType.WITHDRAWAL)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalPayments = customerTransactions.stream()
                .filter(t -> t.getType() == TransactionType.PAYMENT)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double netChange = totalDeposits - totalWithdrawals - totalPayments;

        double currentBalance = customerTransactions.get(0).getAccount().getBalance();

        DoubleSummaryStatistics stats = customerTransactions.stream()
                .mapToDouble(Transaction::getAmount)
                .summaryStatistics();

        StringBuilder statement = new StringBuilder();
        statement.append("=== CUSTOMER STATEMENT ===\n");
        statement.append(String.format("Customer: %s %s\n", customer.getName(), customer.isVipStatus() ? "(VIP)" : ""));
        statement.append(String.format("Account: %s (%s)\n",
                customerTransactions.get(0).getAccount().getAccountId(),
                customerTransactions.get(0).getAccount().getAccountType()));
        statement.append(String.format("Period: %s to %s\n",
                customerTransactions.stream().map(t -> t.getTimestamp()).min(LocalDateTime::compareTo).get()
                        .toLocalDate(),
                customerTransactions.stream().map(t -> t.getTimestamp()).max(LocalDateTime::compareTo).get()
                        .toLocalDate()));
        statement.append("\n");
        statement.append(String.format("Total Deposits: €%,.2f\n", totalDeposits));
        statement.append(String.format("Total Withdrawals: €%,.2f\n", totalWithdrawals));
        statement.append(String.format("Total Payments: €%,.2f\n", totalPayments));
        statement.append(String.format("Net Change: €%,.2f\n", netChange));
        statement.append(String.format("Current Balance: €%,.2f\n", currentBalance));
        statement.append("\n");
        statement.append(String.format("Transaction Count: %d\n", stats.getCount()));
        statement.append(String.format("Average Transaction: €%,.2f\n", stats.getAverage()));

        return statement.toString();
    }

    public static String generateMonthlyReport(String month, List<Transaction> transactions) {
        List<Transaction> monthlyTransactions = transactions.stream()
                .filter(t -> t.getMonth().equals(month))
                .collect(Collectors.toList());

        if (monthlyTransactions.isEmpty()) {
            return String.format("No transactions found for month: %s", month);
        }

        double totalVolume = monthlyTransactions.stream()
                .mapToDouble(Transaction::getAmount)
                .sum();

        double averageAmount = monthlyTransactions.stream()
                .mapToDouble(Transaction::getAmount)
                .average()
                .orElse(0.0);

        Transaction largestTransaction = monthlyTransactions.stream()
                .max(Comparator.comparingDouble(Transaction::getAmount))
                .orElse(null);

        Map.Entry<String, Long> mostActive = monthlyTransactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getAccount().getCustomer().getName(),
                        Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        StringBuilder report = new StringBuilder();
        report.append(String.format("=== MONTHLY REPORT - %s ===\n", month));
        report.append(String.format("Total Transactions: %d\n", monthlyTransactions.size()));
        report.append(String.format("Total Volume: €%,.2f\n", totalVolume));
        report.append(String.format("Average Transaction: €%,.2f\n", averageAmount));
        if (largestTransaction != null) {
            report.append(String.format("Largest Transaction: €%,.2f (%s)\n",
                    largestTransaction.getAmount(), largestTransaction.getDescription()));
        }
        if (mostActive != null) {
            report.append(String.format("Most Active Customer: %s (%d transactions)\n",
                    mostActive.getKey(), mostActive.getValue()));
        }

        return report.toString();
    }

    public static String generateCategoryBreakdown(List<Transaction> transactions) {
        Map<String, Double> categoryTotals = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)));

        double grandTotal = categoryTotals.values().stream().mapToDouble(Double::doubleValue).sum();

        List<Map.Entry<String, Double>> sortedCategories = categoryTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toList());

        StringBuilder breakdown = new StringBuilder();
        breakdown.append("=== CATEGORY BREAKDOWN ===\n");
        breakdown.append(String.format("%-15s %12s %12s\n", "Category", "Amount", "Percentage"));
        breakdown.append("------------------------------------------\n");

        for (Map.Entry<String, Double> entry : sortedCategories) {
            double percentage = (entry.getValue() / grandTotal) * 100;
            breakdown.append(String.format("%-15s €%,9.2f %11.1f%%\n",
                    entry.getKey(), entry.getValue(), percentage));
        }

        breakdown.append("------------------------------------------\n");
        breakdown.append(String.format("%-15s €%,9.2f %11.1f%%\n",
                "TOTAL", grandTotal, 100.0));

        return breakdown.toString();
    }

    public static String generateExecutiveSummary(List<Transaction> transactions) {
        DoubleSummaryStatistics stats = transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .summaryStatistics();

        long uniqueCustomers = transactions.stream()
                .map(t -> t.getAccount().getCustomer())
                .distinct()
                .count();

        List<Transaction> suspicious = FraudDetector.detectSuspiciousTransactions(transactions);
        double suspiciousPercentage = (double) suspicious.size() / transactions.size() * 100;

        List<Map.Entry<String, Double>> topSpenders = TransactionAnalyzer.getTopSpendingCustomers(transactions, 3);

        Map<String, Double> categoryTotals = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)));
        List<Map.Entry<String, Double>> topCategories = categoryTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toList());

        Map<String, Double> riskScores = FraudDetector.calculateCustomerRiskScores(transactions);
        long highRiskCustomers = riskScores.entrySet().stream()
                .filter(e -> e.getValue() > 50)
                .count();

        StringBuilder summary = new StringBuilder();
        summary.append("=== EXECUTIVE SUMMARY ===\n");
        summary.append("Financial Overview\n");
        summary.append("═══════════════════════════════════\n\n");
        summary.append("Key Metrics:\n");
        summary.append(String.format("• Total Transactions: %d\n", transactions.size()));
        summary.append(String.format("• Total Volume: €%,.2f\n", stats.getSum()));
        summary.append(String.format("• Unique Customers: %d\n", uniqueCustomers));
        summary.append(String.format("• Average Transaction: €%,.2f\n", stats.getAverage()));
        summary.append(
                String.format("• Suspicious Transactions: %d (%.1f%%)\n", suspicious.size(), suspiciousPercentage));
        summary.append("\n");

        summary.append("Top Performers:\n");
        for (int i = 0; i < topSpenders.size(); i++) {
            Map.Entry<String, Double> spender = topSpenders.get(i);
            summary.append(String.format("%d. %s: €%,.2f\n", i + 1, spender.getKey(), spender.getValue()));
        }
        summary.append("\n");

        summary.append("Top Categories:\n");
        double totalVolume = stats.getSum();
        for (int i = 0; i < topCategories.size(); i++) {
            Map.Entry<String, Double> category = topCategories.get(i);
            double percentage = (category.getValue() / totalVolume) * 100;
            summary.append(String.format("%d. %s: €%,.2f (%.1f%%)\n",
                    i + 1, category.getKey(), category.getValue(), percentage));
        }
        summary.append("\n");

        summary.append("Risk Assessment:\n");
        summary.append(String.format("• High-risk customers: %d\n", highRiskCustomers));
        summary.append(String.format("• Unusual activity detected: %d cases\n", suspicious.size()));
        summary.append("• Recommended: Manual review of flagged transactions\n");
        summary.append("\n═══════════════════════════════════\n");

        return summary.toString();
    }
}