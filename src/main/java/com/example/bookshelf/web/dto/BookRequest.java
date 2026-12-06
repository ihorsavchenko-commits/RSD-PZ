package com.example.bookshelf.web.dto;

import java.math.BigDecimal;

/**
 * Вхідний DTO для POST/PUT. Без id: його задає сервер.
 */
public record BookRequest(
        String title,
        String author,
        BigDecimal price,
        int year,
        String genre,
        String coverUrl
) {
}
