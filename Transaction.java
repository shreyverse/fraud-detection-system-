import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String transactionId;
    private String userId;
    private double amount;
    private String merchantCategory;
    private String location;
    private String country;
    private LocalDateTime timestamp;
    private String transactionType; // ONLINE, POS, ATM, TRANSFER

    public Transaction(String userId, double amount, String merchantCategory,
                       String location, String country, String transactionType) {
        this.transactionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.userId = userId;
        this.amount = amount;
        this.merchantCategory = merchantCategory;
        this.location = location;
        this.country = country;
        this.timestamp = LocalDateTime.now();
        this.transactionType = transactionType;
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getUserId() { return userId; }
    public double getAmount() { return amount; }
    public String getMerchantCategory() { return merchantCategory; }
    public String getLocation() { return location; }
    public String getCountry() { return country; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getTransactionType() { return transactionType; }

    @Override
    public String toString() {
        return String.format("[TXN-%s] User: %s | ₹%.2f | %s | %s, %s | %s",
                transactionId, userId, amount, merchantCategory, location, country, transactionType);
    }
}
