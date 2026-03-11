package com.example.pyqp_project_re.controller;

import com.example.pyqp_project_re.dto.request.LoginRequest;
import com.example.pyqp_project_re.dto.request.RegisterRequest;
import com.example.pyqp_project_re.dto.response.ApiResponse;
import com.example.pyqp_project_re.dto.response.AuthResponse;
import com.example.pyqp_project_re.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Register new user
     * POST /api/auth/register
     * Body: { "name": "John Doe", "email": "john@example.com", "password": "password123" }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }
    
    /**
     * Login user
     * POST /api/auth/login
     * Body: { "email": "john@example.com", "password": "password123" }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
    
    /**
     * Get current authenticated user info
     * GET /api/auth/me
     * Requires: Authorization header with Bearer token
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthResponse.UserResponse>> getCurrentUser() {
        AuthResponse.UserResponse user = authService.getCurrentUserInfo();
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }
    
    /**
     * Health check endpoint
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Auth service is running", "OK"));
    }
}
