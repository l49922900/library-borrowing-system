package com.example.library.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InventoryCreateRequest(
        @NotBlank
        @Size(max = 20)
        String isbn,

        @NotBlank
        @Size(max = 20)
        String status
) {
}
