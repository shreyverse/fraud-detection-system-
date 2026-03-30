package com.frauddetection.service;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.UserProfile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserService {
    private final Map<String, UserProfile> userDatabase = new HashMap<>();
    private final List<FraudAlert> alertHistory = new ArrayList<>();

    public UserProfile createUser(String userId, String name, String homeCountry, String homeCity,
                                  double avgMonthlySpend, double maxTransaction) {
        UserProfile profile = new UserProfile(userId, name, homeCountry, homeCity, avgMonthlySpend, maxTransaction);
        userDatabase.put(userId, profile);
        return profile;
    }

    public Optional<UserProfile> getUser(String userId) {
        return Optional.ofNullable(userDatabase.get(userId));
    }

    public UserProfile updateUser(String userId, String name, String homeCountry, String homeCity,
                                  double avgMonthlySpend, double maxTransaction) {
        UserProfile profile = new UserProfile(userId, name, homeCountry, homeCity, avgMonthlySpend, maxTransaction);
        userDatabase.put(userId, profile);
        return profile;
    }

    public List<UserProfile> getAllUsers() {
        return new ArrayList<>(userDatabase.values());
    }

    public void addAlert(FraudAlert alert) {
        alertHistory.add(alert);
    }

    public List<FraudAlert> getAlerts(String userId) {
        return alertHistory.stream()
                .filter(a -> a.getUserId().equals(userId))
                .toList();
    }

    public List<FraudAlert> getAllAlerts() {
        return new ArrayList<>(alertHistory);
    }

    public void clearAlerts() {
        alertHistory.clear();
    }
}
