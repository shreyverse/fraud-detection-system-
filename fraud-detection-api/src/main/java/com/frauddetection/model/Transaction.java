package com.frauddetection.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private String transactionId;
    private String userId;
    private double amount;
    private String merchantCategory;
    private String location;
    private String country;
    private LocalDateTime timestamp;
    private String transactionType; // ONLINE, POS, ATM, WIRE_TRANSFER

    public Transaction(String userId, double amount, String merchantCategory,
                       String location, String country, String transactionType) {
        this.transactionId = "TXN-" + System.nanoTime() % 1000000000;
        this.userId = userId;
        this.amount = amount;
        this.merchantCategory = merchantCategory;
        this.location = location;
        this.country = country;
        this.timestamp = LocalDateTime.now();
        this.transactionType = transactionType;
    }
}
