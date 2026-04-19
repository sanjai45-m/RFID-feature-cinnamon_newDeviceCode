package com.UHF.scanlable.api.login;

// LoginRequest.java
public class LoginRequest {
    private String UserIdentifier;
    private String Password;

    public LoginRequest(String UserIdentifier, String password) {
        this.UserIdentifier = UserIdentifier;
        this.Password = password;
    }

    // Getters and Setters
}
