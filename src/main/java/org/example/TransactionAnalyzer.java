package org.example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class TransactionAnalyzer {
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static double calculateTotalBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        int count = 0;
        for (Transaction transaction : transactions) {
            LocalDate date = LocalDate.parse(transaction.getDate(), dateFormatter);
            String transactionMonthYear = date.format(DateTimeFormatter.ofPattern("MM-yyyy"));
            if (transactionMonthYear.equals(monthYear)) {
                count++;
            }
        }
        return count;
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return transactions.stream()
            .filter(t -> t.getAmount() < 0)
            .sorted(Comparator.comparing(Transaction::getAmount))
            .limit(10)
            .collect(Collectors.toList());
    }

    public static Map<String, Transaction> findMaxAndMinExpenseInPeriod(List<Transaction> transactions, String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate, dateFormatter), end = LocalDate.parse(endDate, dateFormatter);

        List<Transaction> expenses = transactions.stream()
            .filter(t -> t.getAmount() < 0)
            .filter(t -> {
                LocalDate d = LocalDate.parse(t.getDate(), dateFormatter);
                return !d.isBefore(start) && !d.isAfter(end);
            }).toList();

        Transaction minExp = expenses.stream().max(Comparator.comparingDouble(Transaction::getAmount)).stream().findFirst().orElse(null);
        Transaction maxExp = expenses.stream().min(Comparator.comparingDouble(Transaction::getAmount)).stream().findFirst().orElse(null);

        Map<String, Transaction> result = new HashMap<>();
        result.put("max", maxExp);
        result.put("min", minExp);

        return result;
    }

    public static Map<String, Map<String, Double>> calculateExpensesByCategoryAndMonth(List<Transaction> transactions) {
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MM-yyyy");
        Map<String, Map<String, Double>> result = new HashMap<>();

        for (Transaction t : transactions) {
            if (t.getAmount() < 0) {
                String monthKey = LocalDate.parse(t.getDate(), dateFormatter).format(monthFormatter);
                result.putIfAbsent(monthKey, new HashMap<>());
                Map<String, Double> categoryMap = result.get(monthKey);
                categoryMap.put(t.getDescription(),categoryMap.getOrDefault(t.getDescription(), 0.0) + (-t.getAmount()));
            }
        }

        return result;
    }
}
