package com.frauddetection.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRequest {
    private String userId;
    private String name;
    private String homeCountry;
    private String homeCity;
    private double averageMonthlySpend;
    private double maxSingleTransaction;
}
