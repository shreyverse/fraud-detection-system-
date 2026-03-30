package com.frauddetection.dto;

import com.frauddetection.model.FraudAlert;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private String transactionId;
    private String status; // APPROVED, FLAGGED, BLOCKED
    private String message;
    private FraudAlert alert;
    private double riskScore;
}
