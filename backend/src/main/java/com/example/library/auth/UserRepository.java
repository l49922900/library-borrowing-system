package com.example.library.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private static final RowMapper<UserAccount> USER_ROW_MAPPER = (rs, rowNum) -> new UserAccount(
            rs.getLong("user_id"),
            rs.getString("phone_number"),
            rs.getString("password_hash"),
            rs.getString("user_name"),
            rs.getString("role"),
            rs.getString("status"),
            toLocalDateTime(rs.getTimestamp("registration_time")),
            toLocalDateTime(rs.getTimestamp("last_login_time"))
    );

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<UserAccount> findByPhoneNumber(String phoneNumber) {
        List<UserAccount> users = jdbcTemplate.query(
                "EXEC dbo.sp_find_user_by_phone ?",
                USER_ROW_MAPPER,
                phoneNumber
        );
        return users.stream().findFirst();
    }

    public UserAccount register(String phoneNumber, String passwordHash, String userName, String role) {
        return jdbcTemplate.queryForObject(
                "EXEC dbo.sp_register_user ?, ?, ?, ?",
                USER_ROW_MAPPER,
                phoneNumber,
                passwordHash,
                userName,
                role
        );
    }

    public void updateLastLoginTime(Long userId) {
        jdbcTemplate.update("EXEC dbo.sp_update_last_login_time ?", userId);
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
