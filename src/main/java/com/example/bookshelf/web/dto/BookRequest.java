package com.example.bookshelf.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Вхідний DTO для POST/PUT. Без id: його задає сервер.
 */
public record BookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotNull @Positive BigDecimal price,
        @Positive int year,
        @NotBlank String genre,
        String coverUrl
) {
}
