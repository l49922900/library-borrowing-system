package com.example.library.auth;

import java.time.LocalDateTime;

public record UserAccount(
        Long userId,
        String phoneNumber,
        String passwordHash,
        String userName,
        String role,
        String status,
        LocalDateTime registrationTime,
        LocalDateTime lastLoginTime
) {
}
