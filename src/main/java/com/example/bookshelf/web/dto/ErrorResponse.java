package com.example.bookshelf.web.dto;

import java.time.Instant;
import java.util.List;

/**
 * Єдиний формат тіла помилки для всіх ендпоінтів.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        List<String> details,
        Instant timestamp
) {
    public static ErrorResponse of(int status, String error, String message, List<String> details) {
        return new ErrorResponse(status, error, message, details, Instant.now());
    }
}
