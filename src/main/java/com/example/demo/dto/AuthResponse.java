package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private boolean requiresOtp;
    private String email;
    private String message;
    private Object user;

    public AuthResponse(String token, Object user) {
        this.token = token;
        this.user = user;
    }
    
    public AuthResponse(boolean requiresOtp, String email, String message) {
        this.requiresOtp = requiresOtp;
        this.email = email;
        this.message = message;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public boolean isRequiresOtp() { return requiresOtp; }
    public void setRequiresOtp(boolean requiresOtp) { this.requiresOtp = requiresOtp; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Object getUser() { return user; }
    public void setUser(Object user) { this.user = user; }
}
