package com.example.library.book.dto;

import java.time.LocalDateTime;

public record InventoryResponse(
        Long inventoryId,
        String isbn,
        LocalDateTime storeTime,
        String status
) {
}
