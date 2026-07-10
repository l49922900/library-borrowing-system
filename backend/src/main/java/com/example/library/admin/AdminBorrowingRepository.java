package com.example.library.admin;

import com.example.library.admin.dto.AdminBorrowingResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class AdminBorrowingRepository {

    private static final RowMapper<AdminBorrowingResponse> ROW_MAPPER = (rs, rowNum) -> new AdminBorrowingResponse(
            rs.getLong("record_id"),
            rs.getLong("user_id"),
            rs.getString("phone_number"),
            rs.getString("user_name"),
            rs.getLong("inventory_id"),
            rs.getString("isbn"),
            rs.getString("book_name"),
            toLocalDateTime(rs.getTimestamp("borrowing_time")),
            toLocalDateTime(rs.getTimestamp("return_time")),
            rs.getString("status")
    );

    private final JdbcTemplate jdbcTemplate;

    public AdminBorrowingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AdminBorrowingResponse> findBorrowings(String phoneNumber, String isbn, Long inventoryId, String status) {
        return jdbcTemplate.query(
                "EXEC dbo.sp_admin_get_borrowings ?, ?, ?, ?",
                ROW_MAPPER,
                blankToNull(phoneNumber),
                blankToNull(isbn),
                inventoryId,
                blankToNull(status)
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
