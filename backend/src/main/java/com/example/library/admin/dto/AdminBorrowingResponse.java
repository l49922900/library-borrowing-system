package com.example.library.admin.dto;

import java.time.LocalDateTime;

public record AdminBorrowingResponse(
        Long recordId,
        Long userId,
        String phoneNumber,
        String userName,
        Long inventoryId,
        String isbn,
        String bookName,
        LocalDateTime borrowingTime,
        LocalDateTime returnTime,
        String status
) {
}
