package com.frauddetection.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FraudAlert {
    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }
    public enum AlertStatus { PENDING, REVIEWED, CONFIRMED_FRAUD, FALSE_POSITIVE }

    public String alertId;
    public String transactionId;
    public String userId;
    public double riskScore;
    public Severity severity;
    public AlertStatus status;
    public List<String> reasons;
    public LocalDateTime alertTime;
    public boolean blocked;
    public String amount;
    public String location;
    public String merchantCategory;

    public FraudAlert() {
    }

    public FraudAlert(String transactionId, String userId, double riskScore) {
        this.alertId = "ALT-" + System.currentTimeMillis() % 100_000;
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

    public List<String> getReasons() {
        return reasons;
    }

    public String getAlertId() {
        return alertId;
    }

    public String getUserId() {
        return userId;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public FraudAlert.Severity getSeverity() {
        return severity;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public AlertStatus getStatus() {
        return status;
    }
}
