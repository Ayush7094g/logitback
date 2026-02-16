package com.example.logitrack.service;

import com.example.logitrack.dto.AuthResponse;
import com.example.logitrack.dto.LoginRequest;
import com.example.logitrack.dto.RegisterRequest;
import com.example.logitrack.entity.User;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.UserRepository;
import com.example.logitrack.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // Defined in SecurityConfig (Step 4)

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager; // Defined in SecurityConfig (Step 4)

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Hash password
        user.setRole(request.getRole());

        User savedUser = userRepository.save(user);

        String token = jwtUtil.generateToken(savedUser.getEmail());
        return new AuthResponse(token, savedUser.getRole(), savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        // Fetch user first to give better error messages
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        try {
            // Authenticate the user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            // Generate JWT
            String token = jwtUtil.generateToken(user.getEmail());

            return new AuthResponse(token, user.getRole(), user.getId(), user.getName(), user.getEmail());
        } catch (Exception e) {
            System.out.println("Login Error: " + e.getMessage());
            throw new RuntimeException("Invalid email or password");
        }
    }

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}