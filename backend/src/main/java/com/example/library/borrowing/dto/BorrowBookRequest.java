package com.example.library.borrowing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BorrowBookRequest(
        @NotNull
        @Positive
        Long inventoryId
) {
}
