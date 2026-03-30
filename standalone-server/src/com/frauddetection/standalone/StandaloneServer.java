package com.frauddetection.standalone;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.Transaction;
import com.frauddetection.model.UserProfile;
import com.frauddetection.service.FraudDetectionService;
import com.frauddetection.service.UserService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Same REST API as the Spring app — only JDK required (javac + java). No Maven.
 */
public final class StandaloneServer {

    private StandaloneServer() {
    }

    public static void main(String[] args) throws IOException {
        UserService userService = new UserService();
        FraudDetectionService fraudDetectionService = new FraudDetectionService();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", exchange -> handle(exchange, userService, fraudDetectionService));
        server.setExecutor(null);
        server.start();

        System.out.println("Fraud Detection API running (JDK only, no Maven)");
        System.out.println("Base URL: http://localhost:8080/api");
        System.out.println("Start the React app separately: npm run dev in fraud-detection-ui");
    }

    private static void handle(HttpExchange ex, UserService userService,
                               FraudDetectionService fraudDetectionService) {
        try {
            String method = ex.getRequestMethod();
            String rawPath = ex.getRequestURI().getPath();
            String path = rawPath.endsWith("/") && rawPath.length() > 1
                    ? rawPath.substring(0, rawPath.length() - 1)
                    : rawPath;

            if ("OPTIONS".equals(method)) {
                cors(ex);
                ex.sendResponseHeaders(204, -1);
                return;
            }

            if (!path.startsWith("/api")) {
                sendJson(ex, 404, "{\"error\":\"Not found\"}");
                return;
            }

            // --- transactions ---
            if ("/api/transactions/analyze".equals(path) && "POST".equals(method)) {
                String body = readBody(ex);
                String userId = JsonHelper.extractString(body, "userId");
                if (userId == null || userId.isEmpty()) {
                    sendJson(ex, 400, JsonHelper.toJsonError("userId required"));
                    return;
                }
                double amount = JsonHelper.extractDouble(body, "amount", -1);
                String merchant = JsonHelper.extractStringLoose(body, "merchantCategory");
                String location = JsonHelper.extractStringLoose(body, "location");
                String country = JsonHelper.extractStringLoose(body, "country");
                String txnType = JsonHelper.extractStringLoose(body, "transactionType");
                if (amount < 0) {
                    sendJson(ex, 400, JsonHelper.toJsonError("amount required"));
                    return;
                }

                Optional<UserProfile> userOpt = userService.getUser(userId);
                if (userOpt.isEmpty()) {
                    sendJson(ex, 400, JsonHelper.toJsonError("User not found: " + userId));
                    return;
                }
                UserProfile user = userOpt.get();
                Transaction txn = new Transaction(userId, amount, merchant, location, country, txnType);
                user.addTransaction(txn);

                Optional<FraudAlert> alertOpt = fraudDetectionService.analyze(txn, user);
                double riskScore = alertOpt.map(a -> a.riskScore).orElse(0.0);

                if (alertOpt.isPresent()) {
                    FraudAlert alert = alertOpt.get();
                    userService.addAlert(alert);
                    String status;
                    String message;
                    if (alert.blocked) {
                        status = "BLOCKED";
                        message = "❌ CRITICAL FRAUD ALERT - TRANSACTION BLOCKED";
                    } else if (alert.getSeverity() == FraudAlert.Severity.HIGH) {
                        status = "FLAGGED";
                        message = "⚠️ HIGH RISK - TRANSACTION FLAGGED FOR REVIEW";
                    } else {
                        status = "MONITORING";
                        message = "📊 LOW/MEDIUM RISK - LOGGED FOR MONITORING";
                    }
                    sendJson(ex, 200, JsonHelper.toJsonTransactionResponse(
                            txn.getTransactionId(), status, message, alert, riskScore));
                } else {
                    sendJson(ex, 200, JsonHelper.toJsonTransactionResponse(
                            txn.getTransactionId(), "APPROVED",
                            "✅ APPROVED - Transaction passed all checks", null, riskScore));
                }
                return;
            }

            // --- alerts: /api/alerts/user/{userId} ---
            if (path.startsWith("/api/alerts/user/") && "GET".equals(method)) {
                String userId = path.substring("/api/alerts/user/".length());
                List<FraudAlert> list = userService.getAlerts(userId);
                sendJson(ex, 200, JsonHelper.toJsonAlerts(list));
                return;
            }

            // --- alerts: /api/alerts/{id}/status ---
            if (path.startsWith("/api/alerts/") && path.endsWith("/status") && "PUT".equals(method)) {
                String alertId = path.substring("/api/alerts/".length(), path.length() - "/status".length());
                if (alertId.startsWith("user")) {
                    sendJson(ex, 404, JsonHelper.toJsonError("Not found"));
                    return;
                }
                String q = ex.getRequestURI().getRawQuery();
                String statusVal = null;
                if (q != null) {
                    for (String part : q.split("&")) {
                        int eq = part.indexOf('=');
                        if (eq > 0) {
                            String k = URLDecoder.decode(part.substring(0, eq), StandardCharsets.UTF_8);
                            String v = URLDecoder.decode(part.substring(eq + 1), StandardCharsets.UTF_8);
                            if ("status".equals(k)) statusVal = v;
                        }
                    }
                }
                if (statusVal == null || statusVal.isEmpty()) {
                    sendJson(ex, 400, JsonHelper.toJsonError("status query parameter required"));
                    return;
                }
                try {
                    FraudAlert.AlertStatus st = FraudAlert.AlertStatus.valueOf(statusVal.toUpperCase());
                    for (FraudAlert alert : userService.getAllAlerts()) {
                        if (alert.getAlertId().equals(alertId)) {
                            alert.setStatus(st);
                            sendJson(ex, 200, JsonHelper.toJson(alert));
                            return;
                        }
                    }
                    sendJson(ex, 404, JsonHelper.toJsonError("Alert not found"));
                } catch (IllegalArgumentException e) {
                    sendJson(ex, 400, JsonHelper.toJsonError(e.getMessage()));
                }
                return;
            }

            // --- alerts: /api/alerts ---
            if ("/api/alerts".equals(path)) {
                if ("GET".equals(method)) {
                    sendJson(ex, 200, JsonHelper.toJsonAlerts(userService.getAllAlerts()));
                    return;
                }
                if ("DELETE".equals(method)) {
                    userService.clearAlerts();
                    sendJson(ex, 200, JsonHelper.toJsonMessage("message", "All alerts cleared"));
                    return;
                }
            }

            // --- users ---
            if ("/api/users".equals(path)) {
                if ("GET".equals(method)) {
                    sendJson(ex, 200, JsonHelper.toJsonUsers(userService.getAllUsers()));
                    return;
                }
                if ("POST".equals(method)) {
                    String body = readBody(ex);
                    try {
                        UserProfile u = parseUserFromJson(body);
                        UserProfile created = userService.createUser(
                                u.userId, u.name, u.homeCountry, u.homeCity,
                                u.averageMonthlySpend, u.maxSingleTransaction);
                        sendJson(ex, 200, JsonHelper.toJson(created));
                    } catch (IllegalArgumentException e) {
                        sendJson(ex, 400, JsonHelper.toJsonError(e.getMessage()));
                    }
                    return;
                }
            }

            if (path.startsWith("/api/users/")) {
                String userId = path.substring("/api/users/".length());
                if (userId.isEmpty() || userId.contains("/")) {
                    sendJson(ex, 404, JsonHelper.toJsonError("Not found"));
                    return;
                }
                if ("GET".equals(method)) {
                    Optional<UserProfile> u = userService.getUser(userId);
                    if (u.isPresent()) {
                        sendJson(ex, 200, JsonHelper.toJson(u.get()));
                    } else {
                        sendJson(ex, 404, JsonHelper.toJsonError("User not found"));
                    }
                    return;
                }
                if ("PUT".equals(method)) {
                    String body = readBody(ex);
                    String name = JsonHelper.extractStringLoose(body, "name");
                    String homeCountry = JsonHelper.extractStringLoose(body, "homeCountry");
                    String homeCity = JsonHelper.extractStringLoose(body, "homeCity");
                    double avg = JsonHelper.extractDouble(body, "averageMonthlySpend", 0);
                    double max = JsonHelper.extractDouble(body, "maxSingleTransaction", 0);
                    UserProfile updated = userService.updateUser(
                            userId, name, homeCountry, homeCity, avg, max);
                    sendJson(ex, 200, JsonHelper.toJson(updated));
                    return;
                }
            }

            sendJson(ex, 404, JsonHelper.toJsonError("Not found"));
        } catch (Exception e) {
            try {
                sendJson(ex, 500, JsonHelper.toJsonError(e.getMessage()));
            } catch (IOException ignored) {
            }
        } finally {
            ex.close();
        }
    }

    private static UserProfile parseUserFromJson(String body) {
        String userId = JsonHelper.extractString(body, "userId");
        String name = JsonHelper.extractStringLoose(body, "name");
        String homeCountry = JsonHelper.extractStringLoose(body, "homeCountry");
        String homeCity = JsonHelper.extractStringLoose(body, "homeCity");
        double avg = JsonHelper.extractDouble(body, "averageMonthlySpend", 0);
        double max = JsonHelper.extractDouble(body, "maxSingleTransaction", 0);
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId required");
        }
        UserProfile p = new UserProfile();
        p.userId = userId;
        p.name = name;
        p.homeCountry = homeCountry;
        p.homeCity = homeCity;
        p.averageMonthlySpend = avg;
        p.maxSingleTransaction = max;
        return p;
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            byte[] bytes = is.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private static void cors(HttpExchange ex) {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        cors(ex);
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }
}
