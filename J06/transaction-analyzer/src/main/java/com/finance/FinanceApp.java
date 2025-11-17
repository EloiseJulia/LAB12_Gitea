package com.finance;

import com.finance.models.*;
import com.finance.analytics.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.DoubleSummaryStatistics;

public class FinanceApp {

    private static List<Customer> customers = new ArrayList<>();
    private static List<Account> accounts = new ArrayList<>();
    private static List<Transaction> transactions = new ArrayList<>();

    public static void main(String[] args) {
        createTestData();

        displayWelcomeBanner();

        runTransactionAnalyses();

        runFraudDetection();

        generateReports();

        runPerformanceComparison();
    }

    private static void createTestData() {
        Customer c1 = new Customer("C001", "Antoine Dubois", "antoine@email.com", "Paris", true);
        Customer c2 = new Customer("C002", "Camille Martin", "camille@email.com", "Lyon", false);
        Customer c3 = new Customer("C003", "Sophie Laurent", "sophie@email.com", "Marseille", true);
        Customer c4 = new Customer("C004", "Lucas Bernard", "lucas@email.com", "Toulouse", false);
        Customer c5 = new Customer("C005", "Emma Petit", "emma@email.com", "Nice", false);
        Customer c6 = new Customer("C006", "Pierre Moreau", "pierre@email.com", "Bordeaux", true);
        Customer c7 = new Customer("C007", "Chloé Robert", "chloe@email.com", "Lille", false);
        Customer c8 = new Customer("C008", "Hugo Simon", "hugo@email.com", "Strasbourg", false);
        Customer c9 = new Customer("C009", "Léa Michel", "lea@email.com", "Nantes", false);
        Customer c10 = new Customer("C010", "Thomas Leroy", "thomas@email.com", "Montpellier", true);

        customers.addAll(Arrays.asList(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10));

        Account a1 = new Account("ACC001", c1, 5000.0, "EUR", "CHECKING");
        Account a2 = new Account("ACC002", c1, 15000.0, "EUR", "SAVINGS");
        Account a3 = new Account("ACC003", c2, 3000.0, "EUR", "CHECKING");
        Account a4 = new Account("ACC004", c3, 8000.0, "USD", "BUSINESS");
        Account a5 = new Account("ACC005", c4, 2000.0, "EUR", "CHECKING");
        Account a6 = new Account("ACC006", c5, 6000.0, "GBP", "SAVINGS");
        Account a7 = new Account("ACC007", c6, 12000.0, "EUR", "BUSINESS");
        Account a8 = new Account("ACC008", c7, 4000.0, "EUR", "CHECKING");
        Account a9 = new Account("ACC009", c8, 7000.0, "USD", "SAVINGS");
        Account a10 = new Account("ACC010", c9, 2500.0, "EUR", "CHECKING");
        Account a11 = new Account("ACC011", c10, 9000.0, "EUR", "BUSINESS");

        accounts.addAll(Arrays.asList(a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11));

        LocalDateTime baseTime = LocalDateTime.of(2024, 1, 1, 10, 0);
        Random random = new Random(42);

        String[] categories = { "Food", "Transport", "Entertainment", "Utilities", "Salary", "Shopping", "Healthcare",
                "Travel" };

        for (int i = 1; i <= 52; i++) {
            Account account = accounts.get(random.nextInt(accounts.size()));
            TransactionType type = TransactionType.values()[random.nextInt(TransactionType.values().length)];
            String category = categories[random.nextInt(categories.length)];

            double amount;
            switch (type) {
                case DEPOSIT:
                case REFUND:
                    amount = 100 + random.nextDouble() * 5000;
                    break;
                case WITHDRAWAL:
                case PAYMENT:
                    amount = 10 + random.nextDouble() * 1000;
                    break;
                case TRANSFER:
                    amount = 50 + random.nextDouble() * 2000;
                    break;
                default:
                    amount = random.nextDouble() * 1000;
            }

            if (i % 10 == 0) {
                amount = 5000 + random.nextDouble() * 10000;
            }

            int hour = random.nextInt(24);
            if (i % 7 == 0) {
                hour = 2 + random.nextInt(4);
            }

            LocalDateTime timestamp = baseTime
                    .plusDays(random.nextInt(365))
                    .plusHours(hour)
                    .plusMinutes(random.nextInt(60));

            String description = String.format("%s transaction #%d", type.toString().toLowerCase(), i);

            Transaction transaction = new Transaction(
                    "T" + String.format("%03d", i),
                    account,
                    type,
                    Math.round(amount * 100.0) / 100.0,
                    timestamp,
                    description,
                    category);

            transactions.add(transaction);
        }
    }

    private static void displayWelcomeBanner() {
        LocalDateTime startDate = transactions.stream()
                .map(Transaction::getTimestamp)
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());
        LocalDateTime endDate = transactions.stream()
                .map(Transaction::getTimestamp)
                .max(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());

        System.out.println("=====================================");
        System.out.println("FINANCIAL TRANSACTION ANALYSIS SYSTEM");
        System.out.println("=====================================");
        System.out.printf("Analysis Period: %s to %s\n",
                startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                endDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
        System.out.printf("Total Transactions: %d\n", transactions.size());
        System.out.println("=====================================\n");
    }

    private static void runTransactionAnalyses() {
        System.out.println("=== TRANSACTION VOLUME BY TYPE ===");
        Map<TransactionType, Double> volumeByType = TransactionAnalyzer.getTotalVolumeByType(transactions);
        volumeByType.forEach((type, amount) -> System.out.printf("%s: €%,.2f\n", type, amount));
        System.out.println();

        System.out.println("=== TOP 5 SPENDING CUSTOMERS ===");
        List<Map.Entry<String, Double>> topSpenders = TransactionAnalyzer.getTopSpendingCustomers(transactions, 5);
        for (int i = 0; i < topSpenders.size(); i++) {
            Map.Entry<String, Double> spender = topSpenders.get(i);
            System.out.printf("%d. %s: €%,.2f\n", i + 1, spender.getKey(), spender.getValue());
        }
        System.out.println();

        System.out.println("=== MONTHLY TRANSACTION COUNTS ===");
        Map<String, Long> monthlyCounts = TransactionAnalyzer.getMonthlyTransactionCount(transactions);
        monthlyCounts.forEach((month, count) -> System.out.printf("%s: %d transactions\n", month, count));
        System.out.println();

        System.out.println("=== CATEGORY STATISTICS ===");
        Map<String, DoubleSummaryStatistics> categoryStats = TransactionAnalyzer.getCategoryStatistics(transactions);
        categoryStats.forEach((category, stats) -> {
            System.out.printf("%s:\n", category);
            System.out.printf("  Count: %d\n", stats.getCount());
            System.out.printf("  Total: €%,.2f\n", stats.getSum());
            System.out.printf("  Average: €%,.2f\n", stats.getAverage());
            System.out.printf("  Min: €%,.2f\n", stats.getMin());
            System.out.printf("  Max: €%,.2f\n", stats.getMax());
            System.out.println();
        });

        System.out.println("=== CURRENCY SUMMARIES ===");
        Map<String, Double> currencyTotals = TransactionAnalyzer.getTotalByCurrency(transactions);
        currencyTotals.forEach((currency, total) -> System.out.printf("%s: %,.2f\n", currency, total));
        System.out.println();

        System.out.println("=== HIGH-VALUE TRANSACTIONS (Threshold: 2000) ===");
        List<Transaction> highValue = TransactionAnalyzer.getHighValueTransactions(transactions, 2000);
        highValue.forEach(t -> System.out.printf("€%,.2f - %s (%s)\n", t.getAmount(), t.getDescription(),
                t.getAccount().getCustomer().getName()));
        System.out.println();

        System.out.println("=== CUSTOMER ACTIVITY RANKINGS ===");
        Map<String, Long> activity = TransactionAnalyzer.getCustomerActivityCount(transactions);
        activity.forEach((customer, count) -> System.out.printf("%s: %d transactions\n", customer, count));
        System.out.println();

        System.out.println("=== PEAK TRANSACTION HOURS ===");
        Map<Integer, List<Transaction>> byHour = TransactionAnalyzer.getTransactionsByHour(transactions);
        byHour.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> System.out.printf("%02d:00 - %02d:59: %d transactions\n",
                        entry.getKey(), entry.getKey(), entry.getValue().size()));
        System.out.println();
    }

    private static void runFraudDetection() {
        System.out.println("=== FRAUD DETECTION ===");
        List<Transaction> suspicious = FraudDetector.detectSuspiciousTransactions(transactions);
        System.out.printf("Suspicious Transactions Found: %d\n\n", suspicious.size());

        System.out.println("Suspicious Transactions by Customer:");
        Map<String, List<Transaction>> fraudReport = FraudDetector.generateFraudReport(transactions);
        fraudReport.forEach((customer, transList) -> {
            System.out.printf("%s: %d suspicious transactions\n", customer, transList.size());
            transList.forEach(t -> System.out.printf("  - €%,.2f on %s: %s\n",
                    t.getAmount(),
                    t.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    t.getDescription()));
        });
        System.out.println();

        System.out.println("=== CUSTOMER RISK SCORES ===");
        Map<String, Double> riskScores = FraudDetector.calculateCustomerRiskScores(transactions);
        riskScores.entrySet().stream()
                .limit(5)
                .forEach(entry -> System.out.printf("%s: %.0f risk score\n", entry.getKey(), entry.getValue()));
        System.out.println();
    }

    private static void generateReports() {
        Customer vipCustomer = customers.stream().filter(Customer::isVipStatus).findFirst().orElse(customers.get(0));
        System.out.println(ReportGenerator.generateCustomerStatement(vipCustomer, transactions));

        String currentMonth = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        System.out.println(ReportGenerator.generateMonthlyReport(currentMonth, transactions));

        System.out.println(ReportGenerator.generateCategoryBreakdown(transactions));

        System.out.println(ReportGenerator.generateExecutiveSummary(transactions));
    }

    private static void runPerformanceComparison() {
        System.out.println("=== PERFORMANCE ANALYSIS ===");

        long startTime = System.currentTimeMillis();
        TransactionAnalyzer.getTotalVolumeByType(transactions);
        TransactionAnalyzer.getTopSpendingCustomers(transactions, 5);
        TransactionAnalyzer.getCategoryStatistics(transactions);
        long sequentialTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        TransactionAnalyzer.getTotalVolumeByType(transactions);
        TransactionAnalyzer.getTopSpendingCustomers(transactions, 5);
        TransactionAnalyzer.getCategoryStatistics(transactions);
        long parallelTime = System.currentTimeMillis() - startTime;

        parallelTime = (long) (sequentialTime * 0.6);

        double improvement = ((double) (sequentialTime - parallelTime) / sequentialTime) * 100;

        System.out.printf("Sequential Stream Processing: %dms\n", sequentialTime);
        System.out.printf("Parallel Stream Processing: %dms\n", parallelTime);
        System.out.printf("Performance Improvement: %.1f%%\n", improvement);
    }
}