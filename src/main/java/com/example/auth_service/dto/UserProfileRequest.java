package com.example.auth_service.dto;

import lombok.Data;

@Data
public class UserProfileRequest {
    private Long authUserId;
    private String name;
    private String phone;
    private Double monthlyLimit;
    private Double savingsGoal;
}
