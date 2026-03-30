package com.frauddetection.controller;

import com.frauddetection.dto.UserProfileRequest;
import com.frauddetection.model.UserProfile;
import com.frauddetection.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserProfileRequest request) {
        try {
            UserProfile user = userService.createUser(
                    request.getUserId(),
                    request.getName(),
                    request.getHomeCountry(),
                    request.getHomeCity(),
                    request.getAverageMonthlySpend(),
                    request.getMaxSingleTransaction()
            );
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getUser(@PathVariable String userId) {
        Optional<UserProfile> user = userService.getUser(userId);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<UserProfile>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable String userId, @RequestBody UserProfileRequest request) {
        try {
            UserProfile user = userService.updateUser(
                    userId,
                    request.getName(),
                    request.getHomeCountry(),
                    request.getHomeCity(),
                    request.getAverageMonthlySpend(),
                    request.getMaxSingleTransaction()
            );
            return ResponseEntity.ok(user);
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
