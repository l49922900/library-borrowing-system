package com.example.library.book.dto;

public record BookResponse(
        String isbn,
        String name,
        String author,
        String introduction,
        int totalInventoryCount,
        int availableInventoryCount
) {
}
