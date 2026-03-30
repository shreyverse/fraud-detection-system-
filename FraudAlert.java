import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FraudAlert {

    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }
    public enum AlertStatus { PENDING, REVIEWED, CONFIRMED_FRAUD, FALSE_POSITIVE }

    private String alertId;
    private String transactionId;
    private String userId;
    private double riskScore;          // 0.0 - 100.0
    private Severity severity;
    private AlertStatus status;
    private List<String> reasons;
    private LocalDateTime alertTime;
    private boolean isBlocked;

    public FraudAlert(String transactionId, String userId, double riskScore) {
        this.alertId = "ALT-" + System.currentTimeMillis() % 100000;
        this.transactionId = transactionId;
        this.userId = userId;
        this.riskScore = riskScore;
        this.reasons = new ArrayList<>();
        this.alertTime = LocalDateTime.now();
        this.status = AlertStatus.PENDING;
        this.isBlocked = riskScore >= 80.0;

        // Assign severity
        if (riskScore >= 80) severity = Severity.CRITICAL;
        else if (riskScore >= 60) severity = Severity.HIGH;
        else if (riskScore >= 40) severity = Severity.MEDIUM;
        else severity = Severity.LOW;
    }

    public void addReason(String reason) { reasons.add(reason); }

    // Getters
    public String getAlertId() { return alertId; }
    public String getTransactionId() { return transactionId; }
    public String getUserId() { return userId; }
    public double getRiskScore() { return riskScore; }
    public Severity getSeverity() { return severity; }
    public AlertStatus getStatus() { return status; }
    public List<String> getReasons() { return reasons; }
    public LocalDateTime getAlertTime() { return alertTime; }
    public boolean isBlocked() { return isBlocked; }
    public void setStatus(AlertStatus status) { this.status = status; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("┌─── FRAUD ALERT [%s] ───────────────────────────┐%n", alertId));
        sb.append(String.format("│  Transaction : TXN-%s%n", transactionId));
        sb.append(String.format("│  User        : %s%n", userId));
        sb.append(String.format("│  Risk Score  : %.1f / 100%n", riskScore));
        sb.append(String.format("│  Severity    : %s%n", severity));
        sb.append(String.format("│  Blocked     : %s%n", isBlocked ? "YES ⛔" : "NO ✅"));
        sb.append(String.format("│  Time        : %s%n", alertTime.toString().substring(0, 19)));
        sb.append("│  Reasons:%n");
        for (String r : reasons) {
            sb.append(String.format("│    ⚠ %s%n", r));
        }
        sb.append("└─────────────────────────────────────────────────┘");
        return sb.toString();
    }
}
