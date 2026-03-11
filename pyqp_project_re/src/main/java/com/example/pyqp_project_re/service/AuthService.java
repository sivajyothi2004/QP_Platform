package com.example.pyqp_project_re.service;

import com.example.pyqp_project_re.dto.request.LoginRequest;
import com.example.pyqp_project_re.dto.request.RegisterRequest;
import com.example.pyqp_project_re.dto.response.AuthResponse;
import com.example.pyqp_project_re.entity.User;
import com.example.pyqp_project_re.exception.BadRequestException;
import com.example.pyqp_project_re.exception.ResourceNotFoundException;
import com.example.pyqp_project_re.repository.UserRepository;
import com.example.pyqp_project_re.security.CustomUserDetails;
import com.example.pyqp_project_re.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    
    /**
     * Register new user
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validate password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }
        
        // Convert email to lowercase
        String email = request.getEmail().toLowerCase();
        
        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already in use");
        }
        
        // Validate email format (VIT AP specific)
        if (!isValidVitapEmail(email)) {
            throw new BadRequestException(
                "Invalid email format. Use: firstname.lastname@vitap.ac.in (faculty) or " +
                "name.regnumber@vitapstudent.ac.in (student). All lowercase."
            );
        }
        
        // Create new user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.USER);
        user.setActive(true);
        
        // Save user
        user = userRepository.save(user);
        
        // Generate token and return response
        return generateAuthResponse(user);
    }
    
    /**
     * Validate VIT AP email format
     */
    private boolean isValidVitapEmail(String email) {
        // Pattern: lowercase letters, dot, lowercase letters/numbers, @vitapstudent.ac.in or @vitap.ac.in
        String regex = "^[a-z]+\\.[a-z0-9]+@(vitapstudent\\.ac\\.in|vitap\\.ac\\.in)$";
        return email.matches(regex);
    }
    
    /**
     * Login user
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Convert email to lowercase
        String email = request.getEmail().toLowerCase();
        
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                email,
                request.getPassword()
            )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Get user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        
        // Generate token and return response
        return generateAuthResponse(user);
    }
    
    /**
     * Get currently authenticated user
     */
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("User not authenticated");
        }
        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        
        return userRepository.findByEmail(userDetails.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getEmail()));
    }
    
    /**
     * Get current user info as response DTO
     */
    @Transactional(readOnly = true)
    public AuthResponse.UserResponse getCurrentUserInfo() {
        User user = getCurrentUser();
        return AuthResponse.UserResponse.fromEntity(user);
    }
    
    /**
     * Generate auth response with token
     */
    private AuthResponse generateAuthResponse(User user) {
        String token = jwtTokenProvider.generateToken(user.getEmail());
        
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(AuthResponse.UserResponse.fromEntity(user))
                .build();
    }
}