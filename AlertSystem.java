import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * AlertSystem — handles displaying, logging, and managing all fraud alerts.
 * In production, this would integrate with SMS/Email/Push notification services.
 */
public class AlertSystem {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
    private List<FraudAlert> alertLog = new ArrayList<>();

    // ANSI colors
    private static final String RESET  = "\u001B[0m";
    private static final String RED    = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN  = "\u001B[32m";
    private static final String CYAN   = "\u001B[36m";
    private static final String WHITE  = "\u001B[97m";
    private static final String BOLD   = "\u001B[1m";
    private static final String BG_RED = "\u001B[41m";

    /**
     * Dispatch an alert — logs it, displays it, and simulates notifications.
     */
    public void dispatch(FraudAlert alert, Transaction txn, UserProfile user) {
        alertLog.add(alert);

        System.out.println();
        printSeparator();

        switch (alert.getSeverity()) {
            case CRITICAL -> dispatchCritical(alert, txn, user);
            case HIGH     -> dispatchHigh(alert, txn, user);
            case MEDIUM   -> dispatchMedium(alert, txn, user);
            case LOW      -> dispatchLow(alert, txn, user);
        }

        printSeparator();
        System.out.println();
    }

    private void dispatchCritical(FraudAlert alert, Transaction txn, UserProfile user) {
        System.out.println(BG_RED + BOLD + WHITE +
                "  🚨 CRITICAL FRAUD ALERT — TRANSACTION BLOCKED  " + RESET);
        System.out.println(RED + BOLD + "  Alert ID  : " + RESET + alert.getAlertId());
        System.out.println(RED + BOLD + "  User      : " + RESET + user.getName() + " (" + user.getUserId() + ")");
        System.out.println(RED + BOLD + "  TXN ID    : " + RESET + "TXN-" + txn.getTransactionId());
        System.out.println(RED + BOLD + "  Amount    : " + RESET + "₹" + String.format("%.2f", txn.getAmount()));
        System.out.println(RED + BOLD + "  Location  : " + RESET + txn.getLocation() + ", " + txn.getCountry());
        System.out.println(RED + BOLD + "  Category  : " + RESET + txn.getMerchantCategory());
        System.out.println(RED + BOLD + "  Risk Score: " + RESET + String.format("%.1f", alert.getRiskScore()) + " / 100");
        System.out.println(RED + BOLD + "  Time      : " + RESET + alert.getAlertTime().format(FMT));
        System.out.println(RED + BOLD + "  Status    : " + RESET + RED + "⛔ TRANSACTION BLOCKED" + RESET);
        System.out.println(RED + "  Reasons:");
        alert.getReasons().forEach(r -> System.out.println(RED + "    ► " + r + RESET));
        System.out.println();
        System.out.println(BOLD + "  📱 [SMS SENT]   Security alert sent to registered mobile" + RESET);
        System.out.println(BOLD + "  📧 [EMAIL SENT] Fraud alert email dispatched" + RESET);
        System.out.println(BOLD + "  🔔 [PUSH]       App notification triggered" + RESET);
        System.out.println(BOLD + "  📞 [AUTO-CALL]  Automated call initiated" + RESET);
    }

    private void dispatchHigh(FraudAlert alert, Transaction txn, UserProfile user) {
        System.out.println(RED + BOLD + "  ⚠️  HIGH RISK — TRANSACTION FLAGGED  " + RESET);
        System.out.println(RED  + "  Alert ID  : " + alert.getAlertId() + RESET);
        System.out.println(RED  + "  User      : " + user.getName() + " (" + user.getUserId() + ")" + RESET);
        System.out.println(RED  + "  TXN ID    : TXN-" + txn.getTransactionId() + RESET);
        System.out.println(RED  + "  Amount    : ₹" + String.format("%.2f", txn.getAmount()) + RESET);
        System.out.println(RED  + "  Location  : " + txn.getLocation() + ", " + txn.getCountry() + RESET);
        System.out.println(RED  + "  Risk Score: " + String.format("%.1f", alert.getRiskScore()) + " / 100" + RESET);
        System.out.println(RED  + "  Reasons:" + RESET);
        alert.getReasons().forEach(r -> System.out.println(RED + "    ► " + r + RESET));
        System.out.println();
        System.out.println(BOLD + "  📱 [SMS SENT]   High-risk activity alert sent" + RESET);
        System.out.println(BOLD + "  📧 [EMAIL SENT] Review required — email dispatched" + RESET);
    }

    private void dispatchMedium(FraudAlert alert, Transaction txn, UserProfile user) {
        System.out.println(YELLOW + BOLD + "  ⚡ MEDIUM RISK — REQUIRES REVIEW  " + RESET);
        System.out.println(YELLOW + "  Alert ID  : " + alert.getAlertId() + RESET);
        System.out.println(YELLOW + "  User      : " + user.getName() + RESET);
        System.out.println(YELLOW + "  TXN ID    : TXN-" + txn.getTransactionId() + RESET);
        System.out.println(YELLOW + "  Amount    : ₹" + String.format("%.2f", txn.getAmount()) + RESET);
        System.out.println(YELLOW + "  Risk Score: " + String.format("%.1f", alert.getRiskScore()) + " / 100" + RESET);
        System.out.println(YELLOW + "  Reasons:" + RESET);
        alert.getReasons().forEach(r -> System.out.println(YELLOW + "    ► " + r + RESET));
        System.out.println();
        System.out.println(BOLD + "  🔔 [PUSH] Unusual activity notification sent" + RESET);
    }

    private void dispatchLow(FraudAlert alert, Transaction txn, UserProfile user) {
        System.out.println(CYAN + BOLD + "  ℹ️  LOW RISK — LOGGED FOR MONITORING  " + RESET);
        System.out.println(CYAN + "  TXN-" + txn.getTransactionId() +
                " | ₹" + String.format("%.2f", txn.getAmount()) +
                " | Score: " + String.format("%.1f", alert.getRiskScore()) + RESET);
        alert.getReasons().forEach(r -> System.out.println(CYAN + "    ► " + r + RESET));
    }

    /**
     * Print a summary dashboard of all alerts processed so far.
     */
    public void printDashboard() {
        System.out.println("\n" + BOLD + "╔══════════════════════════════════════════════════════╗");
        System.out.println("║         FRAUD DETECTION — SESSION SUMMARY               ║");
        System.out.println("╚══════════════════════════════════════════════════════╝" + RESET);

        long critical = alertLog.stream().filter(a -> a.getSeverity() == FraudAlert.Severity.CRITICAL).count();
        long high     = alertLog.stream().filter(a -> a.getSeverity() == FraudAlert.Severity.HIGH).count();
        long medium   = alertLog.stream().filter(a -> a.getSeverity() == FraudAlert.Severity.MEDIUM).count();
        long low      = alertLog.stream().filter(a -> a.getSeverity() == FraudAlert.Severity.LOW).count();
        long blocked  = alertLog.stream().filter(FraudAlert::isBlocked).count();

        System.out.println(RED    + "  🚨 CRITICAL Alerts : " + critical + RESET);
        System.out.println(RED    + "  ⚠️  HIGH Alerts     : " + high + RESET);
        System.out.println(YELLOW + "  ⚡ MEDIUM Alerts   : " + medium + RESET);
        System.out.println(CYAN   + "  ℹ️  LOW Alerts      : " + low + RESET);
        System.out.println(BOLD   + "  ⛔ Transactions Blocked : " + blocked + RESET);
        System.out.println("  📋 Total Alerts Raised  : " + alertLog.size());

        if (!alertLog.isEmpty()) {
            double avgScore = alertLog.stream().mapToDouble(FraudAlert::getRiskScore).average().orElse(0);
            System.out.println(String.format("  📊 Average Risk Score   : %.1f / 100", avgScore));
        }
        System.out.println();
    }

    public void printSafe(Transaction txn) {
        System.out.println(GREEN + "  ✅ SAFE  TXN-" + txn.getTransactionId() +
                " | ₹" + String.format("%.2f", txn.getAmount()) +
                " | " + txn.getMerchantCategory() +
                " | " + txn.getLocation() + RESET);
    }

    private void printSeparator() {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    public List<FraudAlert> getAlertLog() { return alertLog; }
}
