package com.frauddetection.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlert {
    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }
    public enum AlertStatus { PENDING, REVIEWED, CONFIRMED_FRAUD, FALSE_POSITIVE }

    private String alertId;
    private String transactionId;
    private String userId;
    private double riskScore;
    private Severity severity;
    private AlertStatus status;
    private List<String> reasons;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime alertTime;
    private boolean blocked;
    private String amount;
    private String location;
    private String merchantCategory;

    public FraudAlert(String transactionId, String userId, double riskScore) {
        this.alertId = "ALT-" + System.currentTimeMillis() % 100000;
        this.transactionId = transactionId;
        this.userId = userId;
        this.riskScore = riskScore;
        this.reasons = new ArrayList<>();
        this.alertTime = LocalDateTime.now();
        this.status = AlertStatus.PENDING;
        this.blocked = riskScore >= 80.0;

        if (riskScore >= 80) severity = Severity.CRITICAL;
        else if (riskScore >= 60) severity = Severity.HIGH;
        else if (riskScore >= 40) severity = Severity.MEDIUM;
        else severity = Severity.LOW;
    }

    public void addReason(String reason) {
        reasons.add(reason);
    }
}
