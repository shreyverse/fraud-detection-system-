package com.frauddetection.service;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.Transaction;
import com.frauddetection.model.UserProfile;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public class FraudDetectionService {

    private static final double WEIGHT_AMOUNT = 30.0;
    private static final double WEIGHT_LOCATION = 25.0;
    private static final double WEIGHT_VELOCITY = 20.0;
    private static final double WEIGHT_TIME = 10.0;
    private static final double WEIGHT_CATEGORY = 15.0;

    private static final int VELOCITY_WINDOW_MIN = 10;
    private static final int VELOCITY_TXN_LIMIT = 3;
    private static final double AMOUNT_SPIKE_FACTOR = 3.0;
    private static final double HIGH_RISK_THRESHOLD = 60.0;

    private static final List<String> HIGH_RISK_CATEGORIES = List.of(
            "GAMBLING", "CRYPTO", "WIRE_TRANSFER", "JEWELRY", "FOREX"
    );

    private static final List<String> HIGH_RISK_COUNTRIES = List.of(
            "HighRiskA", "HighRiskB", "Sanctioned"
    );

    public Optional<FraudAlert> analyze(Transaction txn, UserProfile user) {
        double totalScore = 0.0;
        FraudAlert alert = new FraudAlert(txn.getTransactionId(), user.getUserId(), 0);

        double amountScore = analyzeSpendingPattern(txn, user, alert);
        totalScore += amountScore * (WEIGHT_AMOUNT / 100.0);

        double locationScore = analyzeLocation(txn, user, alert);
        totalScore += locationScore * (WEIGHT_LOCATION / 100.0);

        double velocityScore = analyzeVelocity(txn, user, alert);
        totalScore += velocityScore * (WEIGHT_VELOCITY / 100.0);

        double timeScore = analyzeTimeAnomaly(txn, user, alert);
        totalScore += timeScore * (WEIGHT_TIME / 100.0);

        double categoryScore = analyzeMerchantCategory(txn, alert);
        totalScore += categoryScore * (WEIGHT_CATEGORY / 100.0);

        totalScore = Math.min(totalScore, 100.0);

        FraudAlert finalAlert = new FraudAlert(txn.getTransactionId(), user.getUserId(), totalScore);
        finalAlert.getReasons().addAll(alert.getReasons());
        finalAlert.amount = String.format("₹%.2f", txn.getAmount());
        finalAlert.location = txn.getLocation() + ", " + txn.getCountry();
        finalAlert.merchantCategory = txn.getMerchantCategory();

        if (totalScore >= HIGH_RISK_THRESHOLD || !alert.getReasons().isEmpty()) {
            return Optional.of(finalAlert);
        }
        return Optional.empty();
    }

    private double analyzeSpendingPattern(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        double amount = txn.getAmount();
        double recentAvg = user.getRecentAvgSpend(10);
        double maxHistoric = user.getMaxSingleTransaction();

        if (recentAvg > 0 && amount > recentAvg * AMOUNT_SPIKE_FACTOR) {
            double factor = amount / recentAvg;
            score += Math.min(70, factor * 15);
            alert.addReason(String.format("Amount ₹%.0f is %.1fx above recent average (₹%.0f)",
                    amount, factor, recentAvg));
        }

        if (amount > maxHistoric * 1.5) {
            score += 30;
            alert.addReason(String.format("Amount ₹%.0f exceeds historical max ₹%.0f by 50%%+",
                    amount, maxHistoric));
        }

        if (amount % 10000 == 0 && amount >= 10000) {
            score += 10;
            alert.addReason("Suspiciously round transaction amount: ₹" + (int) amount);
        }

        return Math.min(score, 100);
    }

    private double analyzeLocation(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        String txnCountry = txn.getCountry();
        String txnCity = txn.getLocation();

        boolean trustedCity = user.getTrustedLocations().contains(txnCity);
        boolean trustedCountry = user.getTrustedLocations().contains(txnCountry);
        boolean homeCountry = user.getHomeCountry().equalsIgnoreCase(txnCountry);

        if (!homeCountry && !trustedCountry) {
            score += 50;
            alert.addReason("Transaction from unfamiliar country: " + txnCountry);
        }

        if (!trustedCity && homeCountry) {
            score += 20;
            alert.addReason("Transaction from new city: " + txnCity);
        }

        if (HIGH_RISK_COUNTRIES.contains(txnCountry)) {
            score += 40;
            alert.addReason("Transaction from high-risk/sanctioned country: " + txnCountry);
        }

        List<Transaction> recent = user.getRecentTransactions(3);
        if (!recent.isEmpty()) {
            Transaction last = recent.get(recent.size() - 1);
            if (!last.getCountry().equalsIgnoreCase(txnCountry)) {
                long minutesBetween = Duration.between(last.getTimestamp(), txn.getTimestamp()).toMinutes();
                if (minutesBetween < 60) {
                    score += 35;
                    alert.addReason("Impossible travel: " + last.getCountry() + " → " + txnCountry +
                            " in " + minutesBetween + " minutes");
                }
            }
        }

        return Math.min(score, 100);
    }

    private double analyzeVelocity(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        List<Transaction> recent = user.getRecentTransactions(20);

        long txnsInWindow = recent.stream()
                .filter(t -> Duration.between(t.getTimestamp(), txn.getTimestamp()).toMinutes() < VELOCITY_WINDOW_MIN)
                .count();

        if (txnsInWindow > VELOCITY_TXN_LIMIT) {
            score = (txnsInWindow - VELOCITY_TXN_LIMIT) * 15;
            alert.addReason((txnsInWindow) + " transactions in last " + VELOCITY_WINDOW_MIN +
                    " minutes (velocity limit: " + VELOCITY_TXN_LIMIT + ")");
        }

        return Math.min(score, 100);
    }

    private double analyzeTimeAnomaly(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        int hour = txn.getTimestamp().getHour();

        if (hour >= 22 || hour <= 4) {
            score += 25;
            alert.addReason("Transaction at unusual hour: " + String.format("%02d:00", hour));
        }

        return score;
    }

    private double analyzeMerchantCategory(Transaction txn, FraudAlert alert) {
        if (HIGH_RISK_CATEGORIES.contains(txn.getMerchantCategory())) {
            alert.addReason("High-risk merchant category: " + txn.getMerchantCategory());
            return 50;
        }
        return 0;
    }
}
