package com.example.library.borrowing;

import com.example.library.borrowing.dto.BorrowingRecordResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class BorrowingRepository {

    static final RowMapper<BorrowingRecordResponse> BORROWING_ROW_MAPPER = (rs, rowNum) -> new BorrowingRecordResponse(
            rs.getLong("record_id"),
            rs.getLong("user_id"),
            rs.getLong("inventory_id"),
            rs.getString("isbn"),
            rs.getString("book_name"),
            toLocalDateTime(rs.getTimestamp("borrowing_time")),
            toLocalDateTime(rs.getTimestamp("return_time")),
            rs.getString("status")
    );

    private final JdbcTemplate jdbcTemplate;

    public BorrowingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BorrowingRecordResponse borrow(Long userId, Long inventoryId) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_borrow_book ?, ?",
                BORROWING_ROW_MAPPER,
                userId,
                inventoryId
        );
    }

    public BorrowingRecordResponse returnBook(Long userId, Long recordId) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_return_book ?, ?",
                BORROWING_ROW_MAPPER,
                userId,
                recordId
        );
    }

    public List<BorrowingRecordResponse> findByUserId(Long userId) {
        return jdbcTemplate.query("EXEC dbo.sp_get_user_borrowings ?", BORROWING_ROW_MAPPER, userId);
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
