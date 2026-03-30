package com.frauddetection.model;

import java.time.LocalDateTime;

public class Transaction {
    public String transactionId;
    public String userId;
    public double amount;
    public String merchantCategory;
    public String location;
    public String country;
    public LocalDateTime timestamp;
    public String transactionType;

    public Transaction() {
    }

    public Transaction(String userId, double amount, String merchantCategory,
                       String location, String country, String transactionType) {
        this.transactionId = "TXN-" + Math.abs(System.nanoTime() % 1_000_000_000);
        this.userId = userId;
        this.amount = amount;
        this.merchantCategory = merchantCategory;
        this.location = location;
        this.country = country;
        this.timestamp = LocalDateTime.now();
        this.transactionType = transactionType;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getUserId() {
        return userId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMerchantCategory() {
        return merchantCategory;
    }

    public String getLocation() {
        return location;
    }

    public String getCountry() {
        return country;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getTransactionType() {
        return transactionType;
    }
}
