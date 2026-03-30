package com.frauddetection.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    private String userId;
    private double amount;
    private String merchantCategory;
    private String location;
    private String country;
    private String transactionType;
}
