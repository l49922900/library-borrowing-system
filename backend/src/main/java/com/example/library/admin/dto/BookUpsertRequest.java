package com.example.library.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookUpsertRequest(
        @NotBlank
        @Size(max = 20)
        String isbn,

        @NotBlank
        @Size(max = 200)
        String name,

        @NotBlank
        @Size(max = 100)
        String author,

        @Size(max = 2000)
        String introduction
) {
}
