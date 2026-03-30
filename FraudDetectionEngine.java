import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * FraudDetectionEngine
 * Core engine that evaluates every transaction using:
 *  1. Spending Pattern Analysis
 *  2. Location Anomaly Detection
 *  3. Velocity Checks (rapid successive transactions)
 *  4. Time-based Anomaly Detection
 *  5. Composite Risk Score Calculation
 */
public class FraudDetectionEngine {

    // Weight constants for risk score (must sum to 100)
    private static final double WEIGHT_AMOUNT       = 30.0;
    private static final double WEIGHT_LOCATION     = 25.0;
    private static final double WEIGHT_VELOCITY     = 20.0;
    private static final double WEIGHT_TIME         = 10.0;
    private static final double WEIGHT_CATEGORY     = 15.0;

    // Thresholds
    private static final int    VELOCITY_WINDOW_MIN = 10;   // minutes
    private static final int    VELOCITY_TXN_LIMIT  = 3;    // max transactions in window
    private static final double AMOUNT_SPIKE_FACTOR = 3.0;  // 3x avg = suspicious
    private static final double HIGH_RISK_THRESHOLD = 60.0;

    // High-risk merchant categories
    private static final List<String> HIGH_RISK_CATEGORIES = List.of(
            "GAMBLING", "CRYPTO", "WIRE_TRANSFER", "JEWELRY", "FOREX"
    );

    // High-risk countries
    private static final List<String> HIGH_RISK_COUNTRIES = List.of(
            "HighRiskA", "HighRiskB", "Sanctioned"
    );

    /**
     * Main entry point: analyze a transaction and return a FraudAlert (or empty if safe).
     */
    public Optional<FraudAlert> analyze(Transaction txn, UserProfile user) {
        double totalScore = 0.0;
        FraudAlert alert = new FraudAlert(txn.getTransactionId(), user.getUserId(), 0);

        // ── 1. SPENDING PATTERN CHECK ──────────────────────────────────────────
        double amountScore = analyzeSpendingPattern(txn, user, alert);
        totalScore += amountScore * (WEIGHT_AMOUNT / 100.0);

        // ── 2. LOCATION CHECK ──────────────────────────────────────────────────
        double locationScore = analyzeLocation(txn, user, alert);
        totalScore += locationScore * (WEIGHT_LOCATION / 100.0);

        // ── 3. VELOCITY CHECK ─────────────────────────────────────────────────
        double velocityScore = analyzeVelocity(txn, user, alert);
        totalScore += velocityScore * (WEIGHT_VELOCITY / 100.0);

        // ── 4. TIME ANOMALY CHECK ─────────────────────────────────────────────
        double timeScore = analyzeTimeAnomaly(txn, user, alert);
        totalScore += timeScore * (WEIGHT_TIME / 100.0);

        // ── 5. CATEGORY RISK CHECK ────────────────────────────────────────────
        double categoryScore = analyzeMerchantCategory(txn, alert);
        totalScore += categoryScore * (WEIGHT_CATEGORY / 100.0);

        // Cap score at 100
        totalScore = Math.min(totalScore, 100.0);

        // Build alert with final score
        FraudAlert finalAlert = new FraudAlert(txn.getTransactionId(), user.getUserId(), totalScore);
        finalAlert.getReasons().addAll(alert.getReasons());

        // Only return alert if risk is noteworthy
        if (totalScore >= HIGH_RISK_THRESHOLD || !alert.getReasons().isEmpty()) {
            return Optional.of(finalAlert);
        }
        return Optional.empty();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 1. SPENDING PATTERN ANALYSIS
    // ═══════════════════════════════════════════════════════════════════════════
    private double analyzeSpendingPattern(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        double amount = txn.getAmount();
        double recentAvg = user.getRecentAvgSpend(10);
        double maxHistoric = user.getMaxSingleTransaction();

        // Check if amount far exceeds user's average
        if (recentAvg > 0 && amount > recentAvg * AMOUNT_SPIKE_FACTOR) {
            double factor = amount / recentAvg;
            score += Math.min(70, factor * 15);
            alert.addReason(String.format(
                    "Amount ₹%.0f is %.1fx above recent average (₹%.0f)", amount, factor, recentAvg));
        }

        // Check if amount exceeds user's historical maximum
        if (amount > maxHistoric * 1.5) {
            score += 30;
            alert.addReason(String.format(
                    "Amount ₹%.0f exceeds historical max ₹%.0f by 50%%+", amount, maxHistoric));
        }

        // Round-number transactions are suspicious (e.g. exactly 10000, 50000)
        if (amount % 10000 == 0 && amount >= 10000) {
            score += 10;
            alert.addReason("Suspiciously round transaction amount: ₹" + (int) amount);
        }

        return Math.min(score, 100);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 2. LOCATION ANOMALY DETECTION
    // ═══════════════════════════════════════════════════════════════════════════
    private double analyzeLocation(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        String txnCountry = txn.getCountry();
        String txnCity    = txn.getLocation();

        boolean trustedCity    = user.getTrustedLocations().contains(txnCity);
        boolean trustedCountry = user.getTrustedLocations().contains(txnCountry);
        boolean homeCountry    = user.getHomeCountry().equalsIgnoreCase(txnCountry);

        // New country
        if (!homeCountry && !trustedCountry) {
            score += 50;
            alert.addReason("Transaction from unfamiliar country: " + txnCountry);
        }

        // New city (but known country)
        if (!trustedCity && homeCountry) {
            score += 20;
            alert.addReason("Transaction from new city: " + txnCity);
        }

        // High-risk country
        if (HIGH_RISK_COUNTRIES.contains(txnCountry)) {
            score += 40;
            alert.addReason("Transaction from high-risk/sanctioned country: " + txnCountry);
        }

        // Impossible travel check
        List<Transaction> recent = user.getRecentTransactions(3);
        if (!recent.isEmpty()) {
            Transaction last = recent.get(recent.size() - 1);
            if (!last.getCountry().equalsIgnoreCase(txnCountry)) {
                long minutesBetween = Duration.between(last.getTimestamp(), txn.getTimestamp()).toMinutes();
                if (minutesBetween < 60) { // 1 hour
                    score += 60;
                    alert.addReason(String.format(
                            "Impossible travel: %s → %s in %d minutes",
                            last.getCountry(), txnCountry, minutesBetween));
                }
            }
        }

        return Math.min(score, 100);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 3. VELOCITY CHECK (rapid transactions)
    // ═══════════════════════════════════════════════════════════════════════════
    private double analyzeVelocity(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        LocalDateTime windowStart = txn.getTimestamp().minusMinutes(VELOCITY_WINDOW_MIN);

        long recentCount = user.getTransactionHistory().stream()
                .filter(t -> t.getTimestamp().isAfter(windowStart))
                .count();

        if (recentCount >= VELOCITY_TXN_LIMIT) {
            score = Math.min(100, 30 + (recentCount - VELOCITY_TXN_LIMIT) * 15.0);
            alert.addReason(String.format(
                    "%d transactions in last %d minutes (velocity limit: %d)",
                    recentCount + 1, VELOCITY_WINDOW_MIN, VELOCITY_TXN_LIMIT));
        }

        // Duplicate amount detection
        double amount = txn.getAmount();
        long duplicates = user.getRecentTransactions(5).stream()
                .filter(t -> Math.abs(t.getAmount() - amount) < 0.01)
                .count();
        if (duplicates >= 2) {
            score += 25;
            alert.addReason("Duplicate transaction amount detected ₹" + amount + " (" + duplicates + " times)");
        }

        return Math.min(score, 100);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 4. TIME-BASED ANOMALY (unusual hour)
    // ═══════════════════════════════════════════════════════════════════════════
    private double analyzeTimeAnomaly(Transaction txn, UserProfile user, FraudAlert alert) {
        double score = 0.0;
        int hour = txn.getTimestamp().getHour();

        // Unusual hours: 1 AM - 5 AM
        if (hour >= 1 && hour <= 5) {
            score += 30;
            alert.addReason(String.format("Transaction at unusual hour: %02d:00", hour));
        }

        // Long inactivity followed by large transaction
        long inactiveHours = Duration.between(user.getLastActiveTime(), txn.getTimestamp()).toHours();
        if (inactiveHours > 72 && txn.getAmount() > user.getAverageMonthlySpend() * 0.3) {
            score += 20;
            alert.addReason(String.format(
                    "Large transaction after %d hours of inactivity", inactiveHours));
        }

        return Math.min(score, 100);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 5. MERCHANT CATEGORY RISK
    // ═══════════════════════════════════════════════════════════════════════════
    private double analyzeMerchantCategory(Transaction txn, FraudAlert alert) {
        double score = 0.0;
        String cat = txn.getMerchantCategory().toUpperCase();

        if (HIGH_RISK_CATEGORIES.contains(cat)) {
            score += 60;
            alert.addReason("High-risk merchant category: " + cat);
        }

        if ("ATM".equals(txn.getTransactionType()) && txn.getAmount() > 20000) {
            score += 30;
            alert.addReason("Large ATM withdrawal: ₹" + txn.getAmount());
        }

        return Math.min(score, 100);
    }
}
