package com.frauddetection.standalone;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.Transaction;
import com.frauddetection.model.UserProfile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JsonHelper {
    private static final DateTimeFormatter ISO_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private JsonHelper() {
    }

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String formatDateTime(LocalDateTime t) {
        return t == null ? "null" : "\"" + ISO_LOCAL.format(t) + "\"";
    }

    public static String toJson(Transaction t) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"transactionId\":\"").append(escape(t.transactionId)).append("\",");
        sb.append("\"userId\":\"").append(escape(t.userId)).append("\",");
        sb.append("\"amount\":").append(t.amount).append(",");
        sb.append("\"merchantCategory\":\"").append(escape(t.merchantCategory)).append("\",");
        sb.append("\"location\":\"").append(escape(t.location)).append("\",");
        sb.append("\"country\":\"").append(escape(t.country)).append("\",");
        sb.append("\"timestamp\":").append(formatDateTime(t.timestamp)).append(",");
        sb.append("\"transactionType\":\"").append(escape(t.transactionType)).append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String toJson(UserProfile u) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"userId\":\"").append(escape(u.userId)).append("\",");
        sb.append("\"name\":\"").append(escape(u.name)).append("\",");
        sb.append("\"homeCountry\":\"").append(escape(u.homeCountry)).append("\",");
        sb.append("\"homeCity\":\"").append(escape(u.homeCity)).append("\",");
        sb.append("\"averageMonthlySpend\":").append(u.averageMonthlySpend).append(",");
        sb.append("\"maxSingleTransaction\":").append(u.maxSingleTransaction).append(",");
        sb.append("\"transactionHistory\":[");
        if (u.transactionHistory != null) {
            for (int i = 0; i < u.transactionHistory.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toJson(u.transactionHistory.get(i)));
            }
        }
        sb.append("],");
        sb.append("\"trustedLocations\":[");
        if (u.trustedLocations != null) {
            for (int i = 0; i < u.trustedLocations.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(escape(u.trustedLocations.get(i))).append("\"");
            }
        }
        sb.append("],");
        sb.append("\"lastActiveTime\":").append(formatDateTime(u.lastActiveTime));
        sb.append("}");
        return sb.toString();
    }

    public static String toJsonUsers(List<UserProfile> users) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < users.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(users.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toJson(FraudAlert a) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"alertId\":\"").append(escape(a.alertId)).append("\",");
        sb.append("\"transactionId\":\"").append(escape(a.transactionId)).append("\",");
        sb.append("\"userId\":\"").append(escape(a.userId)).append("\",");
        sb.append("\"riskScore\":").append(a.riskScore).append(",");
        sb.append("\"severity\":\"").append(a.severity != null ? a.severity.name() : "LOW").append("\",");
        sb.append("\"status\":\"").append(a.status != null ? a.status.name() : "PENDING").append("\",");
        sb.append("\"reasons\":[");
        if (a.reasons != null) {
            for (int i = 0; i < a.reasons.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(escape(a.reasons.get(i))).append("\"");
            }
        }
        sb.append("],");
        sb.append("\"alertTime\":").append(formatDateTime(a.alertTime)).append(",");
        sb.append("\"blocked\":").append(a.blocked).append(",");
        sb.append("\"amount\":\"").append(escape(a.amount)).append("\",");
        sb.append("\"location\":\"").append(escape(a.location)).append("\",");
        sb.append("\"merchantCategory\":\"").append(escape(a.merchantCategory)).append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String toJsonAlerts(List<FraudAlert> alerts) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < alerts.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(alerts.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toJsonTransactionResponse(String transactionId, String status, String message,
                                                   FraudAlert alert, double riskScore) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"transactionId\":\"").append(escape(transactionId)).append("\",");
        sb.append("\"status\":\"").append(escape(status)).append("\",");
        sb.append("\"message\":\"").append(escape(message)).append("\",");
        sb.append("\"riskScore\":").append(riskScore).append(",");
        if (alert != null) {
            sb.append("\"alert\":").append(toJson(alert));
        } else {
            sb.append("\"alert\":null");
        }
        sb.append("}");
        return sb.toString();
    }

    public static String toJsonError(String message) {
        return "{\"error\":\"" + escape(message) + "\"}";
    }

    public static String toJsonMessage(String field, String message) {
        return "{\"" + field + "\":\"" + escape(message) + "\"}";
    }

    public static String extractString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    public static double extractDouble(String json, String key, double defaultVal) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?[0-9]+\\.?[0-9]*(?:[eE][+-]?[0-9]+)?)");
        Matcher m = p.matcher(json);
        if (!m.find()) return defaultVal;
        try {
            return Double.parseDouble(m.group(1));
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    public static String extractStringLoose(String json, String key) {
        String v = extractString(json, key);
        return v != null ? v : "";
    }
}
