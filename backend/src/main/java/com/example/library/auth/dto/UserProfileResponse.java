package com.example.library.auth.dto;

public record UserProfileResponse(
        Long userId,
        String phoneNumber,
        String userName,
        String role
) {
}
