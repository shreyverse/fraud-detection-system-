import java.time.LocalDateTime;
import java.util.*;

public class UserProfile {
    private String userId;
    private String name;
    private String homeCountry;
    private String homeCity;
    private double averageMonthlySpend;
    private double maxSingleTransaction;
    private List<Transaction> transactionHistory;
    private List<String> trustedLocations;
    private Map<String, Double> categorySpendMap; // category -> avg spend
    private LocalDateTime lastActiveTime;

    public UserProfile(String userId, String name, String homeCountry, String homeCity,
                       double averageMonthlySpend, double maxSingleTransaction) {
        this.userId = userId;
        this.name = name;
        this.homeCountry = homeCountry;
        this.homeCity = homeCity;
        this.averageMonthlySpend = averageMonthlySpend;
        this.maxSingleTransaction = maxSingleTransaction;
        this.transactionHistory = new ArrayList<>();
        this.trustedLocations = new ArrayList<>();
        this.categorySpendMap = new HashMap<>();
        this.lastActiveTime = LocalDateTime.now().minusDays(1);

        // Default trusted locations
        trustedLocations.add(homeCity);
        trustedLocations.add(homeCountry);
    }

    public void addTransaction(Transaction t) {
        transactionHistory.add(t);
        lastActiveTime = t.getTimestamp();
        // Update category map
        categorySpendMap.merge(t.getMerchantCategory(), t.getAmount(),
                (old, newVal) -> (old + newVal) / 2.0);
    }

    public void addTrustedLocation(String location) {
        trustedLocations.add(location);
    }

    // Get last N transactions
    public List<Transaction> getRecentTransactions(int n) {
        int size = transactionHistory.size();
        if (size <= n) return new ArrayList<>(transactionHistory);
        return new ArrayList<>(transactionHistory.subList(size - n, size));
    }

    // Calculate average spend in last N transactions
    public double getRecentAvgSpend(int n) {
        List<Transaction> recent = getRecentTransactions(n);
        return recent.stream().mapToDouble(Transaction::getAmount).average().orElse(0);
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getHomeCountry() { return homeCountry; }
    public String getHomeCity() { return homeCity; }
    public double getAverageMonthlySpend() { return averageMonthlySpend; }
    public double getMaxSingleTransaction() { return maxSingleTransaction; }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }
    public List<String> getTrustedLocations() { return trustedLocations; }
    public Map<String, Double> getCategorySpendMap() { return categorySpendMap; }
    public LocalDateTime getLastActiveTime() { return lastActiveTime; }
}
