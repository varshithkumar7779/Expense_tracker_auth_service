package com.example.auth_service.service;

import com.example.auth_service.dto.UserProfileRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "user-service",
        url = "http://localhost:8082"
)
public interface UserServiceClient {

    @PostMapping("/user/create")
    void createUserProfile(@RequestBody UserProfileRequest request);

    @GetMapping("/user/{id}")
    UserProfileRequest getUserProfile(@PathVariable("id") Long id);
}