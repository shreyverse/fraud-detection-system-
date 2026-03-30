package com.frauddetection.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserProfile {
    public String userId;
    public String name;
    public String homeCountry;
    public String homeCity;
    public double averageMonthlySpend;
    public double maxSingleTransaction;
    public List<Transaction> transactionHistory;
    public List<String> trustedLocations;
    public LocalDateTime lastActiveTime;

    public UserProfile() {
    }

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

    public List<Transaction> getRecentTransactions(int n) {
        int size = transactionHistory.size();
        if (size <= n) return new ArrayList<>(transactionHistory);
        return new ArrayList<>(transactionHistory.subList(size - n, size));
    }

    public double getRecentAvgSpend(int n) {
        List<Transaction> recent = getRecentTransactions(n);
        return recent.stream().mapToDouble(Transaction::getAmount).average().orElse(0);
    }

    public String getUserId() {
        return userId;
    }

    public String getHomeCountry() {
        return homeCountry;
    }

    public List<String> getTrustedLocations() {
        return trustedLocations;
    }

    public double getMaxSingleTransaction() {
        return maxSingleTransaction;
    }
}
