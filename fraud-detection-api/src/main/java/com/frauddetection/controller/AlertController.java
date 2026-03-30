package com.frauddetection.controller;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alerts")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AlertController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<FraudAlert>> getAllAlerts() {
        return ResponseEntity.ok(userService.getAllAlerts());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FraudAlert>> getUserAlerts(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getAlerts(userId));
    }

    @PutMapping("/{alertId}/status")
    public ResponseEntity<?> updateAlertStatus(@PathVariable String alertId, 
                                               @RequestParam String status) {
        try {
            FraudAlert.AlertStatus alertStatus = FraudAlert.AlertStatus.valueOf(status.toUpperCase());
            List<FraudAlert> alerts = userService.getAllAlerts();
            for (FraudAlert alert : alerts) {
                if (alert.getAlertId().equals(alertId)) {
                    alert.setStatus(alertStatus);
                    return ResponseEntity.ok(alert);
                }
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<?> clearAlerts() {
        userService.clearAlerts();
        return ResponseEntity.ok(new SuccessResponse("All alerts cleared"));
    }

    static class ErrorResponse {
        public String error;

        public ErrorResponse(String error) {
            this.error = error;
        }
    }

    static class SuccessResponse {
        public String message;

        public SuccessResponse(String message) {
            this.message = message;
        }
    }
}
