package com.example.library.book;

import com.example.library.book.dto.BookResponse;
import com.example.library.book.dto.InventoryResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    private static final RowMapper<BookResponse> BOOK_ROW_MAPPER = (rs, rowNum) -> new BookResponse(
            rs.getString("isbn"),
            rs.getString("name"),
            rs.getString("author"),
            rs.getString("introduction"),
            rs.getInt("total_inventory_count"),
            rs.getInt("available_inventory_count")
    );

    private static final RowMapper<InventoryResponse> INVENTORY_ROW_MAPPER = (rs, rowNum) -> new InventoryResponse(
            rs.getLong("inventory_id"),
            rs.getString("isbn"),
            toLocalDateTime(rs.getTimestamp("store_time")),
            rs.getString("status")
    );

    private final JdbcTemplate jdbcTemplate;

    public BookRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BookResponse> findBooks(String keyword) {
        return jdbcTemplate.query("EXEC dbo.sp_get_books ?", BOOK_ROW_MAPPER, blankToNull(keyword));
    }

    public Optional<BookResponse> findBookDetail(String isbn) {
        return jdbcTemplate.query("EXEC dbo.sp_get_book_detail ?", BOOK_ROW_MAPPER, isbn).stream().findFirst();
    }

    public List<InventoryResponse> findInventoriesByIsbn(String isbn) {
        return jdbcTemplate.query("EXEC dbo.sp_get_inventories_by_isbn ?", INVENTORY_ROW_MAPPER, isbn);
    }

    public BookResponse createBook(String isbn, String name, String author, String introduction) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_admin_create_book ?, ?, ?, ?",
                BOOK_ROW_MAPPER,
                isbn,
                name,
                author,
                introduction
        );
    }

    public BookResponse updateBook(String isbn, String name, String author, String introduction) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_admin_update_book ?, ?, ?, ?",
                BOOK_ROW_MAPPER,
                isbn,
                name,
                author,
                introduction
        );
    }

    public InventoryResponse createInventory(String isbn, String status) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_admin_create_inventory ?, ?",
                INVENTORY_ROW_MAPPER,
                isbn,
                status
        );
    }

    public InventoryResponse updateInventoryStatus(Long inventoryId, String status) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_admin_update_inventory_status ?, ?",
                INVENTORY_ROW_MAPPER,
                inventoryId,
                status
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
