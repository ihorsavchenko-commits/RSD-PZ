package com.example.bookshelf.web.dto;

import java.math.BigDecimal;

/**
 * Повний опис книги (GET /api/books/{id}, відповіді POST/PUT).
 */
public record BookDetailDto(
        Long id,
        String title,
        String author,
        BigDecimal price,
        int year,
        String genre,
        String coverUrl
) {
}
