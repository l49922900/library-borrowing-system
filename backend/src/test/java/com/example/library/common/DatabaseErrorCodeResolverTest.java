package com.example.library.common;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseErrorCodeResolverTest {

    @Test
    void resolveShouldReturnKnownDatabaseErrorCode() {
        var exception = new DataIntegrityViolationException(
                "Procedure failed",
                new RuntimeException("BOOK_NOT_AVAILABLE")
        );

        String code = DatabaseErrorCodeResolver.resolve(exception);

        assertThat(code).isEqualTo("BOOK_NOT_AVAILABLE");
    }

    @Test
    void resolveShouldReturnDatabaseErrorWhenCodeIsUnknown() {
        var exception = new DataIntegrityViolationException(
                "Procedure failed",
                new RuntimeException("Unknown SQL Server error")
        );

        String code = DatabaseErrorCodeResolver.resolve(exception);

        assertThat(code).isEqualTo("DATABASE_ERROR");
    }
}
