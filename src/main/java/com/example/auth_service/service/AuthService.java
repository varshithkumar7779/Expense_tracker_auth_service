package com.example.auth_service.service;

import com.example.auth_service.dto.AuthResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.dto.UserProfileRequest;
import com.example.auth_service.model.AuthUser;
import com.example.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserServiceClient userServiceClient;

    public AuthResponse register(RegisterRequest req) {
        // Basic duplicate email check
        userRepository.findByEmail(req.getEmail()).ifPresent(u -> {
            throw new RuntimeException("Email already registered");
        });

        // Save auth user
        AuthUser user = AuthUser.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("USER")
                .build();

        user = userRepository.save(user);

        // Call user-service to create profile
        UserProfileRequest profileRequest = new UserProfileRequest();
        profileRequest.setAuthUserId(user.getId());
        profileRequest.setName(req.getName());
        profileRequest.setPhone(req.getPhone());
        profileRequest.setMonthlyLimit(req.getMonthlyLimit());
        profileRequest.setSavingsGoal(req.getSavingsGoal());

        userServiceClient.createUserProfile(profileRequest);

        // Generate JWT
        String token = jwtService.generateToken(user);

        return AuthResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .token(token)
                .build();
    }

public AuthResponse login(LoginRequest req) {
        // === ADD THIS DEBUGGING LINE ===
        System.out.println("Login attempt for email: " + req.getEmail());
        // =================================

        try {
            // This line throws the Bad credentials error if email/password is wrong
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            req.getEmail(),
                            req.getPassword()
                    )
            );
        } catch (Exception e) {
             // === ADD THIS DEBUGGING LINE ===
             System.err.println("Authentication Failed: " + e.getMessage());
             // =================================
             throw e; // Re-throw the original exception to return the 400 Bad Request
        }
        

        AuthUser user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        String token = jwtService.generateToken(user);

        return AuthResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .token(token)
                .build();
    }
}
