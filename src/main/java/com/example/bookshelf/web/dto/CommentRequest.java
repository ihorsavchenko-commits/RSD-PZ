package com.example.bookshelf.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Вхідні дані коментаря (тіло POST). БЕЗ id і createdAt: їх задає сервер.
 * Порожні поля дають 400 через GlobalExceptionHandler.
 */
public record CommentRequest(
        @NotBlank String author,
        @NotBlank String text
) {
}
