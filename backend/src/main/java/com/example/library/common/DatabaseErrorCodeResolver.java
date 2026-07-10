package com.example.library.common;

import org.springframework.dao.DataAccessException;

import java.util.List;

public final class DatabaseErrorCodeResolver {

    private static final List<String> KNOWN_CODES = List.of(
            "PHONE_ALREADY_EXISTS",
            "INVENTORY_NOT_FOUND",
            "BOOK_NOT_AVAILABLE",
            "USER_NOT_ACTIVE",
            "BORROWING_RECORD_NOT_FOUND",
            "RETURN_NOT_ALLOWED",
            "BORROWING_ALREADY_RETURNED",
            "BOOK_ALREADY_EXISTS",
            "BOOK_NOT_FOUND",
            "INVALID_INVENTORY_STATUS",
            "INVENTORY_HAS_ACTIVE_BORROWING"
    );

    private DatabaseErrorCodeResolver() {
    }

    public static String resolve(DataAccessException ex) {
        String message = ex.getMostSpecificCause() == null
                ? ex.getMessage()
                : ex.getMostSpecificCause().getMessage();

        if (message != null) {
            for (String code : KNOWN_CODES) {
                if (message.contains(code)) {
                    return code;
                }
            }
        }
        return "DATABASE_ERROR";
    }
}
