package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole() != null ? request.getRole() : "tourist");

        // Guide specific
        if ("guide".equals(user.getRole())) {
            user.setLocation(request.getLocation());
            user.setState(request.getState());
            user.setLanguages(request.getLanguages());
            user.setExperience(request.getExperience());
            user.setPricePerDay(request.getPricePerDay());
            user.setBio(request.getBio());
        }

        userRepository.save(user);
        
        // Auto-login upon registration
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String jwt = jwtUtil.generateToken(userDetails);
        user.setPassword(null);
        
        return ResponseEntity.ok(new AuthResponse(jwt, user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            // If valid, generate JWT directly
            Optional<User> optUser = userRepository.findByEmail(request.getEmail());
            if (optUser.isPresent()) {
                User user = optUser.get();
                CustomUserDetails userDetails = new CustomUserDetails(user);
                String jwt = jwtUtil.generateToken(userDetails);
                
                // Don't leak hashed password
                user.setPassword(null);
                
                return ResponseEntity.ok(new AuthResponse(jwt, user));
            }
            return ResponseEntity.badRequest().body("User not found");

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpRequest request) {
        Optional<User> optUser = userRepository.findByEmail(request.getEmail());
        if (optUser.isPresent()) {
            User user = optUser.get();
            if (user.getCurrentOtp() != null && user.getCurrentOtp().equals(request.getOtp())) {
                if (user.getOtpExpiryTime() != null && user.getOtpExpiryTime() < System.currentTimeMillis()) {
                    return ResponseEntity.status(400).body("OTP has expired");
                }
                
                // Clear OTP
                user.setCurrentOtp(null);
                user.setOtpExpiryTime(null);
                userRepository.save(user);

                // Generate JWT
                CustomUserDetails userDetails = new CustomUserDetails(user);
                String jwt = jwtUtil.generateToken(userDetails);
                
                // Don't leak hashed password
                user.setPassword(null);
                
                return ResponseEntity.ok(new AuthResponse(jwt, user));
            } else {
                return ResponseEntity.status(400).body("Invalid OTP");
            }
        }
        return ResponseEntity.badRequest().body("User not found");
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId()).orElse(null);
        if (user != null) {
             user.setPassword(null); // hide password
             return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/guides")
    public ResponseEntity<?> getGuides() {
        java.util.List<User> guides = userRepository.findByRole("guide");
        // Hide passwords
        guides.forEach(u -> u.setPassword(null));
        return ResponseEntity.ok(guides);
    }
}
