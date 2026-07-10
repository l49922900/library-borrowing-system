package com.example.library.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank
        @Pattern(regexp = "^09\\d{8}$", message = "must be a Taiwan mobile number")
        String phoneNumber,

        @NotBlank
        @Size(max = 64)
        String password
) {
}
