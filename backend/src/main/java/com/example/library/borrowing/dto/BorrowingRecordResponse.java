package com.example.library.borrowing.dto;

import java.time.LocalDateTime;

public record BorrowingRecordResponse(
        Long recordId,
        Long userId,
        Long inventoryId,
        String isbn,
        String bookName,
        LocalDateTime borrowingTime,
        LocalDateTime returnTime,
        String status
) {
}
