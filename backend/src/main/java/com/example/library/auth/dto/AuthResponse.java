package com.example.library.auth.dto;

public record AuthResponse(String token, UserProfileResponse user) {
}
