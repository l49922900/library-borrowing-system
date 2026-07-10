package com.example.library.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InventoryStatusUpdateRequest(
        @NotBlank
        @Size(max = 20)
        String status
) {
}
