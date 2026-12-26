package com.ilicitan_airlines.backend.global.repository;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class RateLimitRepository {
    private final JdbcTemplate jdbcTemplate;

    public int increment(RateLimitScope scope, byte[] subjectHash, LocalDateTime windowStart, LocalDateTime expiresAt, int limit) {
        jdbcTemplate.update("""
            INSERT INTO rate_limit (scope, subject_hash, window_start, expires_at, request_count)
            VALUES (?, ?, ?, ?, 1)
            ON DUPLICATE KEY UPDATE request_count = LEAST(request_count + 1, ?)
        """, scope.name(), subjectHash, windowStart, expiresAt, limit + 1);

        return Objects.requireNonNull(jdbcTemplate.queryForObject("""
            SELECT request_count FROM rate_limit
            WHERE scope = ? AND subject_hash = ? AND window_start = ?
            FOR UPDATE
        """, Integer.class, scope.name(), subjectHash, windowStart));
    }

    public void deleteExpired(LocalDateTime now) {
        jdbcTemplate.update("DELETE FROM rate_limit WHERE expires_at <= ?", now);
    }
}