package com.frauddetection.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {
    private String userId;
    private String name;
    private String homeCountry;
    private String homeCity;
    private double averageMonthlySpend;
    private double maxSingleTransaction;
    private List<Transaction> transactionHistory;
    private List<String> trustedLocations;
    private LocalDateTime lastActiveTime;

    public UserProfile(String userId, String name, String homeCountry, String homeCity,
                       double averageMonthlySpend, double maxSingleTransaction) {
        this.userId = userId;
        this.name = name;
        this.homeCountry = homeCountry;
        this.homeCity = homeCity;
        this.averageMonthlySpend = averageMonthlySpend;
        this.maxSingleTransaction = maxSingleTransaction;
        this.transactionHistory = new ArrayList<>();
        this.trustedLocations = new ArrayList<>();
        this.lastActiveTime = LocalDateTime.now().minusDays(1);
        
        trustedLocations.add(homeCity);
        trustedLocations.add(homeCountry);
    }

    public void addTransaction(Transaction t) {
        transactionHistory.add(t);
        lastActiveTime = t.getTimestamp();
    }

    public void addTrustedLocation(String location) {
        if (!trustedLocations.contains(location)) {
            trustedLocations.add(location);
        }
    }

    public List<Transaction> getRecentTransactions(int n) {
        int size = transactionHistory.size();
        if (size <= n) return new ArrayList<>(transactionHistory);
        return new ArrayList<>(transactionHistory.subList(size - n, size));
    }

    public double getRecentAvgSpend(int n) {
        List<Transaction> recent = getRecentTransactions(n);
        return recent.stream().mapToDouble(Transaction::getAmount).average().orElse(0);
    }
}
