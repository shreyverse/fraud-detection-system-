package com.frauddetection.controller;

import com.frauddetection.dto.TransactionRequest;
import com.frauddetection.dto.TransactionResponse;
import com.frauddetection.model.*;
import com.frauddetection.service.FraudDetectionService;
import com.frauddetection.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/transactions")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class TransactionController {

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private UserService userService;

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeTransaction(@RequestBody TransactionRequest request) {
        try {
            Optional<UserProfile> userOpt = userService.getUser(request.getUserId());
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse(
                        "User not found: " + request.getUserId()));
            }

            UserProfile user = userOpt.get();
            Transaction txn = new Transaction(
                    request.getUserId(),
                    request.getAmount(),
                    request.getMerchantCategory(),
                    request.getLocation(),
                    request.getCountry(),
                    request.getTransactionType()
            );

            user.addTransaction(txn);

            Optional<FraudAlert> alertOpt = fraudDetectionService.analyze(txn, user);

            TransactionResponse response = new TransactionResponse();
            response.setTransactionId(txn.getTransactionId());
            response.setRiskScore(alertOpt.map(FraudAlert::getRiskScore).orElse(0.0));

            if (alertOpt.isPresent()) {
                FraudAlert alert = alertOpt.get();
                userService.addAlert(alert);

                if (alert.isBlocked()) {
                    response.setStatus("BLOCKED");
                    response.setMessage("❌ CRITICAL FRAUD ALERT - TRANSACTION BLOCKED");
                } else if (alert.getSeverity() == FraudAlert.Severity.HIGH) {
                    response.setStatus("FLAGGED");
                    response.setMessage("⚠️ HIGH RISK - TRANSACTION FLAGGED FOR REVIEW");
                } else {
                    response.setStatus("MONITORING");
                    response.setMessage("📊 LOW/MEDIUM RISK - LOGGED FOR MONITORING");
                }
                response.setAlert(alert);
            } else {
                response.setStatus("APPROVED");
                response.setMessage("✅ APPROVED - Transaction passed all checks");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    static class ErrorResponse {
        public String error;

        public ErrorResponse(String error) {
            this.error = error;
        }
    }
}
